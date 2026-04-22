package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.warehouseentity.ShipmentTracking;
import com.infy.project.smart_retail.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentTrackingRepository extends JpaRepository<ShipmentTracking, Integer> {

    Optional<ShipmentTracking> findByReorderRequest_ReorderRequestId(Integer requestId);

    List<ShipmentTracking> findByStatus(ShipmentStatus status);
}