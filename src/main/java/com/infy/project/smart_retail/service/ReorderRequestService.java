package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.reorderrequestdto.*;
import com.infy.project.smart_retail.dto.storedto.ShelfDTO;
import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.entity.ReorderRequest;
import com.infy.project.smart_retail.entity.storeentity.Store;
import com.infy.project.smart_retail.entity.warehouseentity.WareHouse;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.enums.ReorderRequestUrgencies;
import com.infy.project.smart_retail.enums.StockAlertType;
import com.infy.project.smart_retail.exception.ProductException;
import com.infy.project.smart_retail.exception.ReorderRequestException;
import com.infy.project.smart_retail.exception.StoreException;
import com.infy.project.smart_retail.exception.WareHouseException;
import com.infy.project.smart_retail.repository.*;
import com.infy.project.smart_retail.utility.Extractor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReorderRequestService {
    private final WareHouseInventoryRepository wareHouseInventoryRepository;
    private final ReorderRequestRepository reorderRequestRepository;
    private final ProductRepository productRepository;
    private final WareHouseRepository wareHouseRepository;
    private final StoreRepository storeRepository;
    private final ModelMapper modelMapper;
    private final Extractor extractor;
    private final StoreService storeService;
    private final WareHouseInventoryService wareHouseInventoryService;

    public ReorderRequestService(WareHouseInventoryRepository wareHouseInventoryRepository, ReorderRequestRepository reorderRequestRepository, ModelMapper modelMapper,ProductRepository productRepository, WareHouseRepository wareHouseRepository, StoreRepository storeRepository, Extractor extractor, StoreService storeService, WareHouseInventoryService wareHouseInventoryService) {
        this.wareHouseInventoryRepository = wareHouseInventoryRepository;
        this.reorderRequestRepository = reorderRequestRepository;
        this.modelMapper = modelMapper;
        this.productRepository = productRepository;
        this.wareHouseRepository = wareHouseRepository;
        this.storeRepository = storeRepository;
        this.extractor = extractor;
        this.storeService = storeService;
        this.wareHouseInventoryService = wareHouseInventoryService;
    }

    //apply a request for a given product, by a store, for a selected warehouse
    public void applyReorderRequest(ReorderRequestCreateDTO dto){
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
    public List<ReorderRequestStoreViewDTO> getReorderRequestsForStore(){
        Integer userId = this.extractor.getUserId();
        Optional<Store> storeOptional= this.storeRepository.findStoreByUserId(userId);
        Store store = storeOptional.orElseThrow(() -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));
        List<ReorderRequest> reorderRequests = this.reorderRequestRepository.findReorderRequestByStore_StoreId(store.getStoreId());
        return reorderRequests.stream().map(r -> ReorderRequestStoreViewDTO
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
    public List<ReorderRequestWarehouseViewDTO> getReorderRequestsForWareHouse(){
        Integer userId = this.extractor.getUserId();
        Optional<WareHouse> wareHouseOptional = this.wareHouseRepository.findWareHouseByUserId(userId);
        WareHouse wareHouse = wareHouseOptional.orElseThrow(() -> new WareHouseException("error.warehouse.not_found", "WARE_HOUSE_NOT_FOUND", HttpStatus.NOT_FOUND));
        List<ReorderRequest> reorderRequests = this.reorderRequestRepository.findReorderRequestByWareHouse_WareHouseId(wareHouse.getWareHouseId());
        return reorderRequests.stream().map(r -> ReorderRequestWarehouseViewDTO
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

    public List<ReorderRequestFormDTO> getAutoSuggestedReorders(){
        // look for products that are expiring, low in stock
        // find common ones
        // for each product find the maxQuantity, and the warehouses that provide it
        Optional<Store> optional = this.storeRepository.findStoreByUserId(this.extractor.getUserId());
        Store store = optional.orElseThrow(() -> new StoreException("error.store.not_found", "STORE_NOT_FOUND", HttpStatus.NOT_FOUND));
        List<ShelfDTO> lowStockList = this.storeService.getLowInventoryList(store.getStoreId(), 20); //hardcoded for now get from db later
        List<ShelfDTO> expiringStockList = this.storeService.getExpiringInventoryList(store.getStoreId(),7); //same get from db later
        // map with shelfId as key, ReorderRequestFormDTO as value, if value is not null then both
        Map<Integer, ReorderRequestFormDTO> map = new HashMap<>();

        //process the low stock
        for(ShelfDTO shelfDTO : lowStockList){
            ReorderRequestFormDTO reorderRequestFormDTO = new ReorderRequestFormDTO();
            reorderRequestFormDTO.setStoreId(store.getStoreId());
            reorderRequestFormDTO.setProductId(shelfDTO.getSensorDTO().getProductDTO().getProductId());
            reorderRequestFormDTO.setProductName(shelfDTO.getSensorDTO().getProductDTO().getProductName());
            Integer productId = shelfDTO.getSensorDTO().getProductDTO().getProductId();
            List<WareHouseDTO> wareHouseDTOList = this.wareHouseInventoryService.getWareHousesForProduct(productId);
            List<WarehouseSummaryDTO> warehouseSummaryDTOList = wareHouseDTOList.stream().map(w -> WarehouseSummaryDTO
                    .builder()
                    .warehouseId(w.getWareHouseId())
                    .warehouseName(w.getWarehouseName())
                    .location(w.getLocation())
                    .build()
            ).toList();
            reorderRequestFormDTO.setWarehouseOptions(warehouseSummaryDTOList);
            reorderRequestFormDTO.setMaxQuantity(shelfDTO.getSensorDTO().getCapacity());
            reorderRequestFormDTO.setQuantity(shelfDTO.getSensorDTO().getCapacity() - shelfDTO.getSensorDTO().getQuantity());
            reorderRequestFormDTO.setStockAlertType(StockAlertType.LOW);
            reorderRequestFormDTO.setReorderRequestUrgency(ReorderRequestUrgencies.MEDIUM);
            reorderRequestFormDTO.setEstimatedDeliveryDate(LocalDate.now().plusDays(3));
            map.put(shelfDTO.getShelfId(), reorderRequestFormDTO);
        }

        //process the expired ones
        for(ShelfDTO shelfDTO : expiringStockList){
            ReorderRequestFormDTO reorderRequestFormDTO;
            if(map.containsKey(shelfDTO.getShelfId())){
                //both expiring and low
                reorderRequestFormDTO = map.get(shelfDTO.getShelfId());
                reorderRequestFormDTO.setQuantity(shelfDTO.getSensorDTO().getCapacity());
                reorderRequestFormDTO.setStockAlertType(StockAlertType.LOW_AND_EXPIRING);
                map.replace(shelfDTO.getShelfId(), reorderRequestFormDTO);
            }
            else{
                reorderRequestFormDTO = new ReorderRequestFormDTO();
                reorderRequestFormDTO.setStoreId(store.getStoreId());
                reorderRequestFormDTO.setProductId(shelfDTO.getSensorDTO().getProductDTO().getProductId());
                reorderRequestFormDTO.setProductName(shelfDTO.getSensorDTO().getProductDTO().getProductName());
                Integer productId = shelfDTO.getSensorDTO().getProductDTO().getProductId();
                List<WareHouseDTO> wareHouseDTOList = this.wareHouseInventoryService.getWareHousesForProduct(productId);
                List<WarehouseSummaryDTO> warehouseSummaryDTOList = wareHouseDTOList.stream().map(w -> WarehouseSummaryDTO
                        .builder()
                        .warehouseId(w.getWareHouseId())
                        .warehouseName(w.getWarehouseName())
                        .location(w.getLocation())
                        .build()
                ).toList();
                reorderRequestFormDTO.setWarehouseOptions(warehouseSummaryDTOList);
                reorderRequestFormDTO.setMaxQuantity(shelfDTO.getSensorDTO().getCapacity());
                reorderRequestFormDTO.setQuantity(shelfDTO.getSensorDTO().getCapacity());
                reorderRequestFormDTO.setStockAlertType(StockAlertType.EXPIRING);
                reorderRequestFormDTO.setReorderRequestUrgency(ReorderRequestUrgencies.MEDIUM);
                reorderRequestFormDTO.setEstimatedDeliveryDate(LocalDate.now().plusDays(3));
                map.put(shelfDTO.getShelfId(), reorderRequestFormDTO);
            }
        }
        return new ArrayList<>(map.values());
    }
}
