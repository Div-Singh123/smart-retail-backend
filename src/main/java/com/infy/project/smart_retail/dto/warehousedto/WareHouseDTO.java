package com.infy.project.smart_retail.dto.warehousedto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class WareHouseDTO {

    private Integer wareHouseId;

    @NotBlank(message = "{warehouse.name.blank}")
    private String warehouseName;

    @NotBlank(message = "{warehouse.location.blank}")
    private String location;


    @NotNull(message = "{warehouse.storageCapacity.null}")
    private Integer storageCapacity;

    @NotNull(message = "{warehouse.userId.null}")
    private Integer userId;

    @NotNull(message = "{warehouse.inventoryList.null}")
    @Valid
    private List<WareHouseInventoryDTO> inventoryList;


}