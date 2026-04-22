package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestDTO;
import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestDTO2;
import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestDTO3;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.entity.ReorderRequest;
import com.infy.project.smart_retail.entity.storeentity.Store;
import com.infy.project.smart_retail.entity.warehouseentity.WareHouse;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.exception.ProductException;
import com.infy.project.smart_retail.exception.ReorderRequestException;
import com.infy.project.smart_retail.exception.StoreException;
import com.infy.project.smart_retail.exception.WareHouseException;
import com.infy.project.smart_retail.repository.*;
import com.infy.project.smart_retail.utility.Extractor;
import jakarta.persistence.EntityManager;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReorderRequestService {
    private final WareHouseInventoryRepository wareHouseInventoryRepository;
    private final ReorderRequestRepository reorderRequestRepository;
    private final ProductRepository productRepository;
    private final WareHouseRepository wareHouseRepository;
    private final StoreRepository storeRepository;
    private final ModelMapper modelMapper;
    private final Extractor extractor;

    public ReorderRequestService(WareHouseInventoryRepository wareHouseInventoryRepository, ReorderRequestRepository reorderRequestRepository, ModelMapper modelMapper, EntityManager entityManager, ProductRepository productRepository, WareHouseRepository wareHouseRepository, StoreRepository storeRepository, Extractor extractor) {
        this.wareHouseInventoryRepository = wareHouseInventoryRepository;
        this.reorderRequestRepository = reorderRequestRepository;
        this.modelMapper = modelMapper;
        this.productRepository = productRepository;
        this.wareHouseRepository = wareHouseRepository;
        this.storeRepository = storeRepository;
        this.extractor = extractor;
    }

    //apply a request for a given product, by a store, for a selected warehouse
    public void applyReorderRequest(ReorderRequestDTO dto){
        ReorderRequest reorderRequest = this.modelMapper.map(dto, ReorderRequest.class);
        Optional<WareHouse> wareHouseOptional= this.wareHouseRepository.findById(Long.valueOf(dto.getWareHouseId()));
        WareHouse wareHouse = wareHouseOptional.orElseThrow(() -> new WareHouseException("error.wareHouse.not_found", "WAREHOUSE_NOT_FOUND", HttpStatus.NOT_FOUND));
        Optional<Product> productOptional= this.productRepository.findById(dto.getProductId());
        Product product = productOptional.orElseThrow(() -> new ProductException("error.product.not_found", "PRODUCT_NOT_FOUND", HttpStatus.NOT_FOUND));
        Optional<Store> storeOptional= this.storeRepository.findById(Long.valueOf(dto.getStoreId()));
        Store store = storeOptional.orElseThrow(() -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));

        reorderRequest.setReorderRequestStatus(ReorderRequestStatus.PENDING);
        reorderRequest.setIssuedDate(LocalDate.now());
        reorderRequest.setStore(store);
        reorderRequest.setProduct(product);
        reorderRequest.setWareHouse(wareHouse);
        this.reorderRequestRepository.save(reorderRequest);
    }

    //get all the reorderRequests for a particular store
    public List<ReorderRequestDTO2> getReorderRequestsForStore(){
        Integer userId = this.extractor.getUserId();
        Optional<Store> storeOptional= this.storeRepository.findStoreByUserId(userId);
        Store store = storeOptional.orElseThrow(() -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));
        List<ReorderRequest> reorderRequests = this.reorderRequestRepository.findReorderRequestByStore_StoreId(store.getStoreId());
        return reorderRequests.stream().map(r -> ReorderRequestDTO2
                .builder()
                .reorderRequestId(r.getReorderRequestId())
                .quantity(r.getQuantity())
                .estimatedDeliveryDate(r.getEstimatedDeliveryDate())
                .issuedDate(r.getIssuedDate())
                .product(r.getProduct())
                .reorderRequestUrgency(r.getReorderRequestUrgency())
                .reorderRequestStatus(r.getReorderRequestStatus())
                .wareHouseName(r.getWareHouse().getWarehouseName()).build()).toList();
    }
    //get all the reorderRequests for a particular warehouse
    public List<ReorderRequestDTO3> getReorderRequestsForWareHouse(){
        Integer userId = this.extractor.getUserId();
        Optional<WareHouse> wareHouseOptional = this.wareHouseRepository.findWareHouseByUserId(userId);
        WareHouse wareHouse = wareHouseOptional.orElseThrow(() -> new WareHouseException("error.warehouse.not_found", "WARE_HOUSE_NOT_FOUND", HttpStatus.NOT_FOUND));
        List<ReorderRequest> reorderRequests = this.reorderRequestRepository.findReorderRequestByWareHouse_WareHouseId(wareHouse.getWareHouseId());
        return reorderRequests.stream().map(r -> ReorderRequestDTO3
                .builder()
                .reorderRequestId(r.getReorderRequestId())
                .quantity(r.getQuantity())
                .estimatedDeliveryDate(r.getEstimatedDeliveryDate())
                .issuedDate(r.getIssuedDate())
                .product(r.getProduct())
                .reorderRequestUrgency(r.getReorderRequestUrgency())
                .reorderRequestStatus(r.getReorderRequestStatus())
                .storeName(r.getStore().getStoreName()).build()).toList();
    }

    // a warehouse operator accepts or rejects a reorder request
    public void setStatusForReorderRequest(Integer reorderRequestId, ReorderRequestStatus status){


            //  Cannot set back to pending
            if(status == ReorderRequestStatus.PENDING){
                throw new ReorderRequestException(
                        "error.reorderrequest.invalid_operation",
                        "REORDER_REQUEST_INVALID_OPERATION",
                        HttpStatus.BAD_REQUEST
                );
            }

            // Fetch request
            ReorderRequest request = reorderRequestRepository.findById(reorderRequestId)
                    .orElseThrow(() -> new ReorderRequestException(
                            "error.reorderrequest.not_found",
                            "REORDER_REQUEST_NOT_FOUND",
                            HttpStatus.NOT_FOUND
                    ));

            // Prevent re-processing
            if(request.getReorderRequestStatus() != ReorderRequestStatus.PENDING){
                throw new ReorderRequestException(
                        "error.reorderrequest.already_processed",
                        "REORDER_REQUEST_ALREADY_PROCESSED",
                        HttpStatus.BAD_REQUEST
                );
            }

            //  ACCEPT CASE → check stock
            if(status == ReorderRequestStatus.ACCEPTED){

                boolean exists = wareHouseInventoryRepository
                        .existsByProduct_ProductIdAndWareHouse_WareHouseId(
                                request.getProduct().getProductId(),
                                request.getWareHouse().getWareHouseId()
                        );

                if(!exists){
                    throw new ReorderRequestException(
                            "error.reorderrequest.stock_not_available",
                            "STOCK_NOT_AVAILABLE",
                            HttpStatus.BAD_REQUEST
                    );
                }

                request.setReorderRequestStatus(ReorderRequestStatus.ACCEPTED);
            }

            // REJECT CASE
            else if(status == ReorderRequestStatus.REJECTED){
                request.setReorderRequestStatus(ReorderRequestStatus.REJECTED);
            }

            // Save
            reorderRequestRepository.save(request);
        }


}
