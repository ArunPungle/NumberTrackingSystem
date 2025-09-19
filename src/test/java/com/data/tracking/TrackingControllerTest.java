package com.data.tracking;

import com.data.controller.TrackingController;
import com.data.dto.TrackingRequest;
import com.data.dto.TrackingResponse;
import com.data.service.TrackingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TrackingControllerTest {

    private TrackingService trackingService;
    private TrackingController controller;

    @BeforeEach
    void setUp() {
        trackingService = mock(TrackingService.class);
        controller = new TrackingController(trackingService);
    }

    /** ✅ POST /tracking happy path */
    @Test
    void testRegisterTracking() {
        TrackingRequest request = createValidTrackingRequest();
        OffsetDateTime now = OffsetDateTime.now();

        when(trackingService.registerTracking(
                anyString(),
                anyString(),
                anyDouble(),
                any(UUID.class),
                anyString(),
                anyString(),
                any(OffsetDateTime.class)
        )).thenReturn("ABC123XYZ");

        ResponseEntity<TrackingResponse> response = controller.registerTracking(request);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals("ABC123XYZ", response.getBody().getTracking_number());
        assertNotNull(response.getBody().getCreatedAt());
    }

    /** ✅ GET /next-tracking-number happy path */
    @Test
    void testNextTrackingNumber() {
        OffsetDateTime now = OffsetDateTime.now();
        when(trackingService.generate(
                anyString(),
                anyString(),
                anyDouble(),
                any(UUID.class),
                anyString(),
                anyString(),
                any(OffsetDateTime.class)
        )).thenReturn("XYZ987ABC");

        ResponseEntity<TrackingResponse> response = controller.nextTrackingNumber(
                "US", "IN", 1.234, UUID.randomUUID(), "Test Customer", "test-customer"
        );

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals("XYZ987ABC", response.getBody().getTracking_number());
        assertNotNull(response.getBody().getCreatedAt());
    }

    /** ❌ Null request should throw exception for registerTracking */
    @Test
    void testRegisterTracking_NullRequest() {
        assertThrows(NullPointerException.class, () -> controller.registerTracking(null));
    }

    /** ❌ Service throws exception for registerTracking */
    @Test
    void testRegisterTracking_ServiceThrowsException() {
        TrackingRequest request = createValidTrackingRequest();

        when(trackingService.registerTracking(
                anyString(),
                anyString(),
                anyDouble(),
                any(UUID.class),
                anyString(),
                anyString(),
                any(OffsetDateTime.class)
        )).thenThrow(new RuntimeException("Service failure"));

        Exception exception = assertThrows(RuntimeException.class, () -> controller.registerTracking(request));
        assertEquals("Service failure", exception.getMessage());
    }

    /** ❌ Service throws exception for nextTrackingNumber */
    @Test
    void testNextTrackingNumber_ServiceThrowsException() {
        when(trackingService.generate(
                anyString(),
                anyString(),
                anyDouble(),
                any(UUID.class),
                anyString(),
                anyString(),
                any(OffsetDateTime.class)
        )).thenThrow(new RuntimeException("Service failure"));

        Exception exception = assertThrows(RuntimeException.class, () ->
                controller.nextTrackingNumber("US", "IN", 1.234, UUID.randomUUID(), "Test Customer", "test-customer")
        );
        assertEquals("Service failure", exception.getMessage());
    }

    /** Helper method to create valid TrackingRequest */
    private TrackingRequest createValidTrackingRequest() {
        TrackingRequest request = new TrackingRequest();
        request.setOriginCountryId("US");
        request.setDestinationCountryId("IN");
        request.setWeight(1.234);
        request.setCustomerId(UUID.randomUUID());
        request.setCustomerName("Test Customer");
        request.setCustomerSlug("test-customer");
        return request;
    }
}
