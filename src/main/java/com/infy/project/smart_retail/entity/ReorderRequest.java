package com.infy.project.smart_retail.entity;

import com.infy.project.smart_retail.entity.storeentity.Store;
import com.infy.project.smart_retail.entity.warehouseentity.WareHouse;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.enums.ReorderRequestUrgencies;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Data
@ToString
public class ReorderRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer reorderRequestId;

    private Integer quantity;

    private LocalDate estimatedDeliveryDate;
    private LocalDate issuedDate;

    @OneToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @Enumerated(EnumType.STRING)
    private ReorderRequestUrgencies reorderRequestUrgency;

    @Enumerated(EnumType.STRING)
    private ReorderRequestStatus reorderRequestStatus;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private Store store;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private WareHouse wareHouse;

}
