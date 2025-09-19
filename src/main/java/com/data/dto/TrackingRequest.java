
package com.data.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrackingRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$", message = "Origin country must be 2 uppercase letters")
    private String originCountryId;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$", message = "Destination country must be 2 uppercase letters")
    private String destinationCountryId;

    @NotNull
    @DecimalMin(value = "0.001", message = "Weight must be greater than 0")
    @Digits(integer = 6, fraction = 3, message = "Weight can have up to 6 digits and 3 decimals")
    private Double weight;

    @NotNull
    private UUID customerId;

    @NotBlank
    @Size(max = 200)
    private String customerName;

    @NotBlank
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Invalid customer slug format")
    private String customerSlug;

    @NotNull
    private OffsetDateTime createdAt; // RFC3339 timestamp
}

