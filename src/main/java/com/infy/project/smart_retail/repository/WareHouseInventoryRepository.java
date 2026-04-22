package com.infy.project.smart_retail.repository;


import com.infy.project.smart_retail.entity.warehouseentity.WareHouseInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WareHouseInventoryRepository extends JpaRepository<WareHouseInventory, Integer> {

    // Check if product exists in warehouse
    boolean existsByProduct_ProductIdAndWareHouse_WareHouseId(
            Integer productId, Integer wareHouseId
    );

    // Get all products available in a warehouse
    List<WareHouseInventory> findByWareHouse_WareHouseId(Integer wareHouseId);

    // Get all warehouses providing a particular product
    List<WareHouseInventory> findByProduct_ProductId(Integer productId);


}