package com.infy.project.smart_retail.controller;

import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.dto.LoginDTO;
import com.infy.project.smart_retail.dto.RoleDTO;
import com.infy.project.smart_retail.dto.UserDTO;
import com.infy.project.smart_retail.dto.storedto.StoreDTO;
import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.service.StoreService;
import com.infy.project.smart_retail.service.UserService;
import com.infy.project.smart_retail.service.WareHouseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final StoreService storeService;
    private final WareHouseService wareHouseService;

    public UserController(UserService userService, StoreService storeService, WareHouseService wareHouseService) {
        this.userService = userService;
        this.storeService = storeService;
        this.wareHouseService = wareHouseService;
    }

    @PostMapping("/register") // signup a user
    public ResponseEntity<APIResponse<UserDTO>> register(@Valid @RequestBody UserDTO userDTO) {
        logger.info("Register User");
        userDTO = userService.register(userDTO);
        return new ResponseEntity<>(APIResponse.success("USER_REGISTER_SUCCESS", userDTO, "Successfully registered"), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    @GetMapping("/secure")
    public String secure(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return "UserId: " + userId + " Roles: " + roles;
    }

    @PostMapping("/registerstore")
    public ResponseEntity<APIResponse<String>> registerStore(@Validated @RequestBody StoreDTO storeDTO) throws UserException {
        logger.info("register store");
        if(this.storeService.registerStore(storeDTO))
            return new ResponseEntity<>(APIResponse.successMessage("STOREMANAGER_ROLE_REGISTER_SUCCESS","Request submitted"), HttpStatus.CREATED);
        else
            throw new UserException("error.user.role_register_fail", "STOREMANAGER_ROLE_REGISTER_FAIL", HttpStatus.BAD_REQUEST);
    }

    @GetMapping("/roles")
    public ResponseEntity<APIResponse<List<RoleDTO>>> getRoles() {
        logger.info("getRoles");
        return new ResponseEntity<>(APIResponse.success("ROLE_LIST_RETRIEVAL_SUCCESS", this.userService.getRolesByUserId(), "Roles retrieved"), HttpStatus.OK);
    }

    @PostMapping("/warehouseregister")
    public ResponseEntity<APIResponse<String>> registerWareHouse(
            @Validated @RequestBody WareHouseDTO wareHouseDTO) throws UserException {

        logger.info("register WareHouse");

        if(this.wareHouseService.registerWareHouse(wareHouseDTO))
            return new ResponseEntity<>(APIResponse.successMessage("WAREHOUSEOPERATOR_ROLE_REGISTER_SUCCESS","Request submitted"), HttpStatus.CREATED);
        else
            throw new UserException("error.user.role_register_fail", "WAREHOUSEOPERATOR_ROLE_REGISTER_FAIL", HttpStatus.BAD_REQUEST);
    }

}