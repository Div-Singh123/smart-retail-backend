package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.ReorderRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReorderRequestRepository extends JpaRepository<ReorderRequest, Integer> {
    List<ReorderRequest> findReorderRequestByStore_StoreId(Integer storeId);
    List<ReorderRequest> findReorderRequestByWareHouse_WareHouseId(Integer wareHouseId);
}
