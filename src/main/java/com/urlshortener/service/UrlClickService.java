package com.urlshortener.service;

import com.urlshortener.config.UrlShortenerConfig;
import com.urlshortener.entity.Url;
import com.urlshortener.entity.UrlClick;
import com.urlshortener.repository.UrlClickRepository;
import com.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class UrlClickService {

    @Autowired
    private UrlClickRepository urlClickRepository;

    @Autowired
    private UrlRepository urlRepository;

    @Autowired
    private UrlShortenerConfig config;

    /**
     * Record a click for a URL
     * @param shortCode the short code that was clicked
     * @param request the HTTP request (for extracting metadata)
     * @return the recorded click
     */
    public UrlClick recordClick(String shortCode, HttpServletRequest request) {
        // Find the URL by short code
        Optional<Url> urlOpt = urlRepository.findByShortCode(shortCode);
        if (urlOpt.isEmpty()) {
            throw new RuntimeException("Short code not found: " + shortCode);
        }

        Url url = urlOpt.get();

        // Create click record
        UrlClick click = new UrlClick();
        click.setUrl(url);
        click.setClickedAt(LocalDateTime.now());
        click.setIpAddress(getClientIpAddress(request));
        click.setUserAgent(request.getHeader("User-Agent"));
        click.setReferrer(request.getHeader("Referer"));

        // Extract device and browser information
        extractDeviceInfo(click, request.getHeader("User-Agent"));

        // TODO: Extract geographic information (country, city)
        // This would typically use a GeoIP service
        // click.setCountry(getCountryFromIp(click.getIpAddress()));
        // click.setCity(getCityFromIp(click.getIpAddress()));

        return urlClickRepository.save(click);
    }

    /**
     * Get click count for a URL
     * @param urlId the URL ID
     * @return total click count
     */
    @Transactional(readOnly = true)
    public long getClickCount(Long urlId) {
        return urlClickRepository.countByUrlId(urlId);
    }

    /**
     * Get click count for a URL by short code
     * @param shortCode the short code
     * @return total click count
     */
    @Transactional(readOnly = true)
    public long getClickCountByShortCode(String shortCode) {
        Optional<Url> urlOpt = urlRepository.findByShortCode(shortCode);
        if (urlOpt.isEmpty()) {
            return 0;
        }
        return getClickCount(urlOpt.get().getId());
    }

    /**
     * Get clicks for a URL within a date range
     * @param urlId the URL ID
     * @param startDate start date
     * @param endDate end date
     * @return list of clicks
     */
    @Transactional(readOnly = true)
    public List<UrlClick> getClicksByDateRange(Long urlId, LocalDateTime startDate, LocalDateTime endDate) {
        return urlClickRepository.findByUrlIdAndDateRange(urlId, startDate, endDate);
    }

    /**
     * Get recent clicks for a URL
     * @param urlId the URL ID
     * @param limit maximum number of clicks to return
     * @return list of recent clicks
     */
    @Transactional(readOnly = true)
    public List<UrlClick> getRecentClicks(Long urlId, int limit) {
        return urlClickRepository.findRecentClicksByUrlId(urlId, limit);
    }

    /**
     * Get top countries for a URL
     * @param urlId the URL ID
     * @return list of country click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTopCountries(Long urlId) {
        List<Object[]> results = urlClickRepository.getTopCountriesByUrlId(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "country", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get top devices for a URL
     * @param urlId the URL ID
     * @return list of device click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTopDevices(Long urlId) {
        List<Object[]> results = urlClickRepository.getTopDevicesByUrlId(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "deviceType", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get top browsers for a URL
     * @param urlId the URL ID
     * @return list of browser click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTopBrowsers(Long urlId) {
        List<Object[]> results = urlClickRepository.getTopBrowsersByUrlId(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "browser", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get top referrers for a URL
     * @param urlId the URL ID
     * @return list of referrer click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTopReferrers(Long urlId) {
        List<Object[]> results = urlClickRepository.getTopReferrersByUrlId(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "referrer", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get click statistics by hour for a URL
     * @param urlId the URL ID
     * @return list of hourly click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getClickStatsByHour(Long urlId) {
        List<Object[]> results = urlClickRepository.getClickStatsByHour(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "hour", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get click statistics by day for a URL
     * @param urlId the URL ID
     * @return list of daily click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getClickStatsByDay(Long urlId) {
        List<Object[]> results = urlClickRepository.getClickStatsByDay(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "day", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get click statistics by month for a URL
     * @param urlId the URL ID
     * @return list of monthly click counts
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getClickStatsByMonth(Long urlId) {
        List<Object[]> results = urlClickRepository.getClickStatsByMonth(urlId);
        return results.stream()
                .map(result -> Map.of(
                    "month", result[0],
                    "count", result[1]
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get comprehensive analytics for a URL
     * @param urlId the URL ID
     * @return comprehensive analytics data
     */
    @Transactional(readOnly = true)
    public UrlAnalytics getUrlAnalytics(Long urlId) {
        long totalClicks = getClickCount(urlId);
        List<Map<String, Object>> topCountries = getTopCountries(urlId);
        List<Map<String, Object>> topDevices = getTopDevices(urlId);
        List<Map<String, Object>> topBrowsers = getTopBrowsers(urlId);
        List<Map<String, Object>> topReferrers = getTopReferrers(urlId);
        List<Map<String, Object>> hourlyStats = getClickStatsByHour(urlId);
        List<Map<String, Object>> dailyStats = getClickStatsByDay(urlId);

        return new UrlAnalytics(
            totalClicks,
            topCountries,
            topDevices,
            topBrowsers,
            topReferrers,
            hourlyStats,
            dailyStats
        );
    }

    /**
     * Cleanup old click data
     * @param cutoffDate clicks older than this date will be deleted
     * @return number of clicks deleted
     */
    public int cleanupOldClicks(LocalDateTime cutoffDate) {
        return urlClickRepository.deleteOldClicks(cutoffDate);
    }

    /**
     * Get client IP address from request
     * @param request the HTTP request
     * @return client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * Extract device and browser information from User-Agent
     * @param click the click object to update
     * @param userAgent the User-Agent string
     */
    private void extractDeviceInfo(UrlClick click, String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return;
        }

        String ua = userAgent.toLowerCase();

        // Detect device type
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            click.setDeviceType("mobile");
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            click.setDeviceType("tablet");
        } else {
            click.setDeviceType("desktop");
        }

        // Detect browser
        if (ua.contains("chrome") && !ua.contains("edg")) {
            click.setBrowser("Chrome");
        } else if (ua.contains("firefox")) {
            click.setBrowser("Firefox");
        } else if (ua.contains("safari") && !ua.contains("chrome")) {
            click.setBrowser("Safari");
        } else if (ua.contains("edg")) {
            click.setBrowser("Edge");
        } else if (ua.contains("opera")) {
            click.setBrowser("Opera");
        } else {
            click.setBrowser("Other");
        }

        // Detect operating system
        if (ua.contains("windows")) {
            click.setOperatingSystem("Windows");
        } else if (ua.contains("mac os") || ua.contains("macos")) {
            click.setOperatingSystem("macOS");
        } else if (ua.contains("linux")) {
            click.setOperatingSystem("Linux");
        } else if (ua.contains("android")) {
            click.setOperatingSystem("Android");
        } else if (ua.contains("ios") || ua.contains("iphone") || ua.contains("ipad")) {
            click.setOperatingSystem("iOS");
        } else {
            click.setOperatingSystem("Other");
        }
    }

    /**
     * Analytics data class
     */
    public static class UrlAnalytics {
        private final long totalClicks;
        private final List<Map<String, Object>> topCountries;
        private final List<Map<String, Object>> topDevices;
        private final List<Map<String, Object>> topBrowsers;
        private final List<Map<String, Object>> topReferrers;
        private final List<Map<String, Object>> hourlyStats;
        private final List<Map<String, Object>> dailyStats;

        public UrlAnalytics(long totalClicks, List<Map<String, Object>> topCountries,
                           List<Map<String, Object>> topDevices, List<Map<String, Object>> topBrowsers,
                           List<Map<String, Object>> topReferrers, List<Map<String, Object>> hourlyStats,
                           List<Map<String, Object>> dailyStats) {
            this.totalClicks = totalClicks;
            this.topCountries = topCountries;
            this.topDevices = topDevices;
            this.topBrowsers = topBrowsers;
            this.topReferrers = topReferrers;
            this.hourlyStats = hourlyStats;
            this.dailyStats = dailyStats;
        }

        // Getters
        public long getTotalClicks() { return totalClicks; }
        public List<Map<String, Object>> getTopCountries() { return topCountries; }
        public List<Map<String, Object>> getTopDevices() { return topDevices; }
        public List<Map<String, Object>> getTopBrowsers() { return topBrowsers; }
        public List<Map<String, Object>> getTopReferrers() { return topReferrers; }
        public List<Map<String, Object>> getHourlyStats() { return hourlyStats; }
        public List<Map<String, Object>> getDailyStats() { return dailyStats; }
    }
}
