package com.urlshortener.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "url_clicks", indexes = {
    @Index(name = "idx_url_clicks_url_id", columnList = "url_id"),
    @Index(name = "idx_url_clicks_clicked_at", columnList = "clicked_at"),
    @Index(name = "idx_url_clicks_ip_address", columnList = "ip_address"),
    @Index(name = "idx_url_clicks_country", columnList = "country")
})
public class UrlClick {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "url_id", nullable = false, referencedColumnName = "id")
    private Url url; // Foreign key to urls table

    @Column(name = "clicked_at", nullable = false)
    private LocalDateTime clickedAt;

    @Column(name = "ip_address", length = 45) // IPv6 can be up to 45 characters
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "referrer", length = 500)
    private String referrer;

    @Column(name = "country", length = 2) // ISO country code
    private String country;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "device_type", length = 50)
    private String deviceType; // mobile, desktop, tablet

    @Column(name = "browser", length = 100)
    private String browser; // Chrome, Firefox, Safari, etc.

    @Column(name = "operating_system", length = 100)
    private String operatingSystem; // Windows, macOS, Linux, etc.

    // Constructors
    public UrlClick() {
        this.clickedAt = LocalDateTime.now();
    }

    public UrlClick(Url url, String ipAddress, String userAgent) {
        this();
        this.url = url;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }

    public UrlClick(Url url, String ipAddress, String userAgent, String referrer) {
        this(url, ipAddress, userAgent);
        this.referrer = referrer;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Url getUrl() {
        return url;
    }

    public void setUrl(Url url) {
        this.url = url;
    }

    public LocalDateTime getClickedAt() {
        return clickedAt;
    }

    public void setClickedAt(LocalDateTime clickedAt) {
        this.clickedAt = clickedAt;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getReferrer() {
        return referrer;
    }

    public void setReferrer(String referrer) {
        this.referrer = referrer;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    // Utility methods
    public boolean isFromSameCountry(String otherCountry) {
        return country != null && country.equals(otherCountry);
    }

    public boolean isFromSameCity(String otherCity) {
        return city != null && city.equals(otherCity);
    }

    public boolean isMobile() {
        return "mobile".equalsIgnoreCase(deviceType);
    }

    public boolean isDesktop() {
        return "desktop".equalsIgnoreCase(deviceType);
    }

    public boolean isTablet() {
        return "tablet".equalsIgnoreCase(deviceType);
    }

    @Override
    public String toString() {
        return "UrlClick{" +
                "id=" + id +
                ", url=" + (url != null ? url.getId() : null) +
                ", clickedAt=" + clickedAt +
                ", ipAddress='" + ipAddress + '\'' +
                ", userAgent='" + userAgent + '\'' +
                ", referrer='" + referrer + '\'' +
                ", country='" + country + '\'' +
                ", city='" + city + '\'' +
                ", deviceType='" + deviceType + '\'' +
                ", browser='" + browser + '\'' +
                ", operatingSystem='" + operatingSystem + '\'' +
                '}';
    }
}
