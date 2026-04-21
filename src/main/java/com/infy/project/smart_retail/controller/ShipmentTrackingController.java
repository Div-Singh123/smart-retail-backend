package com.infy.project.smart_retail.controller;


import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.dto.warehousedto.ShipmentTrackingDTO;
import com.infy.project.smart_retail.enums.ShipmentStatus;
import com.infy.project.smart_retail.exception.ShipmentTrackingException;
import com.infy.project.smart_retail.service.ShipmentTrackingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shipment")
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class ShipmentTrackingController {

    private static final Logger logger = LoggerFactory.getLogger(ShipmentTrackingController.class);

    private final ShipmentTrackingService shipmentService;

    public ShipmentTrackingController(ShipmentTrackingService shipmentService) {
        this.shipmentService = shipmentService;
    }

    //Create Shipment

    @PostMapping
    @PreAuthorize("hasRole('WAREHOUSEOPERATOR')")
    public ResponseEntity<APIResponse> createShipment(
            @Validated @RequestBody ShipmentTrackingDTO dto)
            throws ShipmentTrackingException {

        logger.info("create shipment");

        ShipmentTrackingDTO response = this.shipmentService.createShipment(dto);

        return new ResponseEntity<>(
                APIResponse.success("SHIPMENT_CREATE_SUCCESS", response),
                HttpStatus.CREATED
        );
    }

    // Update Shipment
    @PutMapping("/{shipmentId}")
    @PreAuthorize("hasRole('WAREHOUSEOPERATOR')")
    public ResponseEntity<APIResponse> updateShipment(
            @PathVariable Integer shipmentId,
            @Validated @RequestBody ShipmentTrackingDTO dto)
            throws ShipmentTrackingException {

        logger.info("update shipment");

        ShipmentTrackingDTO response =
                this.shipmentService.updateShipment(shipmentId, dto);

        return new ResponseEntity<>(
                APIResponse.success("SHIPMENT_UPDATE_SUCCESS", response),
                HttpStatus.OK
        );
    }

    // Get Shipment by ID
    @GetMapping("/{shipmentId}")
    public ResponseEntity<APIResponse> getShipmentById(
            @PathVariable Integer shipmentId)
            throws ShipmentTrackingException {

        logger.info("get shipment by id");

        ShipmentTrackingDTO response =
                this.shipmentService.getShipmentById(shipmentId);

        return new ResponseEntity<>(
                APIResponse.success("SHIPMENT_FETCH_SUCCESS", response),
                HttpStatus.OK
        );
    }

    //Get Shipment by Request ID
    @GetMapping("/request/{requestId}")
    public ResponseEntity<APIResponse> getShipmentByRequestId(
            @PathVariable Integer requestId)
            throws ShipmentTrackingException {

        logger.info("get shipment by request id");

        ShipmentTrackingDTO response =
                this.shipmentService.getShipmentByRequestId(requestId);

        return new ResponseEntity<>(
                APIResponse.success("SHIPMENT_FETCH_SUCCESS", response),
                HttpStatus.OK
        );
    }

    // Get All Shipments
    @GetMapping
    public ResponseEntity<APIResponse> getAllShipments() {

        logger.info("get all shipments");

        List<ShipmentTrackingDTO> response =
                this.shipmentService.getAllShipments();

        return new ResponseEntity<>(
                APIResponse.success("SHIPMENT_LIST_FETCH_SUCCESS", response),
                HttpStatus.OK
        );
    }

    // Get Shipments by Status
    @GetMapping("/status")
    public ResponseEntity<APIResponse> getShipmentsByStatus(
            @RequestParam ShipmentStatus status) {

        logger.info("get shipments by status");

        List<ShipmentTrackingDTO> response =
                this.shipmentService.getShipmentsByStatus(status);

        return new ResponseEntity<>(
                APIResponse.success("SHIPMENT_STATUS_FETCH_SUCCESS", response),
                HttpStatus.OK
        );
    }

    // Delete Shipment
    @DeleteMapping("/{shipmentId}")
    public ResponseEntity<APIResponse> deleteShipment(
            @PathVariable Integer shipmentId)
            throws ShipmentTrackingException {

        logger.info("delete shipment");

        this.shipmentService.deleteShipment(shipmentId);

        return new ResponseEntity<>(
                APIResponse.successMessage("SHIPMENT_DELETE_SUCCESS", "Shipment deleted"),
                HttpStatus.OK
        );
    }
}