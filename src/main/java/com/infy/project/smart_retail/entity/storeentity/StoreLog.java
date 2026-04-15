package com.infy.project.smart_retail.entity.storeentity;

import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.enums.LogTypes;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StoreLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Integer logId;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_type", nullable = false)
    private LogTypes logType;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", foreignKey = @ForeignKey(name = "fk_store_log_product"))
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sensor_id", foreignKey = @ForeignKey(name = "fk_store_log_sensor"))
    private Sensor sensor;
}
