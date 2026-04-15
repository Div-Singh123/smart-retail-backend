package com.infy.project.smart_retail.dto.storedto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class ShelfDTO {

    private Integer shelfId;

    @NotNull(message = "{shelf.aislenumber.null}")
    @Min(value = 1, message = "{shelf.aislenumber.min}")
    @Max(value = 100, message = "{shelf.aislenumber.max}")
    private Integer aisleNumber;

    @NotBlank(message = "shelf.shelfsection.blank")
    private String shelfSection; // e.g., Top-A, Middle-C

    @NotNull(message = "{shelf.sensor.null}")
    private SensorDTO sensorDTO;
}
