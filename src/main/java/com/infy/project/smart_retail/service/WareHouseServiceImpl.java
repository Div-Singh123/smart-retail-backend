package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.entity.warehouseentity.WareHouse;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.exception.WareHouseException;
import com.infy.project.smart_retail.repository.*;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class WareHouseServiceImpl implements WareHouseService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final WareHouseRepository wareHouseRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final Extractor extractor;

    public WareHouseServiceImpl(WareHouseRepository wareHouseRepository,
                                RoleRepository roleRepository,
                                UserRepository userRepository,
                                ModelMapper modelMapper,
                                Extractor extractor) {
        this.wareHouseRepository = wareHouseRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.extractor = extractor;
    }

    @Override
    public Boolean registerWareHouse(WareHouseDTO wareHouseDTO) throws UserException {

        Integer userId = extractor.getUserId();

        Optional<User> optionalUser = this.userRepository.findById(userId);
        User user = optionalUser.orElseThrow(
                () -> new UserException("error.user.not_found", "USER_NOT_FOUND", HttpStatus.NOT_FOUND));

        Optional<Role> optional = this.roleRepository
                .findRoleByUser_UserIdAndRole(userId, Roles.STOREMANAGER);

        // Role validation
        if (optional.isPresent()) {
            Role role = optional.get();

            if (role.getStatus().equals(Statuses.PENDING))
                throw new UserException("error.user.role_pending", "USER_ROLE_PENDING", HttpStatus.CONFLICT);

            else if (role.getStatus().equals(Statuses.ACTIVE))
                throw new UserException("error.user.role_active", "USER_ROLE_ACTIVE", HttpStatus.CONFLICT);

            else if (role.getStatus().equals(Statuses.INACTIVE))
                throw new UserException("error.user.role_inactive", "USER_ROLE_INACTIVE", HttpStatus.FORBIDDEN);
        }

        // DTO → Entity (ModelMapper handles warehouseName)
        WareHouse wareHouse = modelMapper.map(wareHouseDTO, WareHouse.class);

        wareHouse.setUserId(userId);

        Role role = Role.builder()
                .role(Roles.WAREHOUSEOPERATOR)
                .user(user)
                .status(Statuses.ACTIVE) // change to PENDING later
                .build();

        wareHouse = this.wareHouseRepository.save(wareHouse);
        logger.info(wareHouse.toString());

        role = this.roleRepository.save(role);

        return role.getRequestId() != null;
    }

    @Override
    public WareHouseDTO getWareHouse(Integer userId)
            throws UserException, WareHouseException {

        Optional<WareHouse> optional =
                this.wareHouseRepository.findWareHouseByUserId(userId);

        WareHouse wareHouse = optional.orElseThrow(
                () -> new WareHouseException("error.warehouse.not_found",
                        "WAREHOUSE_NOT_FOUND", HttpStatus.NOT_FOUND));

        return modelMapper.map(wareHouse, WareHouseDTO.class);
    }

    @Override
    public void deleteWareHouse(Integer wareHouseId)
            throws WareHouseException, UserException {

        Optional<WareHouse> optional =
                this.wareHouseRepository.findById(Long.valueOf(wareHouseId));

        Integer userId = extractor.getUserId();

        WareHouse wareHouse = optional.orElseThrow(
                () -> new WareHouseException("error.warehouse.not_found",
                        "WAREHOUSE_NOT_FOUND", HttpStatus.NOT_FOUND));

        if (!Objects.equals(userId, wareHouse.getUserId()))
            throw new UserException("error.user.unauthorised",
                    "USER_UNAUTHORIZED", HttpStatus.FORBIDDEN);

        this.wareHouseRepository.delete(wareHouse);
    }

    @Override
    public void updateWareHouse(WareHouseDTO wareHouseDTO)
            throws WareHouseException, UserException {

        Integer userId = extractor.getUserId();

        Optional<WareHouse> optional =
                this.wareHouseRepository.findById(Long.valueOf(wareHouseDTO.getWareHouseId()));

        WareHouse wareHouse = optional.orElseThrow(
                () -> new WareHouseException("error.warehouse.not_found",
                        "WAREHOUSE_NOT_FOUND", HttpStatus.NOT_FOUND));

        if (!Objects.equals(userId, wareHouse.getUserId()))
            throw new UserException("error.user.unauthorised",
                    "USER_UNAUTHORIZED", HttpStatus.FORBIDDEN);

        // ✅ FIXED: Safe update (no ModelMapper overwrite)
        wareHouse.setWarehouseName(wareHouseDTO.getWarehouseName());
        wareHouse.setLocation(wareHouseDTO.getLocation());
        wareHouse.setStorageCapacity(wareHouseDTO.getStorageCapacity());

        this.wareHouseRepository.save(wareHouse);
    }
}