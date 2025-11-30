package com.travel.backend.controller;

import com.travel.backend.dto.TripDto;
import com.travel.backend.model.Trip;
import com.travel.backend.service.TripService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api") // Base mapping is /api
public class TripController {

    @Autowired
    private TripService tripService;

    // Helper method to convert DTO to Entity
    private Trip convertToEntity(TripDto tripDto) {
        Trip trip = new Trip();
        if (tripDto.getId() != null) {
            trip.setId(tripDto.getId());
        }
        trip.setTitle(tripDto.getTitle());
        trip.setDescription(tripDto.getDescription());
        trip.setPhotos(tripDto.getPhotos());
        trip.setTags(tripDto.getTags());
        trip.setLatitude(tripDto.getLatitude());
        trip.setLongitude(tripDto.getLongitude());

        // CRITICAL: Mapping the new author fields from DTO to Entity
        trip.setAuthorName(tripDto.getAuthorName());
        trip.setAuthorImageUrl(tripDto.getAuthorImageUrl());

        // authorId is set in the service layer for security.
        return trip;
    }

    // Helper method to convert Entity to DTO (Used for all responses)
    private TripDto convertToDto(Trip trip) {
        TripDto dto = new TripDto();
        dto.setId(trip.getId());
        dto.setTitle(trip.getTitle());
        dto.setDescription(trip.getDescription());
        dto.setPhotos(trip.getPhotos());
        dto.setTags(trip.getTags());
        dto.setLatitude(trip.getLatitude());
        dto.setLongitude(trip.getLongitude());

        // CRITICAL: Ensure the response includes the author display fields
        dto.setAuthorName(trip.getAuthorName());
        dto.setAuthorImageUrl(trip.getAuthorImageUrl());

        return dto;
    }

    // === PUBLIC ENDPOINTS (No Auth Required) ===

    // GET /api/public/trips - Returns DTOs
    @GetMapping("/public/trips")
    public List<TripDto> getAllPublicTrips(@RequestParam(required = false) String search) {
        List<Trip> trips;

        if (search != null && !search.trim().isEmpty()) {
            // Use the new search method in your service
            trips = tripService.searchTrips(search);
        } else {
            trips = tripService.findAll();
        }

        // Convert entities to DTOs
        return trips.stream().map(this::convertToDto).collect(Collectors.toList());
    }





    // GET /api/public/trips/{id} - Returns DTO
    @GetMapping("/public/trips/{id}")
    public ResponseEntity<TripDto> getPublicTripById(@PathVariable Long id) {
        Optional<Trip> trip = tripService.findById(id);
        // Convert to DTO before sending response
        return trip.map(this::convertToDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // === PROTECTED ENDPOINTS (JWT Auth Required) ===

    // POST /api/trips (Create or Update) - This is the primary POST method now
    @PostMapping("/trips")
    public ResponseEntity<TripDto> saveTrip(@RequestBody TripDto tripDto, @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        // 1. Convert DTO to Entity (mapping display fields)
        Trip trip = convertToEntity(tripDto);

        // 2. Save (Service adds authorId and performs security checks)
        Trip savedTrip = tripService.save(trip, userId);

        HttpStatus status = tripDto.getId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        // Convert back to DTO for response
        return new ResponseEntity<>(convertToDto(savedTrip), status);
    }

    // GET /api/trips/my-trips (Dashboard)
    @GetMapping("/trips/my-trips")
    public List<TripDto> getMyTrips(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        List<Trip> trips = tripService.findMyTrips(userId);
        // Convert to DTOs for client consistency
        return trips.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // GET /api/trips/{id} (For editing/owner check)
    @GetMapping("/trips/{id}")
    public ResponseEntity<TripDto> getTripByIdProtected(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Optional<Trip> trip = tripService.findById(id);
        if (trip.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // NOTE: TripService.findById does not perform an author check,
        // the client must handle permission or rely on the frontend routing.
        return trip.map(this::convertToDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    // DELETE /api/trips/{id}
    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrip(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        tripService.delete(id, userId);
    }
}