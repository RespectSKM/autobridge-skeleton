package com.autobridge.service;

import com.autobridge.domain.ImportRecord;
import com.autobridge.domain.Vehicle;
import com.autobridge.dto.CreateImportRequest;
import com.autobridge.dto.ImportResponse;
import com.autobridge.exception.ImportNotFoundException;
import com.autobridge.exception.InvalidImportException;
import com.autobridge.repository.ImportStore;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ImportService {
    private final ImportStore store;
    private final VehicleIdentifierValidator validator;
    private final ReferenceGenerator references;
    private final Clock clock;

    public ImportService(ImportStore store, VehicleIdentifierValidator validator,
                         ReferenceGenerator references, Clock clock) {
        this.store = store;
        this.validator = validator;
        this.references = references;
        this.clock = clock;
    }

    @Transactional
    public ImportResponse register(CreateImportRequest request) {
        LocalDate today = LocalDate.now(clock);
        String identifier = validator.normalise(request.identifierType(), request.identifier());
        if (request.yearMade() > today.getYear() + 1) {
            throw new InvalidImportException("Year of manufacture cannot be later than " + (today.getYear() + 1));
        }
        Vehicle vehicle = new Vehicle(request.make().trim(), request.model().trim(), request.yearMade(),
                request.identifierType(), identifier);
        ImportRecord record = ImportRecord.register(references.next(), vehicle, request.importerName().trim(), today);
        return ImportResponse.from(store.save(record));
    }

    @Transactional(readOnly = true)
    public List<ImportResponse> findAll() {
        return store.findAllByOrderByIdAsc().stream().map(ImportResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ImportResponse findById(Long id) {
        return store.findWithVehicleById(id)
                .map(ImportResponse::from)
                .orElseThrow(() -> new ImportNotFoundException(id));
    }
}
