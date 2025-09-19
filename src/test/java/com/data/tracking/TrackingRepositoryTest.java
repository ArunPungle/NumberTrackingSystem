package com.data.tracking;

import com.data.entity.TrackingEntity;
import com.data.repository.TrackingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TrackingRepositoryTest {

    @Autowired
    private TrackingRepository repository;

    /** ✅ Save and find normal */
    @Test
    void testSaveAndFind() {
        TrackingEntity entity = createEntity("ABC123XYZ", 1.234, "Test Customer");
        repository.save(entity);

        Optional<TrackingEntity> found = repository.findByTrackingNumber("ABC123XYZ");
        assertTrue(found.isPresent());
        assertEquals("ABC123XYZ", found.get().getTrackingNumber());
    }

    /** ❌ Find non-existent */
    @Test
    void testFindByTrackingNumber_NotFound() {
        Optional<TrackingEntity> found = repository.findByTrackingNumber("NONEXISTENT");
        assertTrue(found.isEmpty());
    }

    /** ✅ Update entity */
    @Test
    void testUpdateTrackingEntity() {
        TrackingEntity entity = createEntity("UPDATE123", 2.0, "Update Test");
        repository.save(entity);

        entity.setWeight(5.0);
        repository.save(entity);

        Optional<TrackingEntity> updated = repository.findByTrackingNumber("UPDATE123");
        assertTrue(updated.isPresent());
        assertEquals(5.0, updated.get().getWeight());
    }

    /** ✅ Delete entity */
    @Test
    void testDeleteTrackingEntity() {
        TrackingEntity entity = createEntity("DELETE123", 3.0, "Delete Test");
        repository.save(entity);

        repository.delete(entity);
        Optional<TrackingEntity> deleted = repository.findByTrackingNumber("DELETE123");
        assertTrue(deleted.isEmpty());
    }

    private TrackingEntity createEntity(String trackingNumber, double weight, String customerName) {
        TrackingEntity entity = new TrackingEntity();
        entity.setTrackingNumber(trackingNumber);
        entity.setOriginCountryId("US");
        entity.setDestinationCountryId("IN");
        entity.setWeight(weight);
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setCustomerId(UUID.randomUUID());
        entity.setCustomerName(customerName);
        entity.setCustomerSlug(customerName.toLowerCase().replace(" ", "-"));
        return entity;
    }
}
