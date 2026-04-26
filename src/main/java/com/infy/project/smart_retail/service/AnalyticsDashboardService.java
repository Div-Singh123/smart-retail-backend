package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.dashboarddto.DashboardDTO;
import com.infy.project.smart_retail.dto.dashboarddto.DashboardResponseDTO;
import com.infy.project.smart_retail.dto.dashboarddto.StoreAnalyticsDTO;
import com.infy.project.smart_retail.enums.ReorderRequestStatus;
import com.infy.project.smart_retail.repository.AnalyticsRepository;
import com.infy.project.smart_retail.repository.ReorderRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AnalyticsDashboardService {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    @Autowired
    private ReorderRequestRepository reorderRequestRepository;

    public DashboardDTO getDashboardData() {
        DashboardDTO dto = new DashboardDTO();

        dto.setTotalStockValue(
                Optional.ofNullable(analyticsRepository.getTotalStockValue()).orElse(0.0)
        );

        dto.setStockoutCount(
                analyticsRepository.getStockoutCount()
        );

        dto.setExpiryAlertCount(
                analyticsRepository.getExpiryAlertCount(LocalDate.now().plusDays(7))
        );

        dto.setReorderPendingCount(
                reorderRequestRepository.countByReorderRequestStatus(ReorderRequestStatus.PENDING)
        );

        return dto;
    }

    public DashboardResponseDTO getDashboard(Integer storeId, String location, String category) {

        DashboardResponseDTO response = new DashboardResponseDTO();

        response.setTotalStockValue(
                Optional.ofNullable(analyticsRepository.getTotalStockValue()).orElse(0.0)
        );

        response.setStockoutCount(
                analyticsRepository.getStockoutCount()
        );

        response.setExpiryAlertCount(
                analyticsRepository.getExpiryAlertCount(LocalDate.now().plusDays(7))
        );

        response.setReorderPendingCount(
                reorderRequestRepository.countByReorderRequestStatus(ReorderRequestStatus.PENDING)
        );

        List<Object[]> data = analyticsRepository.getStoreWiseAnalyticsFiltered(
                LocalDate.now().plusDays(7),
                storeId,
                location,
                category
        );

        Map<Integer, Long> reorderMap = reorderRequestRepository
                .getPendingReordersByStore(ReorderRequestStatus.PENDING)
                .stream()
                .collect(Collectors.toMap(
                        r -> (Integer) r[0],
                        r -> (Long) r[1]
                ));

        List<StoreAnalyticsDTO> list = new ArrayList<>();

        for (Object[] row : data) {

            StoreAnalyticsDTO dto = new StoreAnalyticsDTO();

            Integer id = ((Number) row[0]).intValue();

            dto.setStoreName((String) row[1]);
            dto.setRegion((String) row[2]);

            dto.setStockValue(
                    row[3] != null ? ((Number) row[3]).doubleValue() : 0.0
            );

            dto.setStockouts(
                    row[4] != null ? ((Number) row[4]).longValue() : 0L
            );

            dto.setExpiryAlerts(
                    row[5] != null ? ((Number) row[5]).longValue() : 0L
            );

            dto.setPendingReorders(
                    reorderMap.getOrDefault(id, 0L)
            );

            dto.setTurnoverRate(
                    dto.getStockValue() != null ? dto.getStockValue() / 100000 : 0.0
            );

            list.add(dto);
        }

        response.setStoreData(list);

        return response;
    }
}
