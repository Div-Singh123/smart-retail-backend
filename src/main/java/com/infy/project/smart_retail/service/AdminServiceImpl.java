package com.infy.project.smart_retail.service;



import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.exception.AdminException;
import com.infy.project.smart_retail.repository.RoleRepository;
import com.infy.project.smart_retail.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private RoleRepository roleRequestRepo;


//    @Autowired
//    p

    @Autowired
    private UserRepository userRepo;


    @Override
    public Role requestRole(Integer userId, Roles role) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new AdminException("user.not_found","USER_NOT_FOUND", HttpStatus.NOT_FOUND));

        roleRequestRepo.findRoleByUser_UserIdAndRole(userId, role)
                .ifPresent(existing -> {
                    if (existing.getStatus() == Statuses.PENDING) {
                        throw new AdminException("error.user.role_pending",
                                "USER_ROLE_PENDING",
                                HttpStatus.CONFLICT);
                    }
                    if (existing.getStatus() == Statuses.ACTIVE) {
                        throw new AdminException( "error.user.role_active",
                                "USER_ROLE_ACTIVE",
                                HttpStatus.CONFLICT);
                    }
                });

        Role req = new Role();
        req.setUser(user);
        req.setRole(role);
        req.setStatus(Statuses.PENDING);

        return roleRequestRepo.save(req);
    }



    @Override
    public List<Role> getPendingRequests() {

        return roleRequestRepo.findByStatus(Statuses.PENDING);
    }




    @Override
    public Role approveRequest(Integer requestId) {

        Role request = roleRequestRepo.findById(requestId)
                .orElseThrow(() -> new AdminException("error.role.not_found","Request not found",HttpStatus.NOT_FOUND));


        if (request.getStatus() != Statuses.PENDING) {
            throw new AdminException( "error.user.role_active",
                    "USER_ROLE_ACTIVE",
                    HttpStatus.CONFLICT);
        }

        request.setStatus(Statuses.ACTIVE);

        User user = request.getUser();

        userRepo.save(user);

        return roleRequestRepo.save(request);
    }


    @Override
    public void rejectRequest(Integer requestId) {

        Role request = roleRequestRepo.findById(requestId)
                .orElseThrow(() -> new AdminException("error.role.not_found","Request not found",HttpStatus.NOT_FOUND));


        if (request.getStatus() != Statuses.PENDING) {
            throw new AdminException( "error.user.role_active",
                    "USER_ROLE_ACTIVE",
                    HttpStatus.CONFLICT);
        }

        roleRequestRepo.delete(request);
    }

}