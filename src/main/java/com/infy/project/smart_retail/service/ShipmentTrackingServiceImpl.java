package com.infy.project.smart_retail.service;


import com.infy.project.smart_retail.dto.warehousedto.ShipmentTrackingDTO;
import com.infy.project.smart_retail.entity.ReorderRequest;
import com.infy.project.smart_retail.entity.warehouseentity.ShipmentTracking;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.enums.ShipmentStatus;
import com.infy.project.smart_retail.exception.ShipmentTrackingException;
import com.infy.project.smart_retail.repository.ReorderRequestRepository;
import com.infy.project.smart_retail.repository.ShipmentTrackingRepository;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ShipmentTrackingServiceImpl implements ShipmentTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(ShipmentTrackingServiceImpl.class);

    private final ShipmentTrackingRepository shipmentRepository;
    private final ModelMapper modelMapper;
    private final Extractor extractor;
    private final ReorderRequestRepository reorderRequestRepository;

    public ShipmentTrackingServiceImpl(ShipmentTrackingRepository shipmentRepository,
                                       ModelMapper modelMapper,
                                       Extractor extractor, ReorderRequestRepository reorderRequestRepository) {
        this.shipmentRepository = shipmentRepository;
        this.modelMapper = modelMapper;
        this.extractor = extractor;
        this.reorderRequestRepository = reorderRequestRepository;
    }

    @Override
    public ShipmentTrackingDTO createShipment(ShipmentTrackingDTO dto)
            throws ShipmentTrackingException {

        //  check reorder exists
        ReorderRequest request = reorderRequestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new ShipmentTrackingException(
                        "error.reorder.not_found",
                        "REORDER_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                ));

        // ONLY ACCEPTED allowed
        if(request.getReorderRequestStatus() != ReorderRequestStatus.ACCEPTED){
            throw new ShipmentTrackingException(
                    "error.shipment.invalid",
                    "SHIPMENT_ALLOWED_ONLY_FOR_ACCEPTED_REQUEST",
                    HttpStatus.BAD_REQUEST
            );
        }

        //  prevent duplicate shipment
        Optional<ShipmentTracking> optional =
                shipmentRepository.findByReorderRequest_ReorderRequestId(dto.getRequestId());

        if(optional.isPresent()){
            throw new ShipmentTrackingException(
                    "error.shipment.already_exists",
                    "SHIPMENT_ALREADY_EXISTS",
                    HttpStatus.CONFLICT
            );
        }

        ShipmentTracking shipment = new ShipmentTracking();

        shipment.setCarrierName(dto.getCarrierName());
        shipment.setEstimatedDeliveryDate(dto.getEstimatedDeliveryDate());
        shipment.setEstimatedDeliveryTime(dto.getEstimatedDeliveryTime());
        shipment.setStatus(dto.getStatus());
        shipment.setReorderRequest(request);

        if(shipment.getStatus() == ShipmentStatus.DELIVERED){
            shipment.setDeliveryDate(LocalDate.now());
        }

        shipment = shipmentRepository.save(shipment);

        ShipmentTrackingDTO response = modelMapper.map(shipment, ShipmentTrackingDTO.class);
        response.setRequestId(shipment.getReorderRequest().getReorderRequestId());
        return response;

    }

    @Override
    public ShipmentTrackingDTO updateShipment(Integer shipmentId, ShipmentTrackingDTO dto)
            throws ShipmentTrackingException {

        Optional<ShipmentTracking> optional =
                this.shipmentRepository.findById(shipmentId);

        ShipmentTracking shipment = optional.orElseThrow(
                () -> new ShipmentTrackingException(
                        "error.shipment.not_found",
                        "SHIPMENT_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                )
        );

      // stop illegal updates
        if(shipment.getStatus() == ShipmentStatus.DELIVERED){
            throw new ShipmentTrackingException(
                    "error.shipment.already_delivered",
                    "SHIPMENT_ALREADY_DELIVERED",
                    HttpStatus.BAD_REQUEST
            );
        }

        shipment.setCarrierName(dto.getCarrierName());
        shipment.setEstimatedDeliveryDate(dto.getEstimatedDeliveryDate());
        shipment.setEstimatedDeliveryTime(dto.getEstimatedDeliveryTime());
        shipment.setStatus(dto.getStatus());

        if (dto.getStatus() == ShipmentStatus.DELIVERED) {
            shipment.setDeliveryDate(LocalDate.now());
        }

        shipment = this.shipmentRepository.save(shipment);

        ShipmentTrackingDTO response = modelMapper.map(shipment, ShipmentTrackingDTO.class);
        response.setRequestId(shipment.getReorderRequest().getReorderRequestId());
        return response;
    }

    @Override
    public ShipmentTrackingDTO getShipmentById(Integer shipmentId)
            throws ShipmentTrackingException {

        Optional<ShipmentTracking> optional =
                this.shipmentRepository.findById(shipmentId);

        ShipmentTracking shipment = optional.orElseThrow(
                () -> new ShipmentTrackingException(
                        "error.shipment.not_found",
                        "SHIPMENT_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                )
        );

        ShipmentTrackingDTO response = modelMapper.map(shipment, ShipmentTrackingDTO.class);
        response.setRequestId(shipment.getReorderRequest().getReorderRequestId());
        return response;
    }

    @Override
    public ShipmentTrackingDTO getShipmentByRequestId(Integer requestId)
            throws ShipmentTrackingException {

        Optional<ShipmentTracking> optional =
                this.shipmentRepository.findByReorderRequest_ReorderRequestId(requestId);

        ShipmentTracking shipment = optional.orElseThrow(
                () -> new ShipmentTrackingException(
                        "error.shipment.not_found",
                        "SHIPMENT_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                )
        );

        ShipmentTrackingDTO response = modelMapper.map(shipment, ShipmentTrackingDTO.class);
        response.setRequestId(shipment.getReorderRequest().getReorderRequestId());
        return response;
    }

    @Override
    public List<ShipmentTrackingDTO> getAllShipments() {

        List<ShipmentTracking> shipments = this.shipmentRepository.findAll();
        List<ShipmentTrackingDTO> dtoList = new ArrayList<>();

        for (ShipmentTracking shipment : shipments) {
            ShipmentTrackingDTO dto = modelMapper.map(shipment, ShipmentTrackingDTO.class);
            dto.setRequestId(shipment.getReorderRequest().getReorderRequestId());
            dtoList.add(dto);
        }

        return dtoList;
    }

    @Override
    public List<ShipmentTrackingDTO> getShipmentsByStatus(ShipmentStatus status) {

        List<ShipmentTracking> shipments =
                this.shipmentRepository.findByStatus(status);

        List<ShipmentTrackingDTO> dtoList = new ArrayList<>();

        for (ShipmentTracking shipment : shipments) {
            ShipmentTrackingDTO dto = modelMapper.map(shipment, ShipmentTrackingDTO.class);
            dto.setRequestId(shipment.getReorderRequest().getReorderRequestId());
            dtoList.add(dto);
        }

        return dtoList;
    }

    @Override
    public void deleteShipment(Integer shipmentId)
            throws ShipmentTrackingException {

        Optional<ShipmentTracking> optional =
                this.shipmentRepository.findById(shipmentId);

        ShipmentTracking shipment = optional.orElseThrow(
                () -> new ShipmentTrackingException(
                        "error.shipment.not_found",
                        "SHIPMENT_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                )
        );

        this.shipmentRepository.delete(shipment);
    }
}