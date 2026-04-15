package com.infy.project.smart_retail.dto.warehousedto;



import com.infy.project.smart_retail.enums.ShipmentStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ShipmentTrackingDTO {

    private Integer shipmentId;

    @NotBlank(message = "Carrier name is required")
    @Size(max = 255, message = "Carrier name must not exceed 255 characters")
    private String carrierName;

    @NotNull(message = "Estimated delivery date is required")
    @FutureOrPresent(message = "Estimated delivery date cannot be in the past")
    private LocalDate estimatedDeliveryDate;

    @NotNull(message = "Estimated delivery time is required")
    private LocalTime estimatedDeliveryTime;

    @NotNull(message = "Shipment status is required")
    private ShipmentStatus status;

    @NotNull(message = "Request ID is required")
    @Positive(message = "Request ID must be a positive number")
    private Integer requestId;

    // Nullable, but if present should not be in the future
    @PastOrPresent(message = "Delivery date cannot be in the future")
    private LocalDate deliveryDate;
}