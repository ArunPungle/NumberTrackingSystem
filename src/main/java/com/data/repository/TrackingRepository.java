package com.data.repository;

import com.data.entity.TrackingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrackingRepository extends JpaRepository<TrackingEntity, Long> {
	Optional<TrackingEntity> findByTrackingNumber(String trackingNumber);
}
