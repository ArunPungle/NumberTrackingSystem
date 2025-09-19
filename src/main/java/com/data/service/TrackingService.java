
package com.data.service;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface TrackingService {

    String generate(String originCountry, String destinationCountry, Double weight, UUID customerId,
                    String customerName, String customerSlug, OffsetDateTime createdAt);

    String registerTracking(String originCountry, String destinationCountry, Double weight, UUID customerId,
                            String customerName, String customerSlug, OffsetDateTime createdAt);
}

