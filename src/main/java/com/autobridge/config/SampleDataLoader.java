package com.autobridge.config;

import com.autobridge.domain.IdentifierType;
import com.autobridge.dto.CreateImportRequest;
import com.autobridge.service.ImportService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Adds made-up records, only when the "sample" profile is active and the table is empty. */
@Configuration
@Profile("sample")
public class SampleDataLoader {
    @Bean
    CommandLineRunner loadSampleData(ImportService service) {
        return args -> {
            if (service.findAll().isEmpty()) {
                service.register(new CreateImportRequest("Toyota", "Corolla", 2018,
                        IdentifierType.VIN, "1HGCM82633A004352", "Sample Importer One"));
                service.register(new CreateImportRequest("Honda", "CR-V", 2016,
                        IdentifierType.CHASSIS, "RW1-1001234", "Sample Importer Two"));
            }
        };
    }
}
