package com.urlshortener.repository;

import com.urlshortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {
    
    /**
     * Find URL by short code
     * @param shortCode the short code to search for
     * @return Optional containing the URL if found
     */
    Optional<Url> findByShortCode(String shortCode);
    
    /**
     * Check if short code exists
     * @param shortCode the short code to check
     * @return true if short code exists, false otherwise
     */
    boolean existsByShortCode(String shortCode);
    
    /**
     * Find URLs created by a specific user
     * @param userId the user ID to search for
     * @return List of URLs created by the user
     */
    @Query("SELECT u FROM Url u WHERE u.createdBy.id = :userId")
    List<Url> findByCreatedBy(@Param("userId") Long userId);
    
    /**
     * Find active URLs created by a specific user
     * @param userId the user ID to search for
     * @param now current timestamp
     * @return List of active URLs created by the user
     */
    @Query("SELECT u FROM Url u WHERE u.createdBy.id = :userId AND (u.expiresAt IS NULL OR u.expiresAt > :now)")
    List<Url> findActiveUrlsByCreatedBy(@Param("userId") Long userId, @Param("now") LocalDateTime now);
    
    /**
     * Find expired URLs
     * @param now current timestamp
     * @return List of expired URLs
     */
    @Query("SELECT u FROM Url u WHERE u.expiresAt IS NOT NULL AND u.expiresAt <= :now")
    List<Url> findExpiredUrls(@Param("now") LocalDateTime now);
    
    /**
     * Find URLs expiring soon
     * @param now current timestamp
     * @param futureTime future timestamp (e.g., 1 day from now)
     * @return List of URLs expiring soon
     */
    @Query("SELECT u FROM Url u WHERE u.expiresAt IS NOT NULL AND u.expiresAt BETWEEN :now AND :futureTime")
    List<Url> findUrlsExpiringSoon(@Param("now") LocalDateTime now, @Param("futureTime") LocalDateTime futureTime);
    
    /**
     * Find permanent URLs (never expire)
     * @return List of permanent URLs
     */
    @Query("SELECT u FROM Url u WHERE u.expiresAt IS NULL")
    List<Url> findPermanentUrls();
    
    /**
     * Find URLs created within a date range
     * @param startDate start date
     * @param endDate end date
     * @return List of URLs created within the date range
     */
    @Query("SELECT u FROM Url u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<Url> findUrlsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find URLs by original URL
     * @param originalUrl the original URL to search for
     * @return List of URLs with the same original URL
     */
    List<Url> findByOriginalUrl(String originalUrl);
    
    /**
     * Find URLs by original URL and user
     * @param originalUrl the original URL to search for
     * @param userId the user ID to search for
     * @return List of URLs with the same original URL created by the user
     */
    @Query("SELECT u FROM Url u WHERE u.originalUrl = :originalUrl AND u.createdBy.id = :userId")
    List<Url> findByOriginalUrlAndCreatedBy(@Param("originalUrl") String originalUrl, @Param("userId") Long userId);
    
    /**
     * Count URLs created by a specific user
     * @param userId the user ID to count for
     * @return number of URLs created by the user
     */
    @Query("SELECT COUNT(u) FROM Url u WHERE u.createdBy.id = :userId")
    long countByCreatedBy(@Param("userId") Long userId);
    
    /**
     * Count active URLs created by a specific user
     * @param userId the user ID to count for
     * @param now current timestamp
     * @return number of active URLs created by the user
     */
    @Query("SELECT COUNT(u) FROM Url u WHERE u.createdBy.id = :userId AND (u.expiresAt IS NULL OR u.expiresAt > :now)")
    long countActiveUrlsByCreatedBy(@Param("userId") Long userId, @Param("now") LocalDateTime now);
    
    /**
     * Find URLs with their creators (JOIN FETCH for performance)
     * @return List of URLs with user information
     */
    @Query("SELECT u FROM Url u JOIN FETCH u.createdBy")
    List<Url> findAllWithUsers();
    
    /**
     * Find URL by ID with user information
     * @param urlId the URL ID to search for
     * @return Optional containing the URL with user information if found
     */
    @Query("SELECT u FROM Url u JOIN FETCH u.createdBy WHERE u.id = :urlId")
    Optional<Url> findByIdWithUser(@Param("urlId") Long urlId);
    
    /**
     * Find first available short code for assignment
     * @return Optional containing the first available URL
     */
    @Query("SELECT u FROM Url u WHERE u.isAvailable = true ORDER BY u.id LIMIT 1")
    Optional<Url> findFirstAvailable();
    
    /**
     * Count available short codes
     * @return number of available short codes
     */
    @Query("SELECT COUNT(u) FROM Url u WHERE u.isAvailable = true")
    long countAvailableShortCodes();
    
    /**
     * Find available short codes for prepopulation
     * @param limit maximum number of codes to return
     * @return List of available short codes
     */
    @Query("SELECT u FROM Url u WHERE u.isAvailable = true ORDER BY u.id LIMIT :limit")
    List<Url> findAvailableShortCodes(@Param("limit") int limit);
    
    /**
     * Find URLs that need to be marked as available (expired URLs)
     * @param now current timestamp
     * @return List of expired URLs
     */
    @Query("SELECT u FROM Url u WHERE u.isAvailable = false AND u.expiresAt IS NOT NULL AND u.expiresAt <= :now")
    List<Url> findExpiredUrlsToMarkAvailable(@Param("now") LocalDateTime now);
}
