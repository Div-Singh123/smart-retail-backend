package com.infy.project.smart_retail.controller;



import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.exception.InventoryException;
import com.infy.project.smart_retail.exception.WareHouseException;
import com.infy.project.smart_retail.service.WareHouseInventoryService;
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
@RequestMapping("/warehouse")
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class    WareHouseInventoryController {

    private static final Logger logger = LoggerFactory.getLogger(WareHouseInventoryController.class);

    private final WareHouseInventoryService inventoryService;

    public WareHouseInventoryController(WareHouseInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    //  Security check (same as store controller)
    @GetMapping("/secure")
    public ResponseEntity<APIResponse> secure(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new ResponseEntity<>(
                APIResponse.success("SECURE_CHECK", "UserId: " + userId + " Roles: " + roles),
                HttpStatus.OK
        );
    }

    //  Get all products in a warehouse
    @GetMapping("/inventory/{warehouseId}")
    public ResponseEntity<APIResponse> getAllProducts(@PathVariable("warehouseId") Integer warehouseId)
            throws WareHouseException, InventoryException {

        logger.info("get all products in warehouse");

        List<Product> products = this.inventoryService.getAllAvailableProducts(warehouseId);

        return new ResponseEntity<>(
                APIResponse.success("WAREHOUSE_INVENTORY_FETCH_SUCCESS", products),
                HttpStatus.OK
        );
    }

    //  Check if product is available
    @GetMapping("/inventory/check")
    public ResponseEntity<APIResponse> checkProductAvailability(
            @RequestParam Integer productId,
            @RequestParam Integer warehouseId)
            throws InventoryException {

        logger.info("check product availability");

        Boolean available = this.inventoryService.isProductAvailable(productId, warehouseId);

        return new ResponseEntity<>(
                APIResponse.success("PRODUCT_AVAILABILITY_CHECK_SUCCESS", available),
                HttpStatus.OK
        );
    }
}
