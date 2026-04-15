package com.infy.project.smart_retail.service;


import com.infy.project.smart_retail.dto.warehousedto.ShipmentTrackingDTO;
import com.infy.project.smart_retail.entity.warehouseentity.ShipmentTracking;
import com.infy.project.smart_retail.enums.ShipmentStatus;
import com.infy.project.smart_retail.exception.ShipmentTrackingException;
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

    public ShipmentTrackingServiceImpl(ShipmentTrackingRepository shipmentRepository,
                                       ModelMapper modelMapper,
                                       Extractor extractor) {
        this.shipmentRepository = shipmentRepository;
        this.modelMapper = modelMapper;
        this.extractor = extractor;
    }

    @Override
    public ShipmentTrackingDTO createShipment(ShipmentTrackingDTO dto)
            throws ShipmentTrackingException {

        Optional<ShipmentTracking> optional =
                this.shipmentRepository.findByRequestId(dto.getRequestId());

        if (optional.isPresent()) {
            throw new ShipmentTrackingException(
                    "error.shipment.already_exists",
                    "SHIPMENT_ALREADY_EXISTS",
                    HttpStatus.CONFLICT
            );
        }

        ShipmentTracking shipment = modelMapper.map(dto, ShipmentTracking.class);

        if (shipment.getStatus() == null) {
            shipment.setStatus(ShipmentStatus.PACKED);
        }

        shipment = this.shipmentRepository.save(shipment);
        logger.info(shipment.toString());

        return modelMapper.map(shipment, ShipmentTrackingDTO.class);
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

        shipment.setCarrierName(dto.getCarrierName());
        shipment.setEstimatedDeliveryDate(dto.getEstimatedDeliveryDate());
        shipment.setEstimatedDeliveryTime(dto.getEstimatedDeliveryTime());
        shipment.setStatus(dto.getStatus());

        if (dto.getStatus() == ShipmentStatus.DELIVERED) {
            shipment.setDeliveryDate(LocalDate.now());
        }

        shipment = this.shipmentRepository.save(shipment);

        return modelMapper.map(shipment, ShipmentTrackingDTO.class);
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

        return modelMapper.map(shipment, ShipmentTrackingDTO.class);
    }

    @Override
    public ShipmentTrackingDTO getShipmentByRequestId(Integer requestId)
            throws ShipmentTrackingException {

        Optional<ShipmentTracking> optional =
                this.shipmentRepository.findByRequestId(requestId);

        ShipmentTracking shipment = optional.orElseThrow(
                () -> new ShipmentTrackingException(
                        "error.shipment.not_found",
                        "SHIPMENT_NOT_FOUND",
                        HttpStatus.NOT_FOUND
                )
        );

        return modelMapper.map(shipment, ShipmentTrackingDTO.class);
    }

    @Override
    public List<ShipmentTrackingDTO> getAllShipments() {

        List<ShipmentTracking> shipments = this.shipmentRepository.findAll();
        List<ShipmentTrackingDTO> dtoList = new ArrayList<>();

        for (ShipmentTracking shipment : shipments) {
            dtoList.add(modelMapper.map(shipment, ShipmentTrackingDTO.class));
        }

        return dtoList;
    }

    @Override
    public List<ShipmentTrackingDTO> getShipmentsByStatus(ShipmentStatus status) {

        List<ShipmentTracking> shipments =
                this.shipmentRepository.findByStatus(status);

        List<ShipmentTrackingDTO> dtoList = new ArrayList<>();

        for (ShipmentTracking shipment : shipments) {
            dtoList.add(modelMapper.map(shipment, ShipmentTrackingDTO.class));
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