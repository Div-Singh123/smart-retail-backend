package com.infy.project.smart_retail.entity.warehouseentity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Entity
@Table(name = "warehouse")
@NoArgsConstructor
@ToString
public class WareHouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer wareHouseId;

    private String location;

    private String warehouseName;

    private Integer storageCapacity;

    @JoinColumn(name = "userId")
    private Integer userId;
}
