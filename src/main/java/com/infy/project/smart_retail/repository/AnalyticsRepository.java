package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.analytics.Inventory;
import com.infy.project.smart_retail.entity.storeentity.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AnalyticsRepository extends JpaRepository<Sensor,Integer> {

    //global queries
    //totl stock value
    @Query("SELECT COALESCE(SUM(s.quantity*s.product.price),0) FROM Sensor s")
    Double getTotalStockValue();

    //stockout
    @Query("SELECT COUNT(s) FROM Sensor s WHERE s.quantity=0")
    Long getStockoutCount();

    //expiry alerts
    @Query("SELECT COUNT(s) FROM Sensor s WHERE s.productExpiryDate <= :date")
    Long getExpiryAlertCount(@Param("date")LocalDate date);


    // store-wise analytics
    @Query("""
SELECT sh.store.storeId, sh.store.storeName, sh.store.location,
       COALESCE(SUM(sh.sensor.quantity * sh.sensor.product.price), 0),
       SUM(CASE WHEN sh.sensor.quantity = 0 THEN 1 ELSE 0 END),
       SUM(CASE WHEN sh.sensor.productExpiryDate <= :date THEN 1 ELSE 0 END)
FROM Shelf sh
GROUP BY sh.store.storeId, sh.store.storeName, sh.store.location
""")
    List<Object[]> getStoreWiseAnalytics(@Param("date") LocalDate date);


    //filtered stor wise analytics
    @Query("""
SELECT sh.store.storeId, sh.store.storeName, sh.store.location,
       COALESCE(SUM(sh.sensor.quantity * sh.sensor.product.price), 0),
       SUM(CASE WHEN sh.sensor.quantity = 0 THEN 1 ELSE 0 END),
       SUM(CASE WHEN sh.sensor.productExpiryDate <= :date THEN 1 ELSE 0 END)
FROM Shelf sh
WHERE (:storeId IS NULL OR sh.store.storeId = :storeId)
AND (:location IS NULL OR sh.store.location = :location)
AND (:category IS NULL OR sh.sensor.product.categoryName = :category)
GROUP BY sh.store.storeId, sh.store.storeName, sh.store.location
""")
    List<Object[]> getStoreWiseAnalyticsFiltered(
            @Param("date") LocalDate date,
            @Param("storeId") Integer storeId,
            @Param("location") String location,
            @Param("category") String category
    );



}
