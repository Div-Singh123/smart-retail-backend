package com.infy.project.smart_retail.service;


import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.exception.InventoryException;
import com.infy.project.smart_retail.exception.WareHouseException;

import java.util.List;

public interface WareHouseInventoryService {

    // Check if product is available in warehouse
    Boolean isProductAvailable(Integer productId, Integer wareHouseId)
            throws InventoryException;

    // Get all products available in a warehouse
    List<Product> getAllAvailableProducts(Integer wareHouseId)
            throws WareHouseException, InventoryException;

    // Get all warehouses for a given product
    List<WareHouseDTO> getWareHousesForProduct(Integer productId);

    }
