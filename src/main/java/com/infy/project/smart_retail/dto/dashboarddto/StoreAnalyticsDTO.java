package com.infy.project.smart_retail.dto.dashboarddto;

import lombok.Data;

@Data
public class StoreAnalyticsDTO {
private String storeName;
private String region;
private Double stockValue;
private Long stockouts;
private Long pendingReorders;
private Long expiryAlerts;
private Double turnoverRate;
}
