package com.infy.project.smart_retail.dto.dashboarddto;

import lombok.Data;

import java.util.List;

@Data
public class DashboardResponseDTO {

    private Double totalStockValue;
    private Long stockoutCount;
    private Long reorderPendingCount;
    private Long expiryAlertCount;

    private List<StoreAnalyticsDTO> storeData;
}