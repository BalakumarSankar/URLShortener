package com.urlshortener.repository;

import com.urlshortener.entity.UrlClick;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UrlClickRepository extends JpaRepository<UrlClick, Long> {
    
    /**
     * Find all clicks for a specific URL
     * @param urlId the URL ID to search for
     * @return List of clicks for the URL
     */
    @Query("SELECT c FROM UrlClick c WHERE c.url.id = :urlId ORDER BY c.clickedAt DESC")
    List<UrlClick> findByUrlId(@Param("urlId") Long urlId);
    
    /**
     * Count total clicks for a specific URL
     * @param urlId the URL ID to count for
     * @return total number of clicks for the URL
     */
    @Query("SELECT COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId")
    long countByUrlId(@Param("urlId") Long urlId);
    
    /**
     * Find clicks for a URL within a date range
     * @param urlId the URL ID to search for
     * @param startDate start date
     * @param endDate end date
     * @return List of clicks within the date range
     */
    @Query("SELECT c FROM UrlClick c WHERE c.url.id = :urlId AND c.clickedAt BETWEEN :startDate AND :endDate ORDER BY c.clickedAt DESC")
    List<UrlClick> findByUrlIdAndDateRange(@Param("urlId") Long urlId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find clicks by IP address
     * @param ipAddress the IP address to search for
     * @return List of clicks from the IP address
     */
    List<UrlClick> findByIpAddress(String ipAddress);
    
    /**
     * Find clicks by country
     * @param country the country code to search for
     * @return List of clicks from the country
     */
    List<UrlClick> findByCountry(String country);
    
    /**
     * Find clicks by device type
     * @param deviceType the device type to search for
     * @return List of clicks from the device type
     */
    List<UrlClick> findByDeviceType(String deviceType);
    
    /**
     * Find clicks by browser
     * @param browser the browser to search for
     * @return List of clicks from the browser
     */
    List<UrlClick> findByBrowser(String browser);
    
    /**
     * Find clicks by operating system
     * @param operatingSystem the operating system to search for
     * @return List of clicks from the operating system
     */
    List<UrlClick> findByOperatingSystem(String operatingSystem);
    
    /**
     * Get top countries for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of country click counts
     */
    @Query("SELECT c.country, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId AND c.country IS NOT NULL GROUP BY c.country ORDER BY COUNT(c) DESC")
    List<Object[]> getTopCountriesByUrlId(@Param("urlId") Long urlId);
    
    /**
     * Get top devices for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of device type click counts
     */
    @Query("SELECT c.deviceType, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId AND c.deviceType IS NOT NULL GROUP BY c.deviceType ORDER BY COUNT(c) DESC")
    List<Object[]> getTopDevicesByUrlId(@Param("urlId") Long urlId);
    
    /**
     * Get top browsers for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of browser click counts
     */
    @Query("SELECT c.browser, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId AND c.browser IS NOT NULL GROUP BY c.browser ORDER BY COUNT(c) DESC")
    List<Object[]> getTopBrowsersByUrlId(@Param("urlId") Long urlId);
    
    /**
     * Get top referrers for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of referrer click counts
     */
    @Query("SELECT c.referrer, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId AND c.referrer IS NOT NULL GROUP BY c.referrer ORDER BY COUNT(c) DESC")
    List<Object[]> getTopReferrersByUrlId(@Param("urlId") Long urlId);
    
    /**
     * Get click statistics by hour for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of hourly click counts
     */
    @Query("SELECT FUNCTION('DATE_TRUNC', 'hour', c.clickedAt) as hour, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId GROUP BY hour ORDER BY hour")
    List<Object[]> getClickStatsByHour(@Param("urlId") Long urlId);
    
    /**
     * Get click statistics by day for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of daily click counts
     */
    @Query("SELECT FUNCTION('DATE_TRUNC', 'day', c.clickedAt) as day, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId GROUP BY day ORDER BY day")
    List<Object[]> getClickStatsByDay(@Param("urlId") Long urlId);
    
    /**
     * Get click statistics by month for a specific URL
     * @param urlId the URL ID to analyze
     * @return List of monthly click counts
     */
    @Query("SELECT FUNCTION('DATE_TRUNC', 'month', c.clickedAt) as month, COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId GROUP BY month ORDER BY month")
    List<Object[]> getClickStatsByMonth(@Param("urlId") Long urlId);
    
    /**
     * Find recent clicks for a specific URL
     * @param urlId the URL ID to search for
     * @param limit maximum number of clicks to return
     * @return List of recent clicks
     */
    @Query("SELECT c FROM UrlClick c WHERE c.url.id = :urlId ORDER BY c.clickedAt DESC LIMIT :limit")
    List<UrlClick> findRecentClicksByUrlId(@Param("urlId") Long urlId, @Param("limit") int limit);
    
    /**
     * Find clicks by IP address for a specific URL
     * @param urlId the URL ID to search for
     * @param ipAddress the IP address to search for
     * @return List of clicks from the IP address for the URL
     */
    @Query("SELECT c FROM UrlClick c WHERE c.url.id = :urlId AND c.ipAddress = :ipAddress ORDER BY c.clickedAt DESC")
    List<UrlClick> findByUrlIdAndIpAddress(@Param("urlId") Long urlId, @Param("ipAddress") String ipAddress);
    
    /**
     * Count clicks by IP address for a specific URL
     * @param urlId the URL ID to count for
     * @param ipAddress the IP address to count for
     * @return number of clicks from the IP address for the URL
     */
    @Query("SELECT COUNT(c) FROM UrlClick c WHERE c.url.id = :urlId AND c.ipAddress = :ipAddress")
    long countByUrlIdAndIpAddress(@Param("urlId") Long urlId, @Param("ipAddress") String ipAddress);
    
    /**
     * Find clicks within a date range
     * @param startDate start date
     * @param endDate end date
     * @return List of clicks within the date range
     */
    @Query("SELECT c FROM UrlClick c WHERE c.clickedAt BETWEEN :startDate AND :endDate ORDER BY c.clickedAt DESC")
    List<UrlClick> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Delete old clicks (for cleanup)
     * @param cutoffDate clicks older than this date will be deleted
     * @return number of clicks deleted
     */
    @Query("DELETE FROM UrlClick c WHERE c.clickedAt < :cutoffDate")
    int deleteOldClicks(@Param("cutoffDate") LocalDateTime cutoffDate);
}
