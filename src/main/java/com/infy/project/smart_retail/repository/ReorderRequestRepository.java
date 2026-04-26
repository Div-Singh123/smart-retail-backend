package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.ReorderRequest;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReorderRequestRepository extends JpaRepository<ReorderRequest, Integer> {
    List<ReorderRequest> findReorderRequestByStore_StoreId(Integer storeId);
    List<ReorderRequest> findReorderRequestByWareHouse_WareHouseId(Integer wareHouseId);
    Long countByReorderRequestStatus(ReorderRequestStatus status);


    //for getting reortder request by store
    @Query("""
SELECT r.store.storeId, COUNT(r)
FROM ReorderRequest r
WHERE r.reorderRequestStatus = :status
GROUP BY r.store.storeId
""")
    List<Object[]> getPendingReordersByStore(ReorderRequestStatus status);

}
