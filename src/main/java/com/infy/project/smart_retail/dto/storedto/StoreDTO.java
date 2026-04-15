package com.infy.project.smart_retail.dto.storedto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@NoArgsConstructor
public class StoreDTO {

    private Integer storeId;

    @NotBlank(message = "{store.name.blank}")
    private String storeName;

    @NotBlank(message = "{store.location.blank}")
    private String location;

    @NotBlank(message = "{store.type.blank}")
    private String type;

    @NotNull(message = "{store.size.null}")
    @Min(value = 1, message = "{store.size.invalid}")
    private Integer size;

    @NotNull(message = "{store.noAisles.null}")
    @Min(value = 1, message = "{store.noAisles.invalid}")
    private Integer numberOfAisles;

    @NotBlank(message = "{store.opHours.blank}")
    private String operatingHours;

    @NotNull(message = "{store.shelf.null}")
    @Size(min = 1, max = 100, message = "{store.shelf.size}")
    List<ShelfDTO> shelves;
}
