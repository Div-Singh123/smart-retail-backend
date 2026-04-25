package com.infy.project.smart_retail.dto.storedto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreExpiryTrackerViewDTO {
    List <ShelfViewDTO> shelfViewDTOList;
    Integer expiredIn7Days;
    Integer expiredIn14Days;
    Integer expired;
    Integer expiredValue;
    Integer expiredIn7DaysValue;
    Integer expiredIn14DaysValue;
}
