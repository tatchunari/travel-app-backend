package com.travel.backend.model;

import com.travel.backend.config.StringListConverter;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.List;

@Getter
@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Converted to TEXT column in Postgres for comma-separated list of URLs
    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> photos;

    // Converted to TEXT column in Postgres for comma-separated list of tags
    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> tags;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    // --- Clerk Author Synchronization Fields ---

    // The Clerk user ID (string)
    @Column(name = "author_id", nullable = false)
    private String authorId;

    // The user's display name from Clerk
    @Column(name = "author_name")
    private String authorName;

    // The user's profile picture URL from Clerk
    @Column(name = "author_image_url", columnDefinition = "TEXT")
    private String authorImageUrl;

    // --- Getters and Setters ---

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public void setAuthorImageUrl(String authorImageUrl) {
        this.authorImageUrl = authorImageUrl;
    }
}