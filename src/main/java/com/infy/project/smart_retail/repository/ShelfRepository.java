package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.storeentity.Shelf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ShelfRepository extends JpaRepository<Shelf,Integer> {
    List<Shelf> findByStore_StoreId(Integer storeId);

    @Modifying
    @Query("DELETE FROM Shelf s WHERE s.store.storeId = :storeId")
    int deleteByStoreId(@Param("storeId") Integer storeId);

    @Query("""
    SELECT COUNT(s)
    FROM Shelf s
    WHERE s.store.storeId = :storeId
    AND s.sensor.productExpiryDate <= :thresholdDate
""")
    Integer getExpiringInventoryCount(
            @Param("storeId") Integer storeId,
            @Param("thresholdDate") LocalDate thresholdDate
    );

    @Query("""
        SELECT s FROM Shelf s WHERE s.store.storeId = :storeId
        AND s.sensor.productExpiryDate <= :thresholdDate
""")
    List<Shelf> getExpiringInventoryList(
            @Param("storeId") Integer storeId,
            @Param("thresholdDate") LocalDate thresholdDate
    );

    @Query("""
    SELECT COUNT(s)
    FROM Shelf s
    WHERE s.store.storeId = :storeId
    AND s.sensor.quantity < :minimumThreshold
""")
    Integer getLowInventoryCount(
            @Param("storeId") Integer storeId,
            @Param("minimumThreshold") Integer minimumThreshold
    );

    @Query("""
    SELECT s
    FROM Shelf s
    WHERE s.store.storeId = :storeId
    AND s.sensor.quantity < :minimumThreshold
""")
    List<Shelf> getLowInventoryList(
            @Param("storeId") Integer storeId,
            @Param("minimumThreshold") Integer minimumThreshold
    );

}
