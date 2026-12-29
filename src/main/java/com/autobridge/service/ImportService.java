package com.autobridge.service;

import com.autobridge.domain.IdentifierType;
import com.autobridge.domain.ImportRecord;
import com.autobridge.domain.Vehicle;
import com.autobridge.dto.CreateImportRequest;
import com.autobridge.dto.ImportResponse;
import com.autobridge.exception.ImportNotFoundException;
import com.autobridge.exception.InvalidImportException;
import com.autobridge.repository.ImportRecordRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ImportService {
    private static final Pattern VIN = Pattern.compile("[A-HJ-NPR-Z0-9]{17}");
    private static final Pattern CHASSIS = Pattern.compile("[A-Z0-9-]{6,20}");

    private final ImportRecordRepository repository;
    private final Clock clock;

    public ImportService(ImportRecordRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public ImportResponse register(CreateImportRequest request) {
        LocalDate today = LocalDate.now(clock);
        String identifier = request.identifier().trim().toUpperCase(Locale.ROOT);
        validateIdentifier(request.identifierType(), identifier);
        if (request.yearMade() > today.getYear() + 1) {
            throw new InvalidImportException("Year of manufacture cannot be later than " + (today.getYear() + 1));
        }
        Vehicle vehicle = new Vehicle(request.make().trim(), request.model().trim(), request.yearMade(),
                request.identifierType(), identifier);
        ImportRecord record = ImportRecord.register(newReference(), vehicle, request.importerName().trim(), today);
        return ImportResponse.from(repository.save(record));
    }

    @Transactional(readOnly = true)
    public List<ImportResponse> findAll() {
        return repository.findAllByOrderByIdAsc().stream().map(ImportResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ImportResponse findById(Long id) {
        return repository.findWithVehicleById(id)
                .map(ImportResponse::from)
                .orElseThrow(() -> new ImportNotFoundException(id));
    }

    private static void validateIdentifier(IdentifierType type, String identifier) {
        boolean valid = type == IdentifierType.VIN
                ? VIN.matcher(identifier).matches()
                : CHASSIS.matcher(identifier).matches();
        if (!valid) {
            throw new InvalidImportException(type == IdentifierType.VIN
                    ? "A VIN must have 17 letters or digits and cannot use I, O or Q"
                    : "A chassis number must have 6 to 20 letters, digits or hyphens");
        }
    }

    private static String newReference() {
        return "AB-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
    }
}
