    package com.infy.project.smart_retail.controller;

    import com.infy.project.smart_retail.dto.APIResponse;
    import com.infy.project.smart_retail.dto.IssueDTO;
    import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestCreateDTO;
    import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestFormDTO;
    import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestStoreViewDTO;
    import com.infy.project.smart_retail.dto.storedto.SaleRequestDTO;
    import com.infy.project.smart_retail.dto.storedto.StoreDTO;
    import com.infy.project.smart_retail.dto.storedto.StoreLogDTO;
    import com.infy.project.smart_retail.dto.warehousedto.ShipmentTrackingDTO;
    import com.infy.project.smart_retail.enums.Roles;
    import com.infy.project.smart_retail.exception.ShipmentTrackingException;
    import com.infy.project.smart_retail.exception.StoreException;
    import com.infy.project.smart_retail.exception.UserException;
    import com.infy.project.smart_retail.service.IssueService;
    import com.infy.project.smart_retail.service.ReorderRequestService;
    import com.infy.project.smart_retail.service.ShipmentTrackingService;
    import com.infy.project.smart_retail.service.StoreService;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.core.Authentication;
    import org.springframework.security.core.GrantedAuthority;
    import org.springframework.security.core.context.SecurityContextHolder;
    import org.springframework.validation.annotation.Validated;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/storemanager")
    @Validated
    @CrossOrigin(origins = "http://localhost:4200")
    public class StoreManagerController {

        private static final Logger logger = LoggerFactory.getLogger(StoreManagerController.class);

        private final StoreService storeService;
        private final IssueService issueService;
        private final ReorderRequestService reorderRequestService;
        private final ShipmentTrackingService shipmentTrackingService;
        public StoreManagerController(StoreService storeService, IssueService issueService, ReorderRequestService reorderRequestService, ShipmentTrackingService shipmentTrackingService) {
            this.storeService = storeService;
            this.issueService=issueService;
            this.reorderRequestService = reorderRequestService;
            this.shipmentTrackingService = shipmentTrackingService;
        }

        @GetMapping("/secure")
        public ResponseEntity<APIResponse> secure(Authentication authentication) {
            String userId = (String) authentication.getPrincipal();

            List<String> roles = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            return new ResponseEntity<>(APIResponse.success("SECURE_CHECK" ,"UserId: " + userId + " Roles: " + roles),  HttpStatus.OK);
        }

        @GetMapping("/store") // returns all info related to store to the user
        public ResponseEntity<APIResponse> getStore() throws UserException, StoreException {
            logger.info("get store");
            Integer userId = Integer.parseInt(SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString());
            StoreDTO storeDTO = this.storeService.getStore(userId);
            return new ResponseEntity<>(APIResponse.success("STORE_RETRIEVAL_SUCCESS", storeDTO), HttpStatus.OK);
        }

        @PutMapping("/store")
        public ResponseEntity<APIResponse> updateStore(@Validated @RequestBody StoreDTO storeDTO) throws StoreException, UserException{
            this.storeService.updateStore(storeDTO);
            return new ResponseEntity<>(APIResponse.successMessage("STORE_UPDATE_SUCCESS","Store updated"), HttpStatus.OK);
        }

        @DeleteMapping("/store/{storeid}")
        public ResponseEntity<APIResponse>deleteStore(@PathVariable("storeid") Integer storeid) throws StoreException, UserException {
            logger.info("delete store by store id");
            this.storeService.deleteStore(storeid);
            return new ResponseEntity<>(APIResponse.successMessage("STORE_DELETE_SUCCESS","Store deleted"), HttpStatus.OK);
        }

        //an endpoint to log a sale
        @PostMapping("/sensor/{sensorid}/sale")
        public ResponseEntity<APIResponse<StoreLogDTO>> logStoreSale(
                @PathVariable("sensorid") Integer sensorid,
                @RequestBody SaleRequestDTO saleRequestDTO
        ){
            this.storeService.logStoreSale(saleRequestDTO, sensorid);
            return new ResponseEntity<>(APIResponse.successMessage("STORE_LOG_SALE_SUCCESS", "Sale has been logged"), HttpStatus.CREATED);
        }

        //an endpoint to log clearing of expired products
        @PostMapping("/store/{storeid}/clearexpire")
        public ResponseEntity<APIResponse> logStoreClearexpire(
                @PathVariable("storeid") Integer storeid
        ){
            Integer count = this.storeService.logStoreClearExpired(storeid);
            return new ResponseEntity<>(APIResponse.successMessage("STORE_LOG_CLEAR_EXPIRED_SUCCESS", count + " expired shelves were cleared and logged"), HttpStatus.CREATED);
        }

        @GetMapping("/reorder")
        public ResponseEntity<APIResponse<List<ReorderRequestStoreViewDTO>>> getReorderRequests(){
            List<ReorderRequestStoreViewDTO> list = this.reorderRequestService.getReorderRequestsForStore();
            return ResponseEntity.status(HttpStatus.OK).body(APIResponse.success("REORDER_REQUESTS_RETRIEVAL_SUCCESS", list));
        }

        @PostMapping("/reorder")
        public ResponseEntity<APIResponse> applyReorderRequest(@RequestBody ReorderRequestCreateDTO reorderRequestCreateDTO){
            this.reorderRequestService.applyReorderRequest(reorderRequestCreateDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(APIResponse.successMessage("REORDER_REQUEST_APPLY_SUCCESS", "Reorder Request has been applied"));
        }

        //to track the shipment of requested order
        @GetMapping("/shipment/{requestId}")
        public ResponseEntity<APIResponse> getShipmentStatus(@PathVariable Integer requestId) throws ShipmentTrackingException {
            ShipmentTrackingDTO response = shipmentTrackingService.getShipmentByRequestId(requestId);
            return ResponseEntity.status(HttpStatus.OK).body(APIResponse.success("SHIPMENT_FETCH_SUCCESS", response));
        }

        //endpoint to raise an issue as store manager
        @PostMapping("/issue")
        public ResponseEntity<APIResponse<IssueDTO>> createIssue(@RequestBody IssueDTO issueDTO)
        {
            IssueDTO response = issueService.createIssue(issueDTO, Roles.STOREMANAGER);
            return ResponseEntity.status(HttpStatus.CREATED).body(APIResponse.success("201",response,"ISSUE_CREATED_SUCCESSFULLY"));
        }
        // return a list of reorder requests, based on low quantity, and near expiry
        @GetMapping("/autosuggest/reorders")
        public ResponseEntity<APIResponse<List<ReorderRequestFormDTO>>> getAutoSuggestedReorders(){
           return new ResponseEntity<>(APIResponse.success("REORDER_AUTO_GEN_SUCCESS",this.reorderRequestService.getAutoSuggestedReorders()), HttpStatus.OK);
        }

    }
