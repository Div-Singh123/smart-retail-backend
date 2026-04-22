package com.infy.project.smart_retail.dto.warehousedto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WareHouseInventoryDTO {

    private Integer wareHouseInventoryId;

    @NotNull(message = "{warehouseInventory.productId.null}")
    private Integer productId;


}