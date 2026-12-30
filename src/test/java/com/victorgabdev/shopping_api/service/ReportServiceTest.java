package com.victorgabdev.shopping_api.service;

import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.exception.InvalidPeriodException;
import com.victorgabdev.shopping_api.model.Shop;
import com.victorgabdev.shopping_api.repository.ShopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIM = LocalDate.of(2026, 12, 31);

    @Mock
    private ShopRepository shopRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void getShopByFiltersConvertsShops() {
        Shop shop = new Shop();
        shop.setId(1L);
        when(shopRepository.getShopByFilters(INICIO, FIM, BigDecimal.TEN)).thenReturn(List.of(shop));

        assertEquals(1L, reportService.getShopByFilters(INICIO, FIM, BigDecimal.TEN).getFirst().getId());
    }

    @Test
    void getReportByDateReturnsReport() {
        ShopReportDTO report = new ShopReportDTO(1, BigDecimal.TEN, BigDecimal.TEN);
        when(shopRepository.getReportByDate(INICIO, FIM)).thenReturn(report);

        assertEquals(report, reportService.getReportByDate(INICIO, FIM));
    }

    @Test
    void rejectsInvertedPeriod() {
        assertThrows(InvalidPeriodException.class, () -> reportService.getShopByFilters(FIM, INICIO, null));
        assertThrows(InvalidPeriodException.class, () -> reportService.getReportByDate(FIM, INICIO));
        verifyNoInteractions(shopRepository);
    }
}
