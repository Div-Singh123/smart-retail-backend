package com.infy.project.smart_retail.service;

//import java.util.Optional;

import com.infy.project.smart_retail.dto.LoginDTO;
import com.infy.project.smart_retail.dto.RoleDTO;
import com.infy.project.smart_retail.dto.UserDTO;
import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.repository.RoleRepository;
import com.infy.project.smart_retail.repository.UserRepository;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service

public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepo;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private Extractor extractor;

    // service for registering the user
    public UserDTO register(UserDTO userdto) {
        logger.info("Register User");
        Optional<User> optional = userRepo.findUserByEmail(userdto.getEmail());
        logger.info("checking for duplicate email");
        if(optional.isPresent()){
            throw new UserException("user.alreadyexists", "USER_ALREADY_REGISTERED", HttpStatus.CONFLICT);
        }
        User user = modelMapper.map(userdto, User.class);
        user.setPassword(passwordEncoder.encode(userdto.getPassword()));
        return this.modelMapper.map(userRepo.save(user), UserDTO.class);
    }

    // service for login
    public String login(LoginDTO dto) {

        User user = userRepo.findUserByEmail(dto.getEmail())
                .orElseThrow(() ->new UserException("user.notfound","USER_NOT_FOUND",HttpStatus.NOT_FOUND));
//        **********************************************************************
//        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
//            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
//        }
//        **********************************************************************
        List<Role> authorities = this.roleRepository.findRoleByUser_UserId(user.getUserId());
        List<String> roles = authorities.stream()
                .map(role -> role.getRole().name())
                .toList();
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        claims.put("roles", roles);
        return jwtService.generateToken(claims, user);
    }

    public List<RoleDTO> getRolesByUserId() {
        Integer userId = this.extractor.getUserId();
        List<RoleDTO> roles = new ArrayList<>(roleRepository.findRoleByUser_UserId(userId).stream().map((r) -> modelMapper.map(r, RoleDTO.class)).toList());
        Set<Roles> rolesSet = new HashSet<>();
        rolesSet.add(Roles.STOREMANAGER);
        rolesSet.add(Roles.ADMIN);
        rolesSet.add(Roles.WAREHOUSEOPERATOR);
        for(RoleDTO role : roles){
            rolesSet.remove(role.getRole());
        }
        for(Roles role:rolesSet){
            roles.add(RoleDTO.builder().role(role).status(Statuses.NOT_ASSIGNED).build());
        }
        logger.info(roles.toString());
        return roles;
    }
}
