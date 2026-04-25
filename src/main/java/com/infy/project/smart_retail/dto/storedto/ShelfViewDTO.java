package com.infy.project.smart_retail.dto.storedto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class ShelfViewDTO {
    private String productName;
    private String categoryName;
    private Integer aisleNumber;
    private String shelfSection;
    private Integer quantity;
    private LocalDate productExpiryDate;
    private Integer daysLeft;
}
