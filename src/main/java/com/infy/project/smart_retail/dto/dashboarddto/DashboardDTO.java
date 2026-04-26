package com.infy.project.smart_retail.dto.dashboarddto;

import lombok.Data;

@Data
public class DashboardDTO {
    private Double totalStockValue;
    private Long stockoutCount;
    private   Long reorderPendingCount;
    private Long expiryAlertCount;
}
