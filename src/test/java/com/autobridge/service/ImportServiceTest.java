package com.autobridge.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.autobridge.domain.IdentifierType;
import com.autobridge.domain.ImportRecord;
import com.autobridge.domain.ShipmentStatus;
import com.autobridge.dto.CreateImportRequest;
import com.autobridge.dto.ImportResponse;
import com.autobridge.exception.InvalidImportException;
import com.autobridge.repository.ImportStore;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class ImportServiceTest {
    private final ImportStore repository = mock(ImportStore.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-24T10:00:00Z"), ZoneOffset.UTC);
    private final ImportService service = new ImportService(repository,
            new VehicleIdentifierValidator(), () -> "AB-TEST00000001", clock);

    @Test
    void registersAValidVehicle() {
        when(repository.save(any(ImportRecord.class))).thenAnswer(call -> call.getArgument(0));

        ImportResponse response = service.register(new CreateImportRequest("Toyota", "Corolla", 2018,
                IdentifierType.VIN, "1hgcm82633a004352", "Sample Importer"));

        assertEquals("AB-TEST00000001", response.reference());
        assertEquals(ShipmentStatus.REGISTERED, response.status());
        assertEquals(LocalDate.of(2026, 12, 24), response.registeredOn());
        assertEquals("*************4352", response.maskedIdentifier());
    }

    @Test
    void rejectsAVinContainingTheLetterO() {
        CreateImportRequest request = new CreateImportRequest("Toyota", "Corolla", 2018,
                IdentifierType.VIN, "1HGCM82633A00435O", "Sample Importer");

        assertThrows(InvalidImportException.class, () -> service.register(request));
        verify(repository, never()).save(any(ImportRecord.class));
    }

    @Test
    void rejectsAFutureYearOfManufacture() {
        CreateImportRequest request = new CreateImportRequest("Honda", "CR-V", 2028,
                IdentifierType.CHASSIS, "RW1-1001234", "Sample Importer");

        assertThrows(InvalidImportException.class, () -> service.register(request));
        verify(repository, never()).save(any(ImportRecord.class));
    }
}
