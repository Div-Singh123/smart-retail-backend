package com.infy.project.smart_retail.entity.storeentity;

import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.enums.SensorStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Table(name = "Sensor")
@Data
@NoArgsConstructor
@ToString
public class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer sensorId;

    @Enumerated(EnumType.STRING)
    private SensorStatus sensorStatus;

    private Integer quantity;

    private Integer capacity;

    @Column(name = "product_expiry_date", nullable = false)
    private LocalDate productExpiryDate;

    // One sensor is mapped to one product
    @OneToOne
    @JoinColumn(name = "product_id")
    private Product product;
}
