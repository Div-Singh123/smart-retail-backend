package com.infy.project.smart_retail.dto.reorderrequestdto;

import com.infy.project.smart_retail.enums.ReorderRequestUrgencies;
import com.infy.project.smart_retail.enums.StockAlertType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

// send to storemanager for reorder suggestion part
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReorderRequestFormDTO {

    private Integer quantity; // can be changed
    private Integer maxQuantity; // that the sensor can hold

    private LocalDate estimatedDeliveryDate; // can be changed

    private ReorderRequestUrgencies reorderRequestUrgency; // can be changed

    private Integer productId;
    private String productName; // for viewing

    private Integer storeId;

    private List<WarehouseSummaryDTO> warehouseOptions;

    private StockAlertType stockAlertType;
}
