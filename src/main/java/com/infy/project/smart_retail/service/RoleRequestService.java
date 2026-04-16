package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.enums.Roles;

import java.util.List;

public interface RoleRequestService {

    Role requestRole(Integer userId, Roles role);

    List<Role> getPendingRequests();

    Role approveRequest(Integer requestId);

    void rejectRequest(Integer requestId);
}