package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.storeentity.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SensorRepository extends JpaRepository<Sensor,Integer> {
}
