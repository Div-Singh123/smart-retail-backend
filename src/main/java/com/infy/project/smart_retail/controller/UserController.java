package com.infy.project.smart_retail.controller;


import com.infy.project.smart_retail.dto.LoginDTO;
import com.infy.project.smart_retail.dto.UserDTO;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.service.UserService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register") // signup a user
    public User register(@Valid @RequestBody UserDTO userDTO) {
        return userService.register(userDTO);
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    @GetMapping("/secure")
    public String secure() {
        return "You are authenticated!";
    }

  


}