package com.travel.backend.repository;

import com.travel.backend.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByAuthorId(String authorId);

    @Query("""
        SELECT t FROM Trip t
        WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(t.tags) LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    List<Trip> searchByTitleOrTags(String keyword);
}
