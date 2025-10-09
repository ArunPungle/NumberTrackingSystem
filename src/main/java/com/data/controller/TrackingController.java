package com.data.controller;

import com.data.dto.TrackingRequest;
import com.data.dto.TrackingResponse;
import com.data.service.TrackingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Validated
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    // GET endpoint: createdAt will use current server time
    @GetMapping("/next-tracking-number")
    public ResponseEntity<TrackingResponse> nextTrackingNumber(
            @RequestParam @Pattern(regexp = "^[A-Z]{2}$") String originCountryId,
            @RequestParam @Pattern(regexp = "^[A-Z]{2}$") String destinationCountryId,
            @RequestParam @DecimalMin("0.001") @Digits(integer = 6, fraction = 3) Double weight,
            @RequestParam UUID customerId,
            @RequestParam @NotBlank @Size(max = 200) String customerName,
            @RequestParam @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$") String customerSlug
    ) {
        // Use current server time
        OffsetDateTime createdAt = OffsetDateTime.now();

        String trackingNumber = trackingService.generate(
                originCountryId, destinationCountryId, weight, customerId, customerName, customerSlug, createdAt
        );

        TrackingResponse response = new TrackingResponse(trackingNumber, createdAt);
        return ResponseEntity.ok(response);
    }

    // POST endpoint remains the same
    @PostMapping("/tracking")
    public ResponseEntity<TrackingResponse> registerTracking(@Valid @RequestBody TrackingRequest request) {
        // Use current server time for createdAt if not provided in request
        OffsetDateTime createdAt = OffsetDateTime.now();

        String trackingNumber = trackingService.registerTracking(
                request.getOriginCountryId(),
                request.getDestinationCountryId(),
                request.getWeight(),
                request.getCustomerId(),
                request.getCustomerName(),
                request.getCustomerSlug(),
                createdAt
        );

        TrackingResponse response = new TrackingResponse(trackingNumber, createdAt);
        return ResponseEntity.ok(response);

        @GetMapping("/user")
        public String getUser(){
            System.out.println("user detail api in feature");
            return "user information";
            System.out.print("changes");
        }

    }
}
