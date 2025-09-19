package com.data.tracking;

import com.data.util.SnowflakeIdGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SnowflakeIdGeneratorTest {

    /** Helper to create generator with valid nodeId */
    private SnowflakeIdGenerator createGenerator() {
        return new SnowflakeIdGenerator(1L); // nodeId = 1
    }

    @Test
    void testNextTrackingNumberBase36_UniqueAndFormat() {
        SnowflakeIdGenerator generator = createGenerator();

        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String id = generator.nextTrackingNumberBase36();
            assertNotNull(id, "Generated ID should not be null");
            assertFalse(id.isEmpty(), "Generated ID should not be empty");
            assertTrue(id.matches("[0-9A-Z]+"), "ID should be uppercase alphanumeric");
            assertTrue(ids.add(id), "ID should be unique");
        }
    }

    @Test
    void testMultipleCallsDifferentIds() {
        SnowflakeIdGenerator generator = createGenerator();

        String id1 = generator.nextTrackingNumberBase36();
        String id2 = generator.nextTrackingNumberBase36();
        String id3 = generator.nextTrackingNumberBase36();

        assertNotEquals(id1, id2, "First and second IDs should be unique");
        assertNotEquals(id2, id3, "Second and third IDs should be unique");
        assertNotEquals(id1, id3, "First and third IDs should be unique");
    }

    @Test
    void testGeneratedIdLength() {
        SnowflakeIdGenerator generator = createGenerator();

        String id = generator.nextTrackingNumberBase36();
        assertTrue(id.length() > 0, "Generated ID length should be greater than 0");
        assertTrue(id.length() <= 16, "Generated ID length should not exceed 16 characters");
    }

    @Test
    void testNodeIdOutOfRange() {
        // nodeId negative
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(-1));

        // nodeId too large (maxNodeId = 1023)
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(1024));
    }
}
