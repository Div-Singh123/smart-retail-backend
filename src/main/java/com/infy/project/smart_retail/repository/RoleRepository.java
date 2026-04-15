package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    List<Role> findByStatus(Statuses status);

    //searches for role.user.userId
    List<Role> findRoleByUser_UserId(Integer userId);

    Optional<Role> findRoleByUser_UserIdAndRole(Integer userId, Roles role);
}