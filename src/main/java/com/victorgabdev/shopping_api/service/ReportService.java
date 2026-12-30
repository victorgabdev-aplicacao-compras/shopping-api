package com.victorgabdev.shopping_api.service;

import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.exception.InvalidPeriodException;
import com.victorgabdev.shopping_api.repository.ShopRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class ReportService {

    private final ShopRepository shopRepository;

    public ReportService(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    @Transactional(readOnly = true)
    public List<ShopDTO> getShopByFilters(LocalDate dataInicio, LocalDate dataFim, BigDecimal valorMinimo) {
        validatePeriod(dataInicio, dataFim);
        List<ShopDTO> shops = shopRepository.getShopByFilters(dataInicio, dataFim, valorMinimo).stream()
                .map(ShopDTO::convert)
                .toList();
        log.debug("Compras encontradas pelos filtros: quantidade={}", shops.size());
        return shops;
    }

    @Transactional(readOnly = true)
    public ShopReportDTO getReportByDate(LocalDate dataInicio, LocalDate dataFim) {
        validatePeriod(dataInicio, dataFim);
        ShopReportDTO report = shopRepository.getReportByDate(dataInicio, dataFim);
        log.debug("Relatório calculado: quantidade={}", report.count());
        return report;
    }

    private void validatePeriod(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new InvalidPeriodException();
        }
    }
}
