package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.warehouseentity.WareHouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WareHouseRepository extends JpaRepository<WareHouse,Long> {
    Optional<WareHouse> findWareHouseByUserId(Integer userId);
}
