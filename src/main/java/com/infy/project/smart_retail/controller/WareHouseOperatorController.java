package com.infy.project.smart_retail.controller;

import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.dto.IssueDTO;
import com.infy.project.smart_retail.dto.reorderrequestdto.ReorderRequestWarehouseViewDTO;
import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.enums.Roles;
import com.infy.project.smart_retail.exception.UserException;
import com.infy.project.smart_retail.exception.WareHouseException;
import com.infy.project.smart_retail.service.IssueService;
import com.infy.project.smart_retail.service.ReorderRequestService;
import com.infy.project.smart_retail.service.WareHouseService;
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
@RequestMapping("/warehouseoperator")
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class WareHouseOperatorController {

    private static final Logger logger = LoggerFactory.getLogger(WareHouseOperatorController.class);

    private final WareHouseService wareHouseService;
    private final IssueService issueService;
    private final ReorderRequestService reorderRequestService;

    public WareHouseOperatorController(WareHouseService wareHouseService, IssueService issueService, ReorderRequestService reorderRequestService) {
        this.wareHouseService = wareHouseService;
        this.issueService=issueService;
        this.reorderRequestService = reorderRequestService;
    }

    // Check authentication
    @GetMapping("/secure")
    public ResponseEntity<Object> secure(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new ResponseEntity<>("UserId: " + userId + " Roles: " + roles, HttpStatus.OK);
    }

    // GET WAREHOUSE
    @GetMapping("/warehouse")
    public ResponseEntity<WareHouseDTO> getWareHouse() throws UserException, WareHouseException {

        logger.info("get WareHouse");

        Integer userId = Integer.parseInt(
                SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString()
        );

        WareHouseDTO wareHouseDTO = this.wareHouseService.getWareHouse(userId);

        return new ResponseEntity<>(wareHouseDTO, HttpStatus.OK);
    }

    // UPDATE WAREHOUSE
    @PutMapping("/warehouse")
    public ResponseEntity<Object> updateWareHouse(
            @Validated @RequestBody WareHouseDTO wareHouseDTO)
            throws WareHouseException, UserException {

        this.wareHouseService.updateWareHouse(wareHouseDTO);

        return new ResponseEntity<>("WareHouse updated", HttpStatus.OK);
    }

    // DELETE WAREHOUSE
    @DeleteMapping("/warehouse/{warehouseId}")
    public ResponseEntity<String> deleteWareHouse(
            @PathVariable("warehouseId") Integer warehouseId)
            throws WareHouseException, UserException {

        logger.info("delete WareHouse by WareHouse id");

        this.wareHouseService.deleteWareHouse(warehouseId);

        return new ResponseEntity<>("WareHouse deleted", HttpStatus.OK);
    }

    //get reorderrequests as a warehouse operator
    @GetMapping("/reorder")
    public ResponseEntity<APIResponse<List<ReorderRequestWarehouseViewDTO>>> getReorderRequests(){
        List<ReorderRequestWarehouseViewDTO> list = this.reorderRequestService.getReorderRequestsForWareHouse();
        return ResponseEntity.status(HttpStatus.OK).body(APIResponse.success("REORDER_REQUESTS_RETRIEVAL_SUCCESS", list));
    }

    //update reorder request status
    @PutMapping("/reorder/{id}/status")
    public ResponseEntity<APIResponse> updateReorderStatus(
            @PathVariable Integer id,
            @RequestParam ReorderRequestStatus status){

        this.reorderRequestService.setStatusForReorderRequest(id, status);

        return ResponseEntity.status(HttpStatus.OK)
                .body(APIResponse.successMessage(
                        "REORDER_STATUS_UPDATED",
                        "Reorder request status updated successfully"
                ));
    }

    //raise issue as warehouse operator
    @PostMapping("/issue")
    public ResponseEntity<APIResponse<IssueDTO>> createIssue(@RequestBody IssueDTO issueDTO)
    {
        IssueDTO response = issueService.createIssue(issueDTO, Roles.WAREHOUSEOPERATOR);

        return ResponseEntity.status(HttpStatus.CREATED).body(APIResponse.success("201",response,"ISSUE_CREATED_SUCCESSFULLY"));
    }
}