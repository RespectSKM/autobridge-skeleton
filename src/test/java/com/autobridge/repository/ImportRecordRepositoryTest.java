package com.autobridge.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.autobridge.domain.IdentifierType;
import com.autobridge.domain.ImportRecord;
import com.autobridge.domain.Vehicle;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class ImportRecordRepositoryTest {

    @Autowired
    private ImportRecordRepository repository;

    @Test
    void savesARecordTogetherWithItsVehicle() {
        Vehicle vehicle = new Vehicle("Toyota", "Corolla", 2018, IdentifierType.VIN, "1HGCM82633A004352");

        repository.saveAndFlush(ImportRecord.register("AB-TEST00000001", vehicle, "Sample Importer",
                LocalDate.of(2026, 12, 24)));
        List<ImportRecord> records = repository.findAllByOrderByIdAsc();

        assertEquals(1, records.size());
        assertNotNull(records.get(0).getId());
        assertEquals("Corolla", records.get(0).getVehicle().getModel());
    }
}
