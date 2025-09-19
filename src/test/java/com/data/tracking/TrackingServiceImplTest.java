package com.data.tracking;

import com.data.entity.TrackingEntity;
import com.data.repository.TrackingRepository;
import com.data.service.TrackingServiceImpl;
import com.data.util.SnowflakeIdGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TrackingServiceImplTest {

    private TrackingRepository repository;
    private SnowflakeIdGenerator generator;
    private TrackingServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(TrackingRepository.class);
        generator = new SnowflakeIdGenerator(1); // valid nodeId
        service = new TrackingServiceImpl(repository, generator);
    }

    /** ✅ Happy path: generate a tracking number */
    @Test
    void testGenerateTrackingNumber() {
        OffsetDateTime now = OffsetDateTime.now();
        String trackingNumber = service.generate(
                "US", "IN", 1.234,
                UUID.randomUUID(), "Test Customer", "test-customer", now);

        assertNotNull(trackingNumber);
        assertTrue(trackingNumber.matches("^[A-Z0-9]{1,16}$"));
        verify(repository, times(1)).save(any(TrackingEntity.class));
    }

    /** ✅ Multiple calls produce unique numbers */
    @Test
    void testGenerateUniqueNumbers() {
        OffsetDateTime now = OffsetDateTime.now();
        String num1 = service.generate("US", "IN", 1.0, UUID.randomUUID(), "A", "a", now);
        String num2 = service.generate("US", "IN", 2.0, UUID.randomUUID(), "B", "b", now);

        assertNotEquals(num1, num2, "Each call should create a unique tracking number");
    }

    /** ✅ Repository receives all fields correctly */
    @Test
    void testRepositorySaveFields() {
        UUID customerId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();

        service.generate("FR", "DE", 5.678, customerId, "Customer X", "customer-x", now);

        verify(repository).save(argThat(entity -> {
            assertEquals("FR", entity.getOriginCountryId());
            assertEquals("DE", entity.getDestinationCountryId());
            assertEquals(5.678, entity.getWeight());
            assertNotNull(entity.getTrackingNumber());
            assertEquals(now, entity.getCreatedAt());
            assertEquals(customerId, entity.getCustomerId());
            assertEquals("Customer X", entity.getCustomerName());
            assertEquals("customer-x", entity.getCustomerSlug());
            return true;
        }));
    }

    /** ✅ SnowflakeIdGenerator produces unique alphanumeric IDs */
    @Test
    void testSnowflakeIdGenerator() {
        SnowflakeIdGenerator gen = new SnowflakeIdGenerator(1);
        String id1 = gen.nextTrackingNumberBase36();
        String id2 = gen.nextTrackingNumberBase36();

        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
        assertTrue(id1.matches("^[A-Z0-9]+$"));
        assertTrue(id2.matches("^[A-Z0-9]+$"));
    }

    /** ✅ Invalid nodeId should throw exception */
    @Test
    void testGeneratorInvalidNode() {
        assertThrows(IllegalArgumentException.class,
                () -> new SnowflakeIdGenerator(-1));
        assertThrows(IllegalArgumentException.class,
                () -> new SnowflakeIdGenerator(1024)); // maxNodeId = 1023
    }

    /** ✅ registerTracking works same as generate */
    @Test
    void testRegisterTracking() {
        OffsetDateTime now = OffsetDateTime.now();
        String trackingNumber = service.registerTracking(
                "JP", "KR", 2.345, UUID.randomUUID(), "Customer Y", "customer-y", now);

        assertNotNull(trackingNumber);
        assertTrue(trackingNumber.matches("^[A-Z0-9]{1,16}$"));
        verify(repository, times(1)).save(any(TrackingEntity.class));
    }
}
