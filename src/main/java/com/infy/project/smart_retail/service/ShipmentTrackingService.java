package com.infy.project.smart_retail.service;



import com.infy.project.smart_retail.dto.warehousedto.ShipmentTrackingDTO;
import com.infy.project.smart_retail.enums.ShipmentStatus;
import com.infy.project.smart_retail.exception.ShipmentTrackingException;
import com.infy.project.smart_retail.exception.UserException;

import java.util.List;

public interface ShipmentTrackingService {

    ShipmentTrackingDTO createShipment(ShipmentTrackingDTO dto)
            throws ShipmentTrackingException, UserException;

    ShipmentTrackingDTO updateShipment(Integer shipmentId, ShipmentTrackingDTO dto)
            throws ShipmentTrackingException, UserException;

    ShipmentTrackingDTO getShipmentById(Integer shipmentId)
            throws ShipmentTrackingException;

    ShipmentTrackingDTO getShipmentByRequestId(Integer requestId)
            throws ShipmentTrackingException;

    List<ShipmentTrackingDTO> getAllShipments();

    List<ShipmentTrackingDTO> getShipmentsByStatus(ShipmentStatus status);

    void deleteShipment(Integer shipmentId) throws ShipmentTrackingException, UserException;
}
