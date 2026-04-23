package com.infy.project.smart_retail.dto.reorderrequestdto;

import com.infy.project.smart_retail.enums.ReorderRequestUrgencies;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
// this is the dto u receive for creating a reorderRequest
public class ReorderRequestCreateDTO {
    private Integer reorderRequestId;

    @NotNull(message = "{reorderRequest.quantity.null}")
    private Integer quantity;

    @NotNull(message = "{reorderRequest.estimatedDeliveryDate.null}")
    private LocalDate estimatedDeliveryDate;

    @NotNull(message = "{reorderRequest.reorderRequestUrgency.null}")
    private ReorderRequestUrgencies reorderRequestUrgency;

    @NotNull(message = "{reorderRequest.productId.null}")
    private Integer productId;

    @NotNull(message = "{reorderRequest.storeId.null}")
    private Integer storeId;

    @NotNull(message = "{reorderRequest.wareHouseId.null}")
    private Integer wareHouseId;
}
