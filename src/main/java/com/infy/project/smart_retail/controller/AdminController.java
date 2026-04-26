package com.infy.project.smart_retail.controller;


import com.infy.project.smart_retail.dto.dashboarddto.DashboardDTO;
import com.infy.project.smart_retail.dto.dashboarddto.DashboardResponseDTO;
import com.infy.project.smart_retail.dto.storedto.StoreDTO;
import com.infy.project.smart_retail.dto.warehousedto.WareHouseDTO;
import com.infy.project.smart_retail.entity.Role;
import com.infy.project.smart_retail.service.AdminServiceImpl;
import com.infy.project.smart_retail.service.AnalyticsDashboardService;
import com.infy.project.smart_retail.service.StoreService;
import com.infy.project.smart_retail.service.WareHouseServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//admin contollers

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    @Autowired
    private AdminServiceImpl roleRequestServiceImpl;

    @Autowired
    private StoreService storeService;

    @Autowired
    private WareHouseServiceImpl wareHouseService;

    @Autowired
    private AnalyticsDashboardService analyticsDashboardService;

    // Get all pending role requests
    @GetMapping("/role-requests")                //WORKKING
    public List<Role> getPendingRequests() {

        return roleRequestServiceImpl.getPendingRequests();
    }



    // Approve request
    @PostMapping("/approve/{requestId}")
    public Role approveRequest(@PathVariable Integer requestId) {

        return roleRequestServiceImpl.approveRequest(requestId);
    }

    // Reject request
    @PostMapping("/reject/{requestId}")
    public ResponseEntity<String> rejectRequest(@PathVariable Integer requestId) {
        roleRequestServiceImpl.rejectRequest(requestId);
        return ResponseEntity.ok("Request rejected and deleted");
    }


    // View store details before approval
    @GetMapping("/store-details/{userId}")
    public StoreDTO getStoreDetails(@PathVariable Integer userId) throws Exception {
        return storeService.getStore(userId);
    }


    //view warehoiuse details before approval
    @GetMapping("/warehouse-details/{userId}")
    public WareHouseDTO getWareHouseDetails(@PathVariable Integer userId) throws Exception {
        return  wareHouseService.getWareHouse(userId);
    }

    //=====================dashboard APIS ===============================



    @GetMapping("/analytics")
    public DashboardDTO getDashboardAnalytics(){
        return analyticsDashboardService.getDashboardData();
    }

    @GetMapping("/dashboard")
    public DashboardResponseDTO getDashboard(
            @RequestParam(required = false) Integer storeId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category
    ) {
        return analyticsDashboardService.getDashboard(storeId, location, category);
    }

}
