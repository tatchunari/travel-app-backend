package com.travel.backend.service;

import com.travel.backend.model.Trip;
import com.travel.backend.repository.TripRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    // Create or Update a Trip (Business logic: Set author ID and map display data)
    public Trip save(Trip trip, String userId) {
        // Essential security step: The server sets the immutable authorId based on the validated JWT
        trip.setAuthorId(userId);

        // Map display data provided by the DTO (now present in the Trip object)
        // Note: The authorName and authorImageUrl must be set on the Trip object
        // by the Controller before calling this method, usually via the DTO mapper.
        // Assuming the Controller maps DTO to Trip *before* calling save(Trip, userId)

        return tripRepository.save(trip);
    }

    // Delete a Trip (Business logic: Security check)
    public void delete(Long tripId, String userId) {
        Optional<Trip> tripOptional = tripRepository.findById(tripId);

        if (tripOptional.isEmpty()) {
            throw new RuntimeException("Trip not found with ID: " + tripId);
        }

        Trip trip = tripOptional.get();

        // CRITICAL CHECK: Ensure the user ID matches the trip's author ID
        if (!trip.getAuthorId().equals(userId)) {
            // Spring will map this to a 403 Forbidden error
            throw new SecurityException("User " + userId + " is not authorized to delete trip " + tripId);
        }

        tripRepository.delete(trip);
    }

    // Query: Find a single trip by ID
    public Optional<Trip> findById(Long id) {
        return tripRepository.findById(id);
    }

    // Query: Find all trips (for the public list)
    public List<Trip> findAll() {
        return tripRepository.findAll();
    }

    // Query: Find trips created by the current user (for the Dashboard)
    public List<Trip> findMyTrips(String userId) {
        return tripRepository.findByAuthorId(userId);
    }

    // Query: Find trips by Title or Tags
    public List<Trip> searchTrips(String query) {
        if (query == null || query.trim().isEmpty()) {
            return tripRepository.findAll();
        }

        return tripRepository.searchByTitleOrTags(query.trim());
    }

}