package com.infy.project.smart_retail.dto.storedto;

import com.infy.project.smart_retail.enums.LogTypes;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoreLogDTO {
    private Integer logId;

    @NotNull(message = "{storelog.type.null}")
    private LogTypes logType;

    @NotNull(message = "{storelog.quantity.null}")
    @Min(value = 0, message = "{storelog.quantity.min}")
    private Integer quantity;

    @NotNull(message = "{storelog.entryDate.null}")
    private LocalDate entryDate;

    @NotNull(message = "{storelog.productId.null}")
    private Integer productId;

    @NotNull(message = "{storelog.sensorId.null}")
    private Integer sensorId;
}
