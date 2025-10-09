package com.data.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tracking_numbers")
@Getter
@Setter
public class TrackingEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "tracking_number", nullable = false, unique = true, length = 32)
	private String trackingNumber;

	@Column(name = "origin_country_id", length = 2, nullable = false)
	private String originCountryId;

	@Column(name = "destination_country_id", length = 2, nullable = false)
	private String destinationCountryId;

	@Column(nullable = false, scale = 3)
	private Double weight;

	@Column(name = "created_at", nullable = false)
	private OffsetDateTime createdAt;

	@Column(name = "customer_id", nullable = false)
	private UUID customerId;

	@Column(name = "customer_name", length = 200, nullable = false)
	private String customerName;

	@Column(name = "customer_slug", nullable = false)
	private String customerSlug;

    private String abc;

    private String xyz;

}
