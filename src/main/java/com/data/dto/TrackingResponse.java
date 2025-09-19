
package com.data.dto;

import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrackingResponse {

    public String tracking_number;
    private OffsetDateTime createdAt;

    public TrackingResponse(String trackingNumber, OffsetDateTime createdAt) {
        this.tracking_number = trackingNumber;
        this.createdAt = createdAt;
    }
}

