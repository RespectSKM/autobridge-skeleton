package com.autobridge.repository;

import com.autobridge.domain.ImportRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportRecordRepository extends JpaRepository<ImportRecord, Long>, ImportStore {

    /** Loads each record with its vehicle in one query. */
    @Override
    @EntityGraph(attributePaths = "vehicle")
    List<ImportRecord> findAllByOrderByIdAsc();

    @Override
    @EntityGraph(attributePaths = "vehicle")
    Optional<ImportRecord> findWithVehicleById(Long id);
}
