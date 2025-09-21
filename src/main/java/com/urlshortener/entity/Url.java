package com.urlshortener.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "urls", indexes = {
    @Index(name = "idx_urls_short_code", columnList = "short_code"),
    @Index(name = "idx_urls_is_available", columnList = "is_available"),
    @Index(name = "idx_urls_created_by", columnList = "created_by"),
    @Index(name = "idx_urls_expires_at", columnList = "expires_at")
})
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "original_url")
    private String originalUrl; // Null when available

    @Column(name = "short_code", unique = true, nullable = false, length = 8)
    private String shortCode; // Fixed length: 8 characters

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true; // New field for prepopulated approach

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", referencedColumnName = "id")
    private User createdBy; // Foreign key to users table

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt; // Optional - null means never expires

    // Constructors
    public Url() {
        this.createdAt = LocalDateTime.now();
    }

    public Url(String originalUrl, String shortCode, User createdBy) {
        this();
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.createdBy = createdBy;
        this.isAvailable = false; // Mark as unavailable when assigned
    }

    public Url(String originalUrl, String shortCode, User createdBy, LocalDateTime expiresAt) {
        this(originalUrl, shortCode, createdBy);
        this.expiresAt = expiresAt;
    }

    public Url(String shortCode) {
        this();
        this.shortCode = shortCode;
        this.isAvailable = true; // Mark as available for prepopulation
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    // Utility methods
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isActive() {
        return !isExpired();
    }

    public boolean isPermanent() {
        return expiresAt == null;
    }

    public boolean isAvailable() {
        return isAvailable != null && isAvailable;
    }

    public void markAsAvailable() {
        this.isAvailable = true;
        this.originalUrl = null;
        this.createdBy = null;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = null;
    }

    public void markAsUnavailable() {
        this.isAvailable = false;
    }

    @PreUpdate
    public void preUpdate() {
        // This method is called before updating the entity
        // You can add any pre-update logic here if needed
    }

    @Override
    public String toString() {
        return "Url{" +
                "id=" + id +
                ", originalUrl='" + originalUrl + '\'' +
                ", shortCode='" + shortCode + '\'' +
                ", createdBy=" + (createdBy != null ? createdBy.getId() : null) +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
