package com.infy.project.smart_retail.dto.warehousedto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class WareHouseDTO {

    private Integer wareHouseId;

    @NotBlank(message = "Warehouse name is required")
    private String warehouseName;

    @NotBlank(message = "Please provide a valid location")
    private String location;


    @NotNull(message = "Please provide a valid storage capacity")
    private Integer storageCapacity;

    @NotNull(message = "Please provide a valid userId")
    private Integer userId;

    @NotNull(message = "Inventory list cannot be null")
    @Valid
    private List<WareHouseInventoryDTO> inventoryList;


}