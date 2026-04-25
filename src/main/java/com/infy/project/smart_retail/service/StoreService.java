package com.infy.project.smart_retail.service;



import com.infy.project.smart_retail.dto.storedto.SaleRequestDTO;
import com.infy.project.smart_retail.dto.storedto.ShelfDTO;
import com.infy.project.smart_retail.dto.storedto.StoreDTO;
import com.infy.project.smart_retail.dto.storedto.StoreExpiryTrackerViewDTO;
import com.infy.project.smart_retail.exception.SensorException;
import com.infy.project.smart_retail.exception.StoreException;
import com.infy.project.smart_retail.exception.UserException;

import java.util.List;

public interface    StoreService {
    Boolean registerStore(StoreDTO storeDTO) throws UserException;
    StoreDTO getStore(Integer userId) throws UserException, StoreException;
    List<ShelfDTO> getShelves(Integer storeId) throws StoreException;
    void deleteStore(Integer storeId) throws StoreException, UserException;
    void deleteShelf(Integer shelfId) throws StoreException;
    Integer deleteShelvesByStoreId(Integer storeId) throws StoreException;
    void updateStore(StoreDTO storeDTO) throws StoreException, UserException;
    void updateShelf(ShelfDTO shelfDTO) throws StoreException;
    Integer getExpiringInventoryCount(Integer storeId, Integer expiryWithinDays);
    List<ShelfDTO> getExpiringInventoryList(Integer storeId, Integer expiryWithinDays);
    Integer getLowInventoryCount(Integer storeId, Integer minimumThreshold);
    List<ShelfDTO> getLowInventoryList(Integer storeId, Integer minimumThreshold);
    StoreExpiryTrackerViewDTO getShelvesInfo(Integer storeId);
    void logStoreSale(SaleRequestDTO saleRequestDTO, Integer sensorId) throws SensorException;
    Integer logStoreClearExpired(Integer storeId);
}
