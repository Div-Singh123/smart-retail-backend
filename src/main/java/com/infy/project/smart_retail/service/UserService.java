package com.infy.project.smart_retail.service;

import java.time.LocalDateTime;
//import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.infy.project.smart_retail.config.JwtUtil;
import com.infy.project.smart_retail.dto.LoginDTO;
import com.infy.project.smart_retail.dto.UserDTO;
//import com.smartretail.entity.RoleRequest;
//import com.smartretail.entity.Role;
import com.infy.project.smart_retail.entity.User;
//import com.smartretail.repository.RoleRequestRepository;
import com.infy.project.smart_retail.repository.UserRepository;

@Service

public class UserService {
  @Autowired
  private UserRepository userRepo;

  @Autowired
  ModelMapper modelMapper;

  @Autowired
  private BCryptPasswordEncoder passwordEncoder;

  @Autowired
  private JwtUtil jwtUtil;

  // service for registering the user
  public User register(UserDTO userdto) {
      if (userRepo.findByEmail(userdto.getEmail()).isPresent()) {
          throw new RuntimeException("user already exists");

      }

      User user = modelMapper.map(userdto, User.class);

      user.setRole(null);

      user.setPassword(passwordEncoder.encode(userdto.getPassword()));
      user.setCreatedAt(LocalDateTime.now());

      // create new user

      // add and return the added new user
      return userRepo.save(user);
  }

  // service for login
  public String login(LoginDTO dto) {

      User user = userRepo.findByEmail(dto.getEmail())
              .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

      if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
          throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
      }
      // password matching debug
      // System.out.println("MATCH: " + passwordEncoder.matches(dto.getPassword(),
      // user.getPassword()));

      

      return jwtUtil.generateToken(user.getEmail());
  }

  // servicxe for requesting and storing the request in repo

}

