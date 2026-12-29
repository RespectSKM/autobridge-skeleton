package com.autobridge.repository;

import com.autobridge.domain.ImportRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportRecordRepository extends JpaRepository<ImportRecord, Long> {

    /** Loads each record with its vehicle in one query. */
    @EntityGraph(attributePaths = "vehicle")
    List<ImportRecord> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "vehicle")
    Optional<ImportRecord> findWithVehicleById(Long id);
}
