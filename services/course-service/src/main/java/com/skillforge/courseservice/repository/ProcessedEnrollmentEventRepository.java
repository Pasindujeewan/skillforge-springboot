package com.skillforge.courseservice.repository;

import com.skillforge.courseservice.entity.ProcessedEnrollmentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProcessedEnrollmentEventRepository
        extends JpaRepository<ProcessedEnrollmentEvent, UUID> {

    @Modifying
    @Query(
            value = "INSERT INTO processed_enrollment_events (event_id, processed_at) "
                    + "VALUES (:eventId, CURRENT_TIMESTAMP) "
                    + "ON CONFLICT (event_id) DO NOTHING",
            nativeQuery = true
    )
    int insertIfNotProcessed(@Param("eventId") UUID eventId);
}
