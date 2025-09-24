package com.mountblue.Youtube_Clone.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Users implements Serializable
{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public List<Long> getLikedVideoIds() {
        return likedVideoIds;
    }

    public void setLikedVideoIds(List<Long> likedVideoIds) {
        this.likedVideoIds = likedVideoIds;
    }


    @ElementCollection
    @CollectionTable(
            name = "user_liked_video_ids",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Column(name = "video_id")
    private List<Long> likedVideoIds = new ArrayList<>();

    public List<Long> getDislikedVideoIds() {
        return dislikedVideoIds;
    }

    public void setDislikedVideoIds(List<Long> dislikedVideoIds) {
        this.dislikedVideoIds = dislikedVideoIds;
    }

    public List<Users> getSubscribedChannels() {
        return subscribedChannels;
    }

    public void setSubscribedChannels(List<Users> subscribedChannels) {
        this.subscribedChannels = subscribedChannels;
    }

    public List<Users> getSubscribers() {
        return subscribers;
    }

    public void setSubscribers(List<Users> subscribers) {
        this.subscribers = subscribers;
    }

    @ElementCollection
    @CollectionTable(
            name = "user_disliked_video_ids",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Column(name = "video_id")
    private List<Long> dislikedVideoIds = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "user_subscribed_channels",
            joinColumns = @JoinColumn(name = "subscriber_id"), // Subscriber
            inverseJoinColumns = @JoinColumn(name = "subscribed_id") // Subscribed-to user
    )
    private List<Users> subscribedChannels;

    // Users who have subscribed to this user
    @ManyToMany(mappedBy = "subscribedChannels")
    private List<Users> subscribers;

    public Users() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}