package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.entity.warehouseentity.WareHouseInventory;
import com.infy.project.smart_retail.exception.InventoryException;
import com.infy.project.smart_retail.exception.WareHouseException;
import com.infy.project.smart_retail.repository.WareHouseInventoryRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class WareHouseInventoryServiceImpl implements WareHouseInventoryService {

    private static final Logger logger = LoggerFactory.getLogger(WareHouseInventoryServiceImpl.class);

    private final WareHouseInventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;

    public WareHouseInventoryServiceImpl(WareHouseInventoryRepository inventoryRepository, ModelMapper modelMapper) {
        this.inventoryRepository = inventoryRepository;
        this.modelMapper = modelMapper;
    }

    //Check product availability (same exception style as StoreService)
    @Override
    public Boolean isProductAvailable(Integer productId, Integer wareHouseId)
            throws InventoryException {

        boolean exists = this.inventoryRepository
                .existsByProduct_ProductIdAndWareHouse_WareHouseId(productId, wareHouseId);

        if (!exists) {
            throw new InventoryException(
                    "error.inventory.product.not_found",
                    "INV_001",
                    HttpStatus.NOT_FOUND
            );
        }

        return true;
    }

    // Get all products (same looping + mapping style as StoreService)
    @Override
    public List<Product> getAllAvailableProducts(Integer wareHouseId)
            throws WareHouseException, InventoryException {

        List<WareHouseInventory> inventoryList =
                this.inventoryRepository.findByWareHouse_WareHouseId(wareHouseId);

        if (inventoryList.isEmpty()) {
            throw new InventoryException(
                    "error.inventory.empty",
                    "INV_002",
                    HttpStatus.NOT_FOUND
            );
        }

        List<Product> productList = new ArrayList<>();

        //  SAME pattern as StoreService (manual loop mapping)
        for (WareHouseInventory inventory : inventoryList) {
            productList.add(inventory.getProduct());
        }

        logger.info("Fetched {} products for warehouse {}", productList.size(), wareHouseId);

        return productList;
    }

    public List<WareHouseDTO> getWareHousesForProduct(Product product){
        List<WareHouseInventory> wareHouseInventoriesList = this.inventoryRepository.findByProduct_ProductId(product.getProductId());
        return wareHouseInventoriesList.stream().map(w -> this.modelMapper.map(w.getWareHouse(), WareHouseDTO.class)).toList();
    }
}