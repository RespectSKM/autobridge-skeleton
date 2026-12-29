package com.autobridge.dto;

import com.autobridge.domain.IdentifierType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateImportRequest(
        @NotBlank @Size(max = 50) String make,
        @NotBlank @Size(max = 50) String model,
        @NotNull @Min(1950) @Max(2100) Integer yearMade,
        @NotNull IdentifierType identifierType,
        @NotBlank @Size(max = 20) String identifier,
        @NotBlank @Size(max = 100) String importerName) {
}
