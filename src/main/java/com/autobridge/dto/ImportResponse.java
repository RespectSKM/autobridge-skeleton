package com.autobridge.dto;

import com.autobridge.domain.IdentifierType;
import com.autobridge.domain.ImportRecord;
import com.autobridge.domain.ShipmentStatus;
import com.autobridge.domain.Vehicle;
import java.time.LocalDate;

/** What the API returns. The importer's name is left out and the vehicle identifier is masked. */
public record ImportResponse(
        Long id,
        String reference,
        String make,
        String model,
        int yearMade,
        IdentifierType identifierType,
        String maskedIdentifier,
        ShipmentStatus status,
        LocalDate registeredOn) {

    public static ImportResponse from(ImportRecord record) {
        Vehicle vehicle = record.getVehicle();
        return new ImportResponse(record.getId(), record.getReference(), vehicle.getMake(), vehicle.getModel(),
                vehicle.getYearMade(), vehicle.getIdentifierType(), mask(vehicle.getIdentifier()),
                record.getStatus(), record.getRegisteredOn());
    }

    private static String mask(String identifier) {
        int visible = Math.min(4, identifier.length());
        return "*".repeat(identifier.length() - visible) + identifier.substring(identifier.length() - visible);
    }
}
