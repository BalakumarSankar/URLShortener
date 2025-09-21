package com.urlshortener.controller;

import com.urlshortener.entity.Url;
import com.urlshortener.entity.User;
import com.urlshortener.service.UrlService;
import com.urlshortener.service.UrlClickService;
import com.urlshortener.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/urls")
public class UrlController {

    @Autowired
    private UrlService urlService;

    @Autowired
    private UrlClickService urlClickService;

    @Autowired
    private UserService userService;

    /**
     * Create a new short URL
     * POST /api/urls/shorten
     */
    @PostMapping("/shorten")
    public ResponseEntity<Map<String, Object>> shortenUrl(
            @RequestParam String originalUrl,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String expirationStrategy) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get user if username provided
            User user = null;
            if (username != null && !username.trim().isEmpty()) {
                Optional<User> userOpt = userService.getUserByUsername(username);
                if (userOpt.isEmpty()) {
                    response.put("success", false);
                    response.put("message", "User not found: " + username);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
                user = userOpt.get();
            }
            
            // Determine expiration time
            LocalDateTime expiresAt = getExpirationTime(expirationStrategy);
            
            // Create the URL
            Url url = urlService.createUrl(originalUrl, user, expiresAt);
            
            response.put("success", true);
            response.put("message", "URL shortened successfully");
            response.put("shortCode", url.getShortCode());
            response.put("shortUrl", "/" + url.getShortCode());
            response.put("originalUrl", url.getOriginalUrl());
            response.put("expiresAt", url.getExpiresAt());
            response.put("createdAt", url.getCreatedAt());
            response.put("createdBy", user != null ? user.getUsername() : "anonymous");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Redirect to original URL
     * GET /api/urls/{shortCode}
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectUrl(@PathVariable String shortCode, HttpServletRequest request) {
        try {
            String originalUrl = urlService.getOriginalUrlAndRecordClick(shortCode, request);
            
            // Return HTTP 302 redirect to the original URL
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header("Location", originalUrl)
                    .build();
                    
        } catch (Exception e) {
            // Return 404 for invalid/expired URLs
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get URL details by short code
     * GET /api/urls/{shortCode}/details
     */
    @GetMapping("/{shortCode}/details")
    public ResponseEntity<Map<String, Object>> getUrlDetails(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            Url url = urlOpt.get();
            
            response.put("success", true);
            response.put("shortCode", url.getShortCode());
            response.put("originalUrl", url.getOriginalUrl());
            response.put("isActive", url.isActive());
            response.put("isExpired", url.isExpired());
            response.put("isPermanent", url.isPermanent());
            response.put("createdAt", url.getCreatedAt());
            response.put("expiresAt", url.getExpiresAt());
            response.put("createdBy", url.getCreatedBy() != null ? url.getCreatedBy().getUsername() : "anonymous");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get URLs created by a user
     * GET /api/urls/user/{username}
     */
    @GetMapping("/user/{username}")
    public ResponseEntity<Map<String, Object>> getUrlsByUser(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            User user = userOpt.get();
            List<Url> urls = urlService.getUrlsByUser(user.getId());
            
            response.put("success", true);
            response.put("username", username);
            response.put("urls", urls);
            response.put("count", urls.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get active URLs created by a user
     * GET /api/urls/user/{username}/active
     */
    @GetMapping("/user/{username}/active")
    public ResponseEntity<Map<String, Object>> getActiveUrlsByUser(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            User user = userOpt.get();
            List<Url> urls = urlService.getActiveUrlsByUser(user.getId());
            
            response.put("success", true);
            response.put("username", username);
            response.put("activeUrls", urls);
            response.put("count", urls.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Delete a URL
     * DELETE /api/urls/{urlId}
     */
    @DeleteMapping("/{urlId}")
    public ResponseEntity<Map<String, Object>> deleteUrl(
            @PathVariable Long urlId,
            @RequestParam String username) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            User user = userOpt.get();
            boolean deleted = urlService.deleteUrl(urlId, user.getId());
            
            if (deleted) {
                response.put("success", true);
                response.put("message", "URL deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "URL not found or unauthorized");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Extend URL expiration
     * PUT /api/urls/{urlId}/extend
     */
    @PutMapping("/{urlId}/extend")
    public ResponseEntity<Map<String, Object>> extendUrlExpiration(
            @PathVariable Long urlId,
            @RequestParam String username,
            @RequestParam String expirationStrategy) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            User user = userOpt.get();
            LocalDateTime newExpiration = getExpirationTime(expirationStrategy);
            
            boolean extended = urlService.extendUrlExpiration(urlId, user.getId(), newExpiration);
            
            if (extended) {
                response.put("success", true);
                response.put("message", "URL expiration extended successfully");
                response.put("newExpiration", newExpiration);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "URL not found or unauthorized");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Get URL statistics
     * GET /api/urls/stats/{username}
     */
    @GetMapping("/stats/{username}")
    public ResponseEntity<Map<String, Object>> getUrlStatistics(@PathVariable String username) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found: " + username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            User user = userOpt.get();
            UrlService.UrlStatistics stats = urlService.getUrlStatistics(user.getId());
            
            response.put("success", true);
            response.put("username", username);
            response.put("totalUrls", stats.getTotalUrls());
            response.put("activeUrls", stats.getActiveUrls());
            response.put("availableCodes", stats.getAvailableCodes());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get system statistics (admin endpoint)
     * GET /api/urls/admin/stats
     */
    @GetMapping("/admin/stats")
    public ResponseEntity<Map<String, Object>> getSystemStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            long availableCodes = urlService.getAvailableShortCodesCount();
            
            response.put("success", true);
            response.put("availableShortCodes", availableCodes);
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Prepopulate short codes (admin endpoint)
     * POST /api/urls/admin/prepopulate
     */
    @PostMapping("/admin/prepopulate")
    public ResponseEntity<Map<String, Object>> prepopulateShortCodes(
            @RequestParam(defaultValue = "1000") int count) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            urlService.prepopulateShortCodes(count);
            
            response.put("success", true);
            response.put("message", "Prepopulated " + count + " short codes");
            response.put("count", count);
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Cleanup expired URLs (admin endpoint)
     * POST /api/urls/admin/cleanup
     */
    @PostMapping("/admin/cleanup")
    public ResponseEntity<Map<String, Object>> cleanupExpiredUrls() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            urlService.cleanupExpiredUrls();
            
            response.put("success", true);
            response.put("message", "Expired URLs cleaned up successfully");
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get click count for a URL
     * GET /api/urls/{shortCode}/clicks
     */
    @GetMapping("/{shortCode}/clicks")
    public ResponseEntity<Map<String, Object>> getClickCount(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            long clickCount = urlClickService.getClickCountByShortCode(shortCode);
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("clickCount", clickCount);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get comprehensive analytics for a URL
     * GET /api/urls/{shortCode}/analytics
     */
    @GetMapping("/{shortCode}/analytics")
    public ResponseEntity<Map<String, Object>> getUrlAnalytics(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            Url url = urlOpt.get();
            UrlClickService.UrlAnalytics analytics = urlClickService.getUrlAnalytics(url.getId());
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("originalUrl", url.getOriginalUrl());
            response.put("totalClicks", analytics.getTotalClicks());
            response.put("topCountries", analytics.getTopCountries());
            response.put("topDevices", analytics.getTopDevices());
            response.put("topBrowsers", analytics.getTopBrowsers());
            response.put("topReferrers", analytics.getTopReferrers());
            response.put("hourlyStats", analytics.getHourlyStats());
            response.put("dailyStats", analytics.getDailyStats());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get top countries for a URL
     * GET /api/urls/{shortCode}/analytics/countries
     */
    @GetMapping("/{shortCode}/analytics/countries")
    public ResponseEntity<Map<String, Object>> getTopCountries(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            List<Map<String, Object>> topCountries = urlClickService.getTopCountries(urlOpt.get().getId());
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("topCountries", topCountries);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get top devices for a URL
     * GET /api/urls/{shortCode}/analytics/devices
     */
    @GetMapping("/{shortCode}/analytics/devices")
    public ResponseEntity<Map<String, Object>> getTopDevices(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            List<Map<String, Object>> topDevices = urlClickService.getTopDevices(urlOpt.get().getId());
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("topDevices", topDevices);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get top browsers for a URL
     * GET /api/urls/{shortCode}/analytics/browsers
     */
    @GetMapping("/{shortCode}/analytics/browsers")
    public ResponseEntity<Map<String, Object>> getTopBrowsers(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            List<Map<String, Object>> topBrowsers = urlClickService.getTopBrowsers(urlOpt.get().getId());
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("topBrowsers", topBrowsers);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get click statistics by day for a URL
     * GET /api/urls/{shortCode}/analytics/daily
     */
    @GetMapping("/{shortCode}/analytics/daily")
    public ResponseEntity<Map<String, Object>> getDailyStats(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            List<Map<String, Object>> dailyStats = urlClickService.getClickStatsByDay(urlOpt.get().getId());
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("dailyStats", dailyStats);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get click statistics by hour for a URL
     * GET /api/urls/{shortCode}/analytics/hourly
     */
    @GetMapping("/{shortCode}/analytics/hourly")
    public ResponseEntity<Map<String, Object>> getHourlyStats(@PathVariable String shortCode) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            List<Map<String, Object>> hourlyStats = urlClickService.getClickStatsByHour(urlOpt.get().getId());
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("hourlyStats", hourlyStats);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get recent clicks for a URL
     * GET /api/urls/{shortCode}/clicks/recent
     */
    @GetMapping("/{shortCode}/clicks/recent")
    public ResponseEntity<Map<String, Object>> getRecentClicks(
            @PathVariable String shortCode,
            @RequestParam(defaultValue = "10") int limit) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Url> urlOpt = urlService.getUrlByShortCode(shortCode);
            if (urlOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Short code not found: " + shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            List<UrlClick> recentClicks = urlClickService.getRecentClicks(urlOpt.get().getId(), limit);
            
            response.put("success", true);
            response.put("shortCode", shortCode);
            response.put("recentClicks", recentClicks);
            response.put("count", recentClicks.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Get expiration time based on strategy
     * @param strategy the expiration strategy
     * @return expiration time
     */
    private LocalDateTime getExpirationTime(String strategy) {
        if (strategy == null || strategy.trim().isEmpty()) {
            return null; // Use default from service
        }
        
        switch (strategy.toUpperCase()) {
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
                return null; // Use default from service
        }
    }
}
