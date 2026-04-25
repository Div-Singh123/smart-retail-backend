package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.ProductDTO;
import com.infy.project.smart_retail.dto.storedto.*;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.entity.User;
import com.infy.project.smart_retail.entity.storeentity.Sensor;
import com.infy.project.smart_retail.entity.storeentity.Shelf;
import com.infy.project.smart_retail.entity.storeentity.Store;
import com.infy.project.smart_retail.entity.storeentity.StoreLog;
import com.infy.project.smart_retail.enums.LogTypes;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.enums.Statuses;
import com.infy.project.smart_retail.exception.SensorException;
import com.infy.project.smart_retail.exception.StoreException;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.repository.*;
import com.infy.project.smart_retail.utility.Extractor;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class StoreServiceImpl implements StoreService {
    private static final Logger logger = LoggerFactory.getLogger(StoreServiceImpl.class);

    private final StoreRepository storeRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final ShelfRepository shelfRepository;
    private final SensorRepository sensorRepository;
    private final Extractor extractor;
    private final StoreLogRepository storeLogRepository;

    public StoreServiceImpl(StoreRepository storeRepository, RoleRepository roleRepository, UserRepository userRepository, ModelMapper modelMapper, ShelfRepository shelfRepository, SensorRepository sensorRepository, Extractor extractor, StoreLogRepository storeLogRepository) {
        this.storeRepository = storeRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.shelfRepository = shelfRepository;
        this.sensorRepository = sensorRepository;
        this.extractor = extractor;
        this.storeLogRepository = storeLogRepository;
    }

    @Transactional
    @Override
    public Boolean registerStore(StoreDTO storeDTO) throws UserException {
        logger.info("Store Registration Started");
        Integer userId = extractor.getUserId();
        Optional<User> optionalUser = this.userRepository.findById(userId);
        User user = optionalUser.orElseThrow(
                () -> new UserException("error.user.not_found", "USER_NOT_FOUND", HttpStatus.NOT_FOUND));
        Optional<Role> optional = this.roleRepository.findRoleByUser_UserIdAndRole(userId, Roles.STOREMANAGER);

        //if present respond based on status
        if(optional.isPresent()){
            Role role = optional.get();
            if(role.getStatus().equals(Statuses.PENDING))
                throw new UserException(
                    "error.user.role_pending",
                    "USER_ROLE_PENDING",
                    HttpStatus.CONFLICT
            );
            else if(role.getStatus().equals(Statuses.ACTIVE))
               throw new UserException(
                        "error.user.role_active",
                        "USER_ROLE_ACTIVE",
                        HttpStatus.CONFLICT
                );
            else if(role.getStatus().equals(Statuses.INACTIVE))
                throw new UserException(
                        "error.user.role_inactive",
                        "USER_ROLE_INACTIVE",
                        HttpStatus.FORBIDDEN
                );
        }
        Role role = Role.builder()
                        .role(Roles.STOREMANAGER)
                        .user(user)
                        .status(Statuses.ACTIVE) // ***************************change to pending after testing
                        .build();
        role = this.roleRepository.save(role);
        logger.info("registerStore");
        //put in store, shelf, sensor
        Store store = modelMapper.map(storeDTO, Store.class);
        store.setUserId(userId);
        //store information in store table
        store = this.storeRepository.save(store);
        logger.info(store.toString());
        for(ShelfDTO shelfDTO : storeDTO.getShelves()){
            Sensor sensor = modelMapper.map(shelfDTO.getSensorDTO(), Sensor.class);
            Shelf shelf = modelMapper.map(shelfDTO, Shelf.class);
            sensor = this.sensorRepository.save(sensor);
            shelf.setStore(store);
            shelf.setSensor(sensor);
            this.shelfRepository.save(shelf);
        }
        //store information in role table

        logger.info("registerStore");
        return role.getRequestId() != null;
    }

    @Override
    public StoreDTO getStore(Integer userId) throws UserException, StoreException {
        Optional<Store> optional = this.storeRepository.findStoreByUserId(userId);
        Store store = optional.orElseThrow(
                () -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));
        StoreDTO storeDTO = modelMapper.map(store, StoreDTO.class);
        List<Shelf> shelves = this.shelfRepository.findByStore_StoreId(store.getStoreId());
        List<ShelfDTO> shelfDTOList = new ArrayList<>();
        for(Shelf shelf : shelves){
            ShelfDTO shelfDTO = modelMapper.map(shelf, ShelfDTO.class);
            SensorDTO sensorDTO = modelMapper.map(shelf.getSensor(), SensorDTO.class);
            sensorDTO.setProductDTO(modelMapper.map(shelf.getSensor().getProduct(), ProductDTO.class));
            shelfDTO.setSensorDTO(sensorDTO);
            shelfDTOList.add(shelfDTO);
        }
        storeDTO.setShelves(shelfDTOList);
        return storeDTO;
    }

    @Override
    public List<ShelfDTO> getShelves(Integer storeId) throws StoreException {
        List<Shelf> shelves = this.shelfRepository.findByStore_StoreId(storeId);
        List<ShelfDTO> shelfDTOList= new ArrayList<>();
        for(Shelf shelf : shelves){
            ShelfDTO shelfDTO = modelMapper.map(shelf, ShelfDTO.class);
            SensorDTO sensorDTO = modelMapper.map(shelf.getSensor(), SensorDTO.class);
            sensorDTO.setProductDTO(modelMapper.map(shelf.getSensor().getProduct(), ProductDTO.class));
            shelfDTO.setSensorDTO(sensorDTO);
            shelfDTOList.add(shelfDTO);
        }
        return shelfDTOList;
    }

    @Transactional
    @Override
    public void deleteStore(Integer storeId) throws StoreException, UserException {
        // I want to delete store, shelves and sensor for this store
        // first sensors, then shelves, then store
        Optional<Store> optional = this.storeRepository.findById(Long.valueOf(storeId));
        Store store = optional.orElseThrow(
                () -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));
        Integer deletedShelvesCount = this.deleteShelvesByStoreId(store.getStoreId());
        this.storeRepository.delete(store);
    }

    @Override
    public void deleteShelf(Integer shelfId) throws StoreException {
        this.shelfRepository.deleteById(shelfId);
    }

    @Override
    public Integer deleteShelvesByStoreId(Integer storeId) throws StoreException {
        return this.shelfRepository.deleteByStoreId(storeId);
    }

    @Override
    public void updateStore(StoreDTO storeDTO) throws StoreException, UserException {
        Integer userId = extractor.getUserId();
        Optional<Store> optional = this.storeRepository.findById(Long.valueOf(storeDTO.getStoreId()));
        Store store = optional.orElseThrow(
                () -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));
        if(!Objects.equals(userId, store.getUserId()))
            throw new UserException("error.user.unauthorised", "USER_UNAUTHORIZED", HttpStatus.FORBIDDEN);
        store = this.modelMapper.map(storeDTO, Store.class);
        this.storeRepository.save(store); // updated
    }

    @Override
    public void updateShelf(ShelfDTO shelfDTO) throws StoreException{
        Optional<Shelf> optional = this.shelfRepository.findById(shelfDTO.getShelfId());
        if(optional.isEmpty()){
            throw new StoreException("error.store.shelf.not_found", "SHELF_NOT_FOUND", HttpStatus.NOT_FOUND);
        }
        Shelf shelf = this.modelMapper.map(shelfDTO, Shelf.class); // convert shelfDTO to shelf
        Sensor sensor =  modelMapper.map(shelfDTO.getSensorDTO(), Sensor.class); //get the sensor
        Product product =  modelMapper.map(shelfDTO.getSensorDTO().getProductDTO(), Product.class); //get the product
        sensor.setProduct(product); //set product in sensor
        shelf.setSensor(sensor); //set sensor in shelf
        this.shelfRepository.save(shelf);
    }

    @Override
    public Integer getExpiringInventoryCount(Integer storeId, Integer expiryWithinDays) {
        LocalDate thresholdDate = LocalDate.now().plusDays(expiryWithinDays);
        logger.info("get expiring inventory count " + thresholdDate);
        return this.shelfRepository.getExpiringInventoryCount(storeId, thresholdDate);
    }

    @Override
    public List<ShelfDTO> getExpiringInventoryList(Integer storeId, Integer expiryWithinDays) {
        LocalDate thresholdDate = LocalDate.now().plusDays(expiryWithinDays);
        List<Shelf> shelfList = this.shelfRepository.getExpiringInventoryList(storeId, thresholdDate);
        List<ShelfDTO> shelfDTOList = new ArrayList<>();
        for(Shelf shelf : shelfList){
            ShelfDTO shelfDTO = modelMapper.map(shelf, ShelfDTO.class);
            SensorDTO sensorDTO = modelMapper.map(shelf.getSensor(), SensorDTO.class);
            sensorDTO.setProductDTO(modelMapper.map(shelf.getSensor().getProduct(), ProductDTO.class));
            shelfDTO.setSensorDTO(sensorDTO);
            shelfDTOList.add(shelfDTO);
        }
        return shelfDTOList;
    }

    @Override
    public Integer getLowInventoryCount(Integer storeId, Integer minimumThreshold) {
        return this.shelfRepository.getLowInventoryCount(storeId, minimumThreshold);
    }

    @Override
    public List<ShelfDTO> getLowInventoryList(Integer storeId, Integer minimumThreshold) {
        List<Shelf> shelfList = this.shelfRepository.getLowInventoryList(storeId, minimumThreshold);
        List<ShelfDTO> shelfDTOList = new ArrayList<>();
        for(Shelf shelf : shelfList){
            ShelfDTO shelfDTO = modelMapper.map(shelf, ShelfDTO.class);
            SensorDTO sensorDTO = modelMapper.map(shelf.getSensor(), SensorDTO.class);
            sensorDTO.setProductDTO(modelMapper.map(shelf.getSensor().getProduct(), ProductDTO.class));
            shelfDTO.setSensorDTO(sensorDTO);
            shelfDTOList.add(shelfDTO);
        }
        return shelfDTOList;
    }

    //return the list of shelves along with when they gonna expire
    // return expired, in next 7 days, in next 14 days, estimated waste value
    @Override
    public StoreExpiryTrackerViewDTO getShelvesInfo(Integer storeId) {
        // get the list of shelves
        List<Shelf> allShelvesInStore = this.shelfRepository.findByStore_StoreId(storeId);
        List<ShelfViewDTO> shelfViewDTOList = new ArrayList<>();
        // create shelfViewDTO
        Integer expiredIn7Days = 0;
        Integer expiredIn14Days = 0;
        Integer expired = 0;
        Integer expiredValue = 0;
        Integer expiredIn7DaysValue = 0;
        Integer expiredIn14DaysValue = 0;
        for(Shelf shelf : allShelvesInStore){
            //expired
            Long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), shelf.getSensor().getProductExpiryDate());
            if(shelf.getSensor().getProductExpiryDate().isBefore(LocalDate.now()))
            {
                expired++;
                expiredValue += shelf.getSensor().getProduct().getPrice();
                daysLeft = 0L;
            }
            else if(shelf.getSensor().getProductExpiryDate().isBefore(LocalDate.now().plusDays(7))){
                expiredIn7Days++;
                expiredIn7DaysValue += shelf.getSensor().getProduct().getPrice();
            }
            else if(shelf.getSensor().getProductExpiryDate().isBefore(LocalDate.now().plusDays(14))){
                expiredIn14Days++;
                expiredIn14DaysValue += shelf.getSensor().getProduct().getPrice();
            }
            shelfViewDTOList.add(ShelfViewDTO
                            .builder()
                            .productName(shelf.getSensor().getProduct().getProductName())
                            .categoryName(shelf.getSensor().getProduct().getCategoryName())
                            .aisleNumber(shelf.getAisleNumber())
                            .shelfSection(shelf.getShelfSection())
                            .quantity(shelf.getSensor().getQuantity())
                            .productExpiryDate(shelf.getSensor().getProductExpiryDate())
                            .daysLeft(daysLeft.intValue())
                            .build());

        }
        return StoreExpiryTrackerViewDTO
                .builder()
                .shelfViewDTOList(shelfViewDTOList)
                .expired(expired)
                .expiredValue(expiredValue)
                .expiredIn7Days(expiredIn7Days)
                .expiredIn7DaysValue(expiredIn7DaysValue)
                .expiredIn14Days(expiredIn14Days)
                .expiredIn14DaysValue(expiredIn14DaysValue)
                .build();
    }

    @Transactional
    @Override
    public void logStoreSale(SaleRequestDTO saleRequestDTO, Integer sensorId) throws SensorException {
        // reduce the amount in sensor by quantity and save
        // create a storelog
        Optional<Sensor>  optional = this.sensorRepository.findById(sensorId);
        Sensor sensor = optional.orElseThrow(() -> new SensorException("error.sensor.not_found", "SENSOR_NOT_FOUND", HttpStatus.NOT_FOUND));
        if(saleRequestDTO.getQuantity() > sensor.getQuantity())
            throw  new SensorException("error.sensor.invalid_sale", "SALE_QUANTITY_INVALID", HttpStatus.BAD_REQUEST);
        sensor.setQuantity(sensor.getQuantity() - saleRequestDTO.getQuantity());
        StoreLog storeLog = StoreLog.builder()
                        .quantity(saleRequestDTO
                        .getQuantity())
                        .logType(LogTypes.SALES)
                        .sensor(sensor)
                        .product(sensor.getProduct())
                        .entryDate(LocalDate.now())
                        .build();
        this.storeLogRepository.save(storeLog);
    }
    @Transactional
    @Override
    public Integer logStoreClearExpired(Integer storeId) {
        // chekc if store exists or not first
        // then get the list of shelves
        // go through each shelf check if expired or not
        // if expired then set quantity to 0
        // create a new entry in storeLog
        List<Shelf> shelves = this.shelfRepository.findByStore_StoreId(storeId);
        List<StoreLog> storeLogs = new ArrayList<>();
        Integer count = 0;
        if(shelves.isEmpty())
            throw new StoreException("error.store.no_shelves", "STORE_GOT_NO_SHELVES", HttpStatus.NOT_FOUND);
        for(Shelf shelf : shelves){
            if(shelf.getSensor().getProductExpiryDate().isBefore(LocalDate.now())){
                Sensor sensor = shelf.getSensor();
                storeLogs.add(
                        StoreLog.builder()
                                .sensor(sensor)
                                .logType(LogTypes.EXPIRED)
                                .product(sensor.getProduct())
                                .entryDate(LocalDate.now())
                                .quantity(sensor.getQuantity())
                                .build()
                );
                sensor.setQuantity(0);
                sensor.setProductExpiryDate(null);
                this.sensorRepository.save(sensor);
                count++;
            }
        }
        this.storeLogRepository.saveAll(storeLogs);
        return count;
    }
}
