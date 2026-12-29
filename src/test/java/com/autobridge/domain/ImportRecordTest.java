package com.autobridge.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ImportRecordTest {
    private final ImportRecord record = ImportRecord.register("AB-1",
            new Vehicle("Toyota", "Corolla", 2018, IdentifierType.VIN, "1HGCM82633A004352"),
            "Sample Importer", LocalDate.of(2026, 12, 25));

    @Test
    void changesStatusOnlyWithEvidence() {
        assertFalse(record.recordMilestone(ShipmentStatus.SHIPPED, " "));
        assertEquals(ShipmentStatus.REGISTERED, record.getStatus());

        assertTrue(record.recordMilestone(ShipmentStatus.SHIPPED, "BOL-123"));
        assertEquals(ShipmentStatus.SHIPPED, record.getStatus());
    }

    @Test
    void refusesToSkipAStage() {
        assertThrows(IllegalStateException.class,
                () -> record.recordMilestone(ShipmentStatus.RELEASED, "ref"));
    }
}
