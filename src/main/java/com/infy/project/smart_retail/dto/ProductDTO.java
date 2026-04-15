package com.infy.project.smart_retail.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    @NotNull(message = "{product.productid.null}")
    private Integer productId;

    @NotBlank(message = "{product.productname.blank}")
    private String productName;

    @NotBlank(message = "{product.categoryname.blank}")
    private String categoryName;

    @NotNull(message = "{product.price.null}")
    private Integer price;
}
