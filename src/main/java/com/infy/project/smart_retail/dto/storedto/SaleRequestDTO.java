package com.infy.project.smart_retail.dto.storedto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class SaleRequestDTO {

    @NotNull(message = "{storelog.quantity.null}")
    @Min(value = 0, message = "{storelog.quantity.min}")
    private Integer quantity;

}
