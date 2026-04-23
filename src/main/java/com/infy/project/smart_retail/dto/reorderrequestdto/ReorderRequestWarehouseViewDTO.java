package com.infy.project.smart_retail.dto.reorderrequestdto;

import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.enums.ReorderRequestUrgencies;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
// For sending for viewing by storemanager
public class ReorderRequestWarehouseViewDTO {
    private Integer reorderRequestId;

    private Integer quantity;

    private LocalDate estimatedDeliveryDate;
    private LocalDate issuedDate;

    private Product product;

    private ReorderRequestUrgencies reorderRequestUrgency;

    private ReorderRequestStatus reorderRequestStatus;

    private String storeName;
}
