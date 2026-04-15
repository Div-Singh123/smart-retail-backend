package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.storeentity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store,Long> {
    Optional<Store> findStoreByUserId(Integer userId);

}
