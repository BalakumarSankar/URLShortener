package com.urlshortener.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "urlshortener")
@Component
public class UrlShortenerConfig {
    
    private ShortCode shortCode = new ShortCode();
    private UrlValidation urlValidation = new UrlValidation();
    private Expiration expiration = new Expiration();
    private RateLimit rateLimit = new RateLimit();
    private Analytics analytics = new Analytics();
    
    // Getters and Setters
    public ShortCode getShortCode() {
        return shortCode;
    }
    
    public void setShortCode(ShortCode shortCode) {
        this.shortCode = shortCode;
    }
    
    public UrlValidation getUrlValidation() {
        return urlValidation;
    }
    
    public void setUrlValidation(UrlValidation urlValidation) {
        this.urlValidation = urlValidation;
    }
    
    public Expiration getExpiration() {
        return expiration;
    }
    
    public void setExpiration(Expiration expiration) {
        this.expiration = expiration;
    }
    
    public RateLimit getRateLimit() {
        return rateLimit;
    }
    
    public void setRateLimit(RateLimit rateLimit) {
        this.rateLimit = rateLimit;
    }
    
    public Analytics getAnalytics() {
        return analytics;
    }
    
    public void setAnalytics(Analytics analytics) {
        this.analytics = analytics;
    }
    
    // Inner classes for configuration sections
    public static class ShortCode {
        private int length = 8;
        private String characterSet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        private int prepopulateCount = 10000;
        private int availableThreshold = 1000;
        private boolean autoRepopulate = true;
        private int repopulateBatchSize = 5000;
        
        // Getters and Setters
        public int getLength() {
            return length;
        }
        
        public void setLength(int length) {
            this.length = length;
        }
        
        public String getCharacterSet() {
            return characterSet;
        }
        
        public void setCharacterSet(String characterSet) {
            this.characterSet = characterSet;
        }
        
        public int getPrepopulateCount() {
            return prepopulateCount;
        }
        
        public void setPrepopulateCount(int prepopulateCount) {
            this.prepopulateCount = prepopulateCount;
        }
        
        public int getAvailableThreshold() {
            return availableThreshold;
        }
        
        public void setAvailableThreshold(int availableThreshold) {
            this.availableThreshold = availableThreshold;
        }
        
        public boolean isAutoRepopulate() {
            return autoRepopulate;
        }
        
        public void setAutoRepopulate(boolean autoRepopulate) {
            this.autoRepopulate = autoRepopulate;
        }
        
        public int getRepopulateBatchSize() {
            return repopulateBatchSize;
        }
        
        public void setRepopulateBatchSize(int repopulateBatchSize) {
            this.repopulateBatchSize = repopulateBatchSize;
        }
    }
    
    public static class UrlValidation {
        private boolean enabled = true;
        private List<String> allowedProtocols = Arrays.asList("http", "https");
        private int maxLength = 2048;
        private List<String> blockedDomains = Arrays.asList("localhost", "127.0.0.1");
        
        // Getters and Setters
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public List<String> getAllowedProtocols() {
            return allowedProtocols;
        }
        
        public void setAllowedProtocols(List<String> allowedProtocols) {
            this.allowedProtocols = allowedProtocols;
        }
        
        public int getMaxLength() {
            return maxLength;
        }
        
        public void setMaxLength(int maxLength) {
            this.maxLength = maxLength;
        }
        
        public List<String> getBlockedDomains() {
            return blockedDomains;
        }
        
        public void setBlockedDomains(List<String> blockedDomains) {
            this.blockedDomains = blockedDomains;
        }
    }
    
    public static class Expiration {
        private String defaultStrategy = "DAYS_30";
        private int maxDays = 365;
        private int cleanupInterval = 3600; // seconds
        
        // Getters and Setters
        public String getDefaultStrategy() {
            return defaultStrategy;
        }
        
        public void setDefaultStrategy(String defaultStrategy) {
            this.defaultStrategy = defaultStrategy;
        }
        
        public int getMaxDays() {
            return maxDays;
        }
        
        public void setMaxDays(int maxDays) {
            this.maxDays = maxDays;
        }
        
        public int getCleanupInterval() {
            return cleanupInterval;
        }
        
        public void setCleanupInterval(int cleanupInterval) {
            this.cleanupInterval = cleanupInterval;
        }
    }
    
    public static class RateLimit {
        private boolean enabled = true;
        private int requestsPerMinute = 60;
        private int requestsPerHour = 1000;
        
        // Getters and Setters
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public int getRequestsPerMinute() {
            return requestsPerMinute;
        }
        
        public void setRequestsPerMinute(int requestsPerMinute) {
            this.requestsPerMinute = requestsPerMinute;
        }
        
        public int getRequestsPerHour() {
            return requestsPerHour;
        }
        
        public void setRequestsPerHour(int requestsPerHour) {
            this.requestsPerHour = requestsPerHour;
        }
    }
    
    public static class Analytics {
        private boolean enabled = true;
        private int retentionDays = 90;
        private int cleanupInterval = 86400; // seconds
        
        // Getters and Setters
        public boolean isEnabled() {
            return enabled;
        }
        
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
        
        public int getRetentionDays() {
            return retentionDays;
        }
        
        public void setRetentionDays(int retentionDays) {
            this.retentionDays = retentionDays;
        }
        
        public int getCleanupInterval() {
            return cleanupInterval;
        }
        
        public void setCleanupInterval(int cleanupInterval) {
            this.cleanupInterval = cleanupInterval;
        }
    }
}
