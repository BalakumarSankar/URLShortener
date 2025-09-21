package com.urlshortener.service;

import com.urlshortener.config.UrlShortenerConfig;
import com.urlshortener.entity.Url;
import com.urlshortener.entity.UrlClick;
import com.urlshortener.entity.User;
import com.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@Transactional
public class UrlService {

    @Autowired
    private UrlRepository urlRepository;

    @Autowired
    private UrlShortenerConfig config;

    @Autowired
    private UrlClickService urlClickService;

    private final Random random = new Random();

    /**
     * Create a new URL with an available short code
     * @param originalUrl the original URL to shorten
     * @param user the user creating the URL
     * @param expiresAt expiration time (null for permanent)
     * @return the created URL
     */
    public Url createUrl(String originalUrl, User user, LocalDateTime expiresAt) {
        // Validate URL if validation is enabled
        if (config.getUrlValidation().isEnabled()) {
            validateUrl(originalUrl);
        }

        // Check rate limiting if enabled
        if (config.getRateLimit().isEnabled()) {
            checkRateLimit(user.getId());
        }

        // Check if we need to prepopulate more short codes
        checkAndPrepopulateIfNeeded();

        // Find first available short code
        Optional<Url> availableUrlOpt = urlRepository.findFirstAvailable();
        if (availableUrlOpt.isEmpty()) {
            throw new RuntimeException("No available short codes. Please try again later.");
        }

        Url availableUrl = availableUrlOpt.get();
        
        // Assign the URL to the available short code
        availableUrl.setOriginalUrl(originalUrl);
        availableUrl.setCreatedBy(user);
        availableUrl.setCreatedAt(LocalDateTime.now());
        availableUrl.setExpiresAt(expiresAt);
        availableUrl.markAsUnavailable();

        return urlRepository.save(availableUrl);
    }

    /**
     * Create a URL with default expiration strategy
     * @param originalUrl the original URL to shorten
     * @param user the user creating the URL
     * @return the created URL
     */
    public Url createUrl(String originalUrl, User user) {
        LocalDateTime expiresAt = getDefaultExpiration();
        return createUrl(originalUrl, user, expiresAt);
    }

    /**
     * Get original URL by short code
     * @param shortCode the short code to look up
     * @return the original URL if found and active
     */
    @Transactional(readOnly = true)
    public String getOriginalUrl(String shortCode) {
        Optional<Url> urlOpt = urlRepository.findByShortCode(shortCode);
        
        if (urlOpt.isEmpty()) {
            throw new RuntimeException("Short code not found: " + shortCode);
        }

        Url url = urlOpt.get();
        
        // Check if URL is expired
        if (url.isExpired()) {
            // Mark as available for reuse
            url.markAsAvailable();
            urlRepository.save(url);
            throw new RuntimeException("URL has expired: " + shortCode);
        }

        return url.getOriginalUrl();
    }

    /**
     * Get original URL by short code and record click asynchronously
     * @param shortCode the short code to look up
     * @param request the HTTP request for click tracking
     * @return the original URL if found and active
     */
    public String getOriginalUrlAndRecordClick(String shortCode, HttpServletRequest request) {
        // Get the original URL immediately
        String originalUrl = getOriginalUrl(shortCode);
        
        // Record the click asynchronously if analytics is enabled
        if (config.getAnalytics().isEnabled()) {
            recordClickAsync(shortCode, request);
        }
        
        return originalUrl;
    }

    /**
     * Record click asynchronously
     * @param shortCode the short code
     * @param request the HTTP request
     */
    @Async
    public void recordClickAsync(String shortCode, HttpServletRequest request) {
        try {
            urlClickService.recordClick(shortCode, request);
        } catch (Exception e) {
            // Log error but don't fail the redirect
            System.err.println("Failed to record click asynchronously: " + e.getMessage());
        }
    }

    /**
     * Get URL by short code with full details
     * @param shortCode the short code to look up
     * @return the URL entity if found
     */
    @Transactional(readOnly = true)
    public Optional<Url> getUrlByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }

    /**
     * Get URLs created by a specific user
     * @param userId the user ID
     * @return list of URLs created by the user
     */
    @Transactional(readOnly = true)
    public List<Url> getUrlsByUser(Long userId) {
        return urlRepository.findByCreatedBy(userId);
    }

    /**
     * Get active URLs created by a specific user
     * @param userId the user ID
     * @return list of active URLs created by the user
     */
    @Transactional(readOnly = true)
    public List<Url> getActiveUrlsByUser(Long userId) {
        return urlRepository.findActiveUrlsByCreatedBy(userId, LocalDateTime.now());
    }

    /**
     * Delete a URL (mark as available for reuse)
     * @param urlId the URL ID to delete
     * @param userId the user ID (for authorization)
     * @return true if deleted successfully
     */
    public boolean deleteUrl(Long urlId, Long userId) {
        Optional<Url> urlOpt = urlRepository.findById(urlId);
        
        if (urlOpt.isEmpty()) {
            return false;
        }

        Url url = urlOpt.get();
        
        // Check if user owns this URL
        if (url.getCreatedBy() == null || !url.getCreatedBy().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own URLs");
        }

        // Mark as available for reuse
        url.markAsAvailable();
        urlRepository.save(url);
        
        return true;
    }

    /**
     * Extend URL expiration
     * @param urlId the URL ID
     * @param userId the user ID (for authorization)
     * @param newExpiration the new expiration time
     * @return true if extended successfully
     */
    public boolean extendUrlExpiration(Long urlId, Long userId, LocalDateTime newExpiration) {
        Optional<Url> urlOpt = urlRepository.findById(urlId);
        
        if (urlOpt.isEmpty()) {
            return false;
        }

        Url url = urlOpt.get();
        
        // Check if user owns this URL
        if (url.getCreatedBy() == null || !url.getCreatedBy().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only extend your own URLs");
        }

        // Validate new expiration
        if (newExpiration.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Expiration time cannot be in the past");
        }

        if (newExpiration.isAfter(LocalDateTime.now().plusDays(config.getExpiration().getMaxDays()))) {
            throw new RuntimeException("Expiration time cannot exceed " + config.getExpiration().getMaxDays() + " days");
        }

        url.setExpiresAt(newExpiration);
        urlRepository.save(url);
        
        return true;
    }

    /**
     * Prepopulate short codes
     * @param count number of short codes to generate
     */
    public void prepopulateShortCodes(int count) {
        List<Url> shortCodes = new java.util.ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            String shortCode = generateShortCode();
            Url url = new Url(shortCode);
            shortCodes.add(url);
        }
        
        urlRepository.saveAll(shortCodes);
    }

    /**
     * Get count of available short codes
     * @return number of available short codes
     */
    @Transactional(readOnly = true)
    public long getAvailableShortCodesCount() {
        return urlRepository.countAvailableShortCodes();
    }

    /**
     * Cleanup expired URLs (mark as available)
     */
    public void cleanupExpiredUrls() {
        List<Url> expiredUrls = urlRepository.findExpiredUrlsToMarkAvailable(LocalDateTime.now());
        
        for (Url url : expiredUrls) {
            url.markAsAvailable();
        }
        
        if (!expiredUrls.isEmpty()) {
            urlRepository.saveAll(expiredUrls);
        }
    }

    /**
     * Generate a random short code
     * @return generated short code
     */
    private String generateShortCode() {
        String characters = config.getShortCode().getCharacterSet();
        int length = config.getShortCode().getLength();
        StringBuilder shortCode = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            shortCode.append(characters.charAt(random.nextInt(characters.length())));
        }
        
        return shortCode.toString();
    }

    /**
     * Validate URL format and content
     * @param url the URL to validate
     */
    private void validateUrl(String url) {
        UrlShortenerConfig.UrlValidation validation = config.getUrlValidation();
        
        // Check length
        if (url.length() > validation.getMaxLength()) {
            throw new RuntimeException("URL too long. Maximum length is " + validation.getMaxLength() + " characters");
        }
        
        // Check protocol
        boolean validProtocol = validation.getAllowedProtocols().stream()
            .anyMatch(protocol -> url.startsWith(protocol + "://"));
        
        if (!validProtocol) {
            throw new RuntimeException("Invalid protocol. Allowed protocols: " + validation.getAllowedProtocols());
        }
        
        // Check if URL is valid
        try {
            new URL(url);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid URL format: " + e.getMessage());
        }
        
        // Check blocked domains
        try {
            URL urlObj = new URL(url);
            String host = urlObj.getHost().toLowerCase();
            
            boolean isBlocked = validation.getBlockedDomains().stream()
                .anyMatch(blockedDomain -> host.contains(blockedDomain.toLowerCase()));
            
            if (isBlocked) {
                throw new RuntimeException("Domain is blocked: " + host);
            }
        } catch (MalformedURLException e) {
            // Already validated above
        }
    }

    /**
     * Check rate limiting for user
     * @param userId the user ID to check
     */
    private void checkRateLimit(Long userId) {
        // TODO: Implement rate limiting logic
        // This would typically use Redis or in-memory cache
        // For now, we'll just log the check
        System.out.println("Rate limit check for user: " + userId);
    }

    /**
     * Check if we need to prepopulate more short codes
     */
    private void checkAndPrepopulateIfNeeded() {
        long availableCount = getAvailableShortCodesCount();
        int threshold = config.getShortCode().getAvailableThreshold();
        
        if (availableCount < threshold && config.getShortCode().isAutoRepopulate()) {
            int batchSize = config.getShortCode().getRepopulateBatchSize();
            prepopulateShortCodes(batchSize);
        }
    }

    /**
     * Get default expiration time based on configuration
     * @return default expiration time
     */
    private LocalDateTime getDefaultExpiration() {
        String strategy = config.getExpiration().getDefaultStrategy();
        
        switch (strategy) {
            case "NEVER":
                return null;
            case "HOURS_24":
                return LocalDateTime.now().plusHours(24);
            case "DAYS_7":
                return LocalDateTime.now().plusDays(7);
            case "DAYS_30":
                return LocalDateTime.now().plusDays(30);
            case "DAYS_90":
                return LocalDateTime.now().plusDays(90);
            default:
                return LocalDateTime.now().plusDays(30); // Default to 30 days
        }
    }

    /**
     * Get URL statistics
     * @param userId the user ID
     * @return statistics object
     */
    @Transactional(readOnly = true)
    public UrlStatistics getUrlStatistics(Long userId) {
        long totalUrls = urlRepository.countByCreatedBy(userId);
        long activeUrls = urlRepository.countActiveUrlsByCreatedBy(userId, LocalDateTime.now());
        long availableCodes = getAvailableShortCodesCount();
        
        return new UrlStatistics(totalUrls, activeUrls, availableCodes);
    }

    /**
     * Statistics class for URL metrics
     */
    public static class UrlStatistics {
        private final long totalUrls;
        private final long activeUrls;
        private final long availableCodes;
        
        public UrlStatistics(long totalUrls, long activeUrls, long availableCodes) {
            this.totalUrls = totalUrls;
            this.activeUrls = activeUrls;
            this.availableCodes = availableCodes;
        }
        
        public long getTotalUrls() { return totalUrls; }
        public long getActiveUrls() { return activeUrls; }
        public long getAvailableCodes() { return availableCodes; }
    }
}
