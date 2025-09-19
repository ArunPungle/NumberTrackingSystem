
package com.data.service;

import com.data.entity.TrackingEntity;
import com.data.repository.TrackingRepository;
import com.data.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class TrackingServiceImpl implements TrackingService {

    private final TrackingRepository trackingRepository;
    private final SnowflakeIdGenerator idGenerator;

    public TrackingServiceImpl(TrackingRepository trackingRepository, SnowflakeIdGenerator idGenerator) {
        this.trackingRepository = trackingRepository;
        this.idGenerator = idGenerator;
    }

    @Override
    public String generate(String originCountry, String destinationCountry, Double weight, UUID customerId,
                           String customerName, String customerSlug, OffsetDateTime createdAt) {

        String trackingNumber = idGenerator.nextTrackingNumberBase36();

        TrackingEntity entity = new TrackingEntity();
        entity.setTrackingNumber(trackingNumber);
        entity.setOriginCountryId(originCountry);
        entity.setDestinationCountryId(destinationCountry);
        entity.setWeight(weight);
        entity.setCreatedAt(createdAt);
        entity.setCustomerId(customerId);
        entity.setCustomerName(customerName);
        entity.setCustomerSlug(customerSlug);

        trackingRepository.save(entity);

        return trackingNumber;
    }

    @Override
    public String registerTracking(String originCountry, String destinationCountry, Double weight, UUID customerId,
                                   String customerName, String customerSlug, OffsetDateTime createdAt) {

        String trackingNumber = idGenerator.nextTrackingNumberBase36();

        TrackingEntity entity = new TrackingEntity();
        entity.setTrackingNumber(trackingNumber);
        entity.setOriginCountryId(originCountry);
        entity.setDestinationCountryId(destinationCountry);
        entity.setWeight(weight);
        entity.setCreatedAt(createdAt);
        entity.setCustomerId(customerId);
        entity.setCustomerName(customerName);
        entity.setCustomerSlug(customerSlug);

        trackingRepository.save(entity);

        return trackingNumber;
    }
}


