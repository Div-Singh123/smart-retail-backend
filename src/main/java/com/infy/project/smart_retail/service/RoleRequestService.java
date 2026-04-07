package com.infy.project.smart_retail.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.RoleRequest;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.repository.RoleRequestRepository;
import com.infy.project.smart_retail.repository.UserRepository;

@Service
public class RoleRequestService {

    @Autowired
    private RoleRequestRepository roleRequestRepo;

    @Autowired
    private UserRepository userRepo;

    // create role request
    public RoleRequest requestRole(Integer userId, String role) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // validate role
        try {
            com.smartretail.entity.Role.valueOf(role);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role");
        }

        RoleRequest req = new RoleRequest();
        req.setUser(user);
        req.setRequestedRole(role);
        req.setStatus("PENDING");
        // req.setCreatedAt(LocalDateTime.now());

        return roleRequestRepo.save(req);
    }

    // get all request
    public List<RoleRequest> getAllRequests() {
        return roleRequestRepo.findAll();
    }

    // Approve request
    public RoleRequest approveRequest(Integer requestId) {

        RoleRequest request = roleRequestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus("APPROVED");

        User user = request.getUser();
        user.setRole(Role.valueOf(request.getRequestedRole()));

        userRepo.save(user);
        return roleRequestRepo.save(request);
    }

    // Reject request
    public RoleRequest rejectRequest(Integer requestId) {

        RoleRequest request = roleRequestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus("REJECTED");

        return roleRequestRepo.save(request);
    }

}

