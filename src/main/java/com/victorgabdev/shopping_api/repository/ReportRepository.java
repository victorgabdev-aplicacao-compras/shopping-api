package com.victorgabdev.shopping_api.repository;

import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.model.Shop;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ReportRepository {

    List<Shop> getShopByFilters(LocalDate dataInicio, LocalDate dataFim, BigDecimal valorMinimo);

    ShopReportDTO getReportByDate(LocalDate dataInicio, LocalDate dataFim);
}
