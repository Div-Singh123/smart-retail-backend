package com.infy.project.smart_retail.dto.warehousedto;



import com.infy.project.smart_retail.enums.ShipmentStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ShipmentTrackingDTO {

    private Integer shipmentId;

    @NotBlank(message = "{shipment.carrierName.blank}")
    @Size(max = 255, message = "{shipment.carrierName.size}")
    private String carrierName;

    @NotNull(message = "{shipment.estimatedDeliveryDate.null}")
    @FutureOrPresent(message = "{shipment.estimatedDeliveryDate.past}")
    private LocalDate estimatedDeliveryDate;

    @NotNull(message = "{shipment.estimatedDeliveryTime.null}")
    private LocalTime estimatedDeliveryTime;

    @NotNull(message = "{shipment.status.null}")
    private ShipmentStatus status;

    @NotNull(message = "{shipment.requestId.null}")
    @Positive(message = "{shipment.requestId.positive}")
    private Integer requestId;

    //System-managed field (DO NOT validate / DO NOT trust user input)
    private LocalDate deliveryDate;
}