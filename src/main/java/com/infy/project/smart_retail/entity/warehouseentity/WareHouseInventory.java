package com.infy.project.smart_retail.entity.warehouseentity;

import com.infy.project.smart_retail.entity.Product;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;



@Entity
@NoArgsConstructor
@ToString
@Data
public class WareHouseInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_id")
    private Integer wareHouseInventoryId;

    // MANY inventory records → ONE product
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // MANY inventory records → ONE warehouse
    @ManyToOne
    @JoinColumn(name = "wareHouseId", nullable = false)
    private WareHouse wareHouse;
}