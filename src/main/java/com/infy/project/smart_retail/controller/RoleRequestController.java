package com.infy.project.smart_retail.controller;

import com.infy.project.smart_retail.entity.RoleRequest;
import com.infy.project.smart_retail.service.RoleRequestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
@CrossOrigin(origins = "http://localhost:4200")
public class RoleRequestController {

    @Autowired
    private RoleRequestService roleRequestService;

    @PostMapping("/request/{userId}")
    public RoleRequest requestRole(@PathVariable Integer userId,
                                   @Valid String role) {
        return roleRequestService.requestRole(userId, role);
    }

    
    @GetMapping("/all")
    public List<RoleRequest> getAllRequests() {
        return roleRequestService.getAllRequests();
    }

   
    @PostMapping("/approve/{id}")
    public RoleRequest approve(@PathVariable Integer id) {
        return roleRequestService.approveRequest(id);
    }


    @PostMapping("/reject/{id}")
    public RoleRequest reject(@PathVariable Integer id) {
        return roleRequestService.rejectRequest(id);
    }
}
