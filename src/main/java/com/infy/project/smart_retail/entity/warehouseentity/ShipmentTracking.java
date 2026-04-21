package com.infy.project.smart_retail.entity.warehouseentity;

import com.infy.project.smart_retail.entity.ReorderRequest;
import com.infy.project.smart_retail.enums.ShipmentStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "shipment_tracking")
@NoArgsConstructor
public class ShipmentTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer shipmentId;

    private String carrierName;

    private LocalDate estimatedDeliveryDate;

    private LocalTime estimatedDeliveryTime;

    @Enumerated(EnumType.STRING)
    private ShipmentStatus status;

    // FK to reorderRequest
    @OneToOne
    @JoinColumn(name = "request_id", nullable = false)
    private ReorderRequest reorderRequest;

    private LocalDate deliveryDate; // nullable


}
