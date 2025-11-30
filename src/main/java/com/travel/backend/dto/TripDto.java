package com.travel.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class TripDto {

    private Long id;

    // 1. Title: Required (must not be empty) and size constraints
    @NotBlank(message = "Destination name is required.")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters.")
    private String title;

    // 2. Description: Required and size constraints
    @NotBlank(message = "Destination description is required.")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters.")
    private String description;

    // 3. Photos: Required, must be present, and must contain at least 4 items
    @NotNull(message = "The photos list is required.")
    @Size(min = 4, message = "A minimum of 4 images must be uploaded.")
    private List<String> photos;

    // 4. Latitude: Required and range constraints
    @NotNull(message = "Latitude is required.")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.")
    private Double latitude;

    // 5. Longitude: Required and range constraints
    @NotNull(message = "Longitude is required.")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.")
    private Double longitude;

    // 6. Tags: Optional but limited in size
    @Size(max = 10, message = "A maximum of 10 tags are allowed.")
    private List<String> tags;

    // --- Author Synchronization Fields ---
    private String authorName;
    private String authorImageUrl;
}