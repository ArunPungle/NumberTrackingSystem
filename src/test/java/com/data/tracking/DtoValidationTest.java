package com.data.tracking;

import com.data.dto.TrackingRequest;
import com.data.dto.TrackingResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // ================= TrackingRequest Tests =================
    @Test
    void testValidTrackingRequest() {
        TrackingRequest request = createValidTrackingRequest();
        Set<ConstraintViolation<TrackingRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Valid TrackingRequest should have no violations");
    }

    @Test
    void testEmptyTrackingRequest() {
        TrackingRequest request = new TrackingRequest();
        Set<ConstraintViolation<TrackingRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Empty TrackingRequest should have violations");

        assertFieldViolations(violations, "originCountryId", "destinationCountryId",
                "weight", "customerId", "customerName", "customerSlug");
    }

    @Test
    void testPartialInvalidTrackingRequest() {
        TrackingRequest request = new TrackingRequest();
        request.setOriginCountryId("U"); // invalid length
        request.setDestinationCountryId("IND"); // invalid length
        request.setWeight(0.0); // less than min
        request.setCustomerId(null);
        request.setCustomerName(""); // blank
        request.setCustomerSlug("Invalid slug!"); // invalid pattern

        Set<ConstraintViolation<TrackingRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Partial invalid TrackingRequest should have violations");

        assertFieldViolations(violations, "originCountryId", "destinationCountryId",
                "weight", "customerId", "customerName", "customerSlug");
    }

    private TrackingRequest createValidTrackingRequest() {
        TrackingRequest request = new TrackingRequest();
        request.setOriginCountryId("US");
        request.setDestinationCountryId("IN");
        request.setWeight(1.234);
        request.setCustomerId(UUID.randomUUID());
        request.setCustomerName("Test Customer");
        request.setCustomerSlug("test-customer");
        // No need to set createdAt anymore
        return request;
    }

    private void assertFieldViolations(Set<ConstraintViolation<TrackingRequest>> violations, String... fields) {
        for (String field : fields) {
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(field)),
                    field + " should have validation error");
        }
    }

    // ================= TrackingResponse Tests =================
    @Test
    void testTrackingResponseConstructorAndGettersSetters() {
        OffsetDateTime now = OffsetDateTime.now();
        TrackingResponse response = new TrackingResponse("ABC123XYZ", now);

        // Test getters
        assertEquals("ABC123XYZ", response.getTracking_number());
        assertEquals(now, response.getCreatedAt());

        // Test setters
        OffsetDateTime newTime = now.plusDays(1);
        response.setCreatedAt(newTime);
        response.setTracking_number("XYZ987ABC");

        assertEquals("XYZ987ABC", response.getTracking_number());
        assertEquals(newTime, response.getCreatedAt());
    }

    @Test
    void testTrackingResponseMultipleUpdates() {
        TrackingResponse response = new TrackingResponse("INIT123", OffsetDateTime.now());

        for (int i = 0; i < 3; i++) {
            String tracking = "TRACK" + i;
            OffsetDateTime time = OffsetDateTime.now().plusHours(i);
            response.setTracking_number(tracking);
            response.setCreatedAt(time);

            assertEquals(tracking, response.getTracking_number());
            assertEquals(time, response.getCreatedAt());
        }
    }

    @Test
    void testTrackingResponseNullValues() {
        TrackingResponse response = new TrackingResponse(null, null);

        assertNull(response.getTracking_number(), "Tracking number should be null");
        assertNull(response.getCreatedAt(), "CreatedAt should be null");

        response.setTracking_number("NEW123");
        response.setCreatedAt(OffsetDateTime.now());

        assertNotNull(response.getTracking_number(), "Tracking number should not be null after set");
        assertNotNull(response.getCreatedAt(), "CreatedAt should not be null after set");
    }
}
