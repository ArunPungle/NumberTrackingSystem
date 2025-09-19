package com.data.tracking;

import com.data.controller.TrackingController;
import com.data.exception.GlobalExceptionHandler;
import com.data.service.TrackingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private TrackingService trackingService;
    private TrackingController controller;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        trackingService = mock(TrackingService.class);
        controller = new TrackingController(trackingService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ================= GET endpoint tests =================
    @Test
    void testGetValidationExceptionHandled() throws Exception {
        // Missing required query params
        mockMvc.perform(get("/api/next-tracking-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void testGetGenericExceptionHandled() throws Exception {
        // Simulate service throwing runtime exception
        when(trackingService.generate(any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/next-tracking-number")
                        .param("originCountryId", "US")
                        .param("destinationCountryId", "IN")
                        .param("weight", "1.5")
                        .param("customerId", UUID.randomUUID().toString())
                        .param("customerName", "Test")
                        .param("customerSlug", "test"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ================= POST endpoint tests =================
    @Test
    void testPostValidationExceptionHandled() throws Exception {
        // Send invalid JSON: missing required fields
        String invalidJson = "{}";

        mockMvc.perform(post("/api/tracking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void testPostGenericExceptionHandled() throws Exception {
        when(trackingService.registerTracking(any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        String validJson = "{\n" +
                "  \"originCountryId\": \"US\",\n" +
                "  \"destinationCountryId\": \"IN\",\n" +
                "  \"weight\": 1.0,\n" +
                "  \"customerId\": \"" + UUID.randomUUID() + "\",\n" +
                "  \"customerName\": \"Test\",\n" +
                "  \"customerSlug\": \"test\"\n" +
                "}";

        mockMvc.perform(post("/api/tracking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
