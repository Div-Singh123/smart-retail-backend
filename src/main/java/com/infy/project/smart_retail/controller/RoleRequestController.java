package com.infy.project.smart_retail.controller;



import com.infy.project.smart_retail.dto.RoleDTO;
import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.service.AdminServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/roles")
@CrossOrigin(origins = "http://localhost:4200")
public class RoleRequestController {

    @Autowired
    private AdminServiceImpl roleRequestServiceImpl;

    //User requests a role                       WORKING
    @PostMapping("/request")
    public Role requestRole(@RequestBody @Valid RoleDTO dto) {
        return roleRequestServiceImpl.requestRole(dto.getUserId(), dto.getRole());
    }
}