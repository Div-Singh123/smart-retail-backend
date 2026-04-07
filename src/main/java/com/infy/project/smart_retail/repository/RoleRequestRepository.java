package com.infy.project.smart_retail.repository;


import com.infy.project.smart_retail.entity.RoleRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleRequestRepository extends JpaRepository<RoleRequest, Integer> {

    List<RoleRequest> findByStatus(String status);

    List<RoleRequest> findByUserId(Integer userId);
}