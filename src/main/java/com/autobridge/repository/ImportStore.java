package com.autobridge.repository;

import com.autobridge.domain.ImportRecord;
import java.util.List;
import java.util.Optional;

/** Only the persistence operations that ImportService needs. */
public interface ImportStore {
    <S extends ImportRecord> S save(S record);

    List<ImportRecord> findAllByOrderByIdAsc();

    Optional<ImportRecord> findWithVehicleById(Long id);
}
