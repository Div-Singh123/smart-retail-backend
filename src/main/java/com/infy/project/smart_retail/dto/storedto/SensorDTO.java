package com.infy.project.smart_retail.dto.storedto;

import com.infy.project.smart_retail.dto.ProductDTO;
import com.infy.project.smart_retail.enums.SensorLevel;
import com.infy.project.smart_retail.enums.SensorStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class SensorDTO {

    private Integer sensorId;

    private SensorLevel sensorLevel;

    private SensorStatus sensorStatus;

    @NotNull(message = "{sensor.quantity.null}")
    @Min(value = 0, message = "{sensor.quantity.min}")
    private Integer quantity;

    @NotNull(message = "{sensor.capacity.null}")
    @Min(value = 0, message = "{sensor.capacity.min}")
    @Max(value = 200, message = "{sensor.capacity.max}")
    private Integer capacity;

    @NotNull(message = "{sensor.expirydate.null")
    @Future(message = "{sensor.expirydate.future}")
    private LocalDate productExpiryDate;

    @NotNull(message = "{sensor.product.null}")
    private ProductDTO productDTO;
}
