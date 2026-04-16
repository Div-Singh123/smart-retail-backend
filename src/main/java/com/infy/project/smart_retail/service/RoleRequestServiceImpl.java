package com.infy.project.smart_retail.service;



import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.repository.RoleRepository;
import com.infy.project.smart_retail.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleRequestServiceImpl implements RoleRequestService {

    @Autowired
    private RoleRepository roleRequestRepo;

    @Autowired
    private UserRepository userRepo;


    public Role requestRole(Integer userId, Roles role) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        roleRequestRepo.findRoleByUser_UserIdAndRole(userId, role)
                .ifPresent(existing -> {
                    if (existing.getStatus() == Statuses.PENDING) {
                        throw new RuntimeException("Request already pending");
                    }
                    if (existing.getStatus() == Statuses.ACTIVE) {
                        throw new RuntimeException("Role already assigned");
                    }
                });

        Role req = new Role();
        req.setUser(user);
        req.setRole(role);
        req.setStatus(Statuses.PENDING);

        return roleRequestRepo.save(req);
    }



    public List<Role> getPendingRequests() {

        return roleRequestRepo.findByStatus(Statuses.PENDING);
    }




    public Role approveRequest(Integer requestId) {

        Role request = roleRequestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));


        if (request.getStatus() != Statuses.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        request.setStatus(Statuses.ACTIVE);

        User user = request.getUser();

        userRepo.save(user);

        return roleRequestRepo.save(request);
    }


    public void rejectRequest(Integer requestId) {

        Role request = roleRequestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));


        if (request.getStatus() != Statuses.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        roleRequestRepo.delete(request);
    }

}