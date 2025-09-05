package com.vibecoding.poolitup.carPooling.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "ride_alerts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RideAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String origin;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean isActive;

    @Column
    private LocalDateTime lastNotificationSent;

    // Constructors
    public RideAlert() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }

    public RideAlert(User user, String origin, String destination) {
        this();
        this.user = user;
        this.origin = origin;
        this.destination = destination;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getLastNotificationSent() {
        return lastNotificationSent;
    }

    public void setLastNotificationSent(LocalDateTime lastNotificationSent) {
        this.lastNotificationSent = lastNotificationSent;
    }
}
