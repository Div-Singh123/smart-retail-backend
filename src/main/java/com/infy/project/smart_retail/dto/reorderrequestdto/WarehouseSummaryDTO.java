package com.infy.project.smart_retail.dto.reorderrequestdto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseSummaryDTO {
    private Integer warehouseId;
    private String warehouseName;
    private String location;
}
