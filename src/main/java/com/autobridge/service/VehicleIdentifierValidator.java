package com.autobridge.service;

import com.autobridge.domain.IdentifierType;
import com.autobridge.exception.InvalidImportException;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/** The one place that knows what a valid VIN or chassis number looks like (FR-04). */
@Component
public class VehicleIdentifierValidator {
    private static final Pattern VIN = Pattern.compile("[A-HJ-NPR-Z0-9]{17}");
    private static final Pattern CHASSIS = Pattern.compile("[A-Z0-9-]{6,20}");

    /** Returns the identifier trimmed and in capitals, or throws if it is not valid. */
    public String normalise(IdentifierType type, String raw) {
        String identifier = raw.trim().toUpperCase(Locale.ROOT);
        Pattern rule = type == IdentifierType.VIN ? VIN : CHASSIS;
        if (!rule.matcher(identifier).matches()) {
            throw new InvalidImportException(type == IdentifierType.VIN
                    ? "A VIN must have 17 letters or digits and cannot use I, O or Q"
                    : "A chassis number must have 6 to 20 letters, digits or hyphens");
        }
        return identifier;
    }
}
