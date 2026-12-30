package com.victorgabdev.shopping_api.controller;

import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.exception.InvalidPeriodException;
import com.victorgabdev.shopping_api.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIM = LocalDate.of(2026, 12, 31);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService service;

    @Test
    void searchPassesFiltersToService() throws Exception {
        ShopDTO shop = new ShopDTO();
        shop.setId(1L);
        when(service.getShopByFilters(INICIO, FIM, new BigDecimal("10.50"))).thenReturn(List.of(shop));

        mockMvc.perform(get("/shopping/search?dataInicio=2026-12-01&dataFim=2026-12-31&valorMinimo=10.50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void searchAcceptsNoFilters() throws Exception {
        when(service.getShopByFilters(null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/shopping/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void reportReturnsTotals() throws Exception {
        when(service.getReportByDate(INICIO, FIM))
                .thenReturn(new ShopReportDTO(2, new BigDecimal("30.00"), new BigDecimal("15.00")));

        mockMvc.perform(get("/shopping/report?dataInicio=2026-12-01&dataFim=2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.total").value(30.0))
                .andExpect(jsonPath("$.mean").value(15.0));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/shopping/report",
            "/shopping/report?dataInicio=2026-12-01",
            "/shopping/report?dataInicio=abc&dataFim=2026-12-31",
            "/shopping/search?dataInicio=31/12/2026",
            "/shopping/search?valorMinimo=abc"
    })
    void rejectsMissingOrInvalidParameters(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void reportRejectsInvertedPeriod() throws Exception {
        when(service.getReportByDate(FIM, INICIO)).thenThrow(new InvalidPeriodException());

        mockMvc.perform(get("/shopping/report?dataInicio=2026-12-31&dataFim=2026-12-01"))
                .andExpect(status().isBadRequest());
    }
}
