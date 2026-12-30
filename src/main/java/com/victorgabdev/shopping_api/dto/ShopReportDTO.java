package com.victorgabdev.shopping_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Relatório de compras")
public record ShopReportDTO(
        @Schema(description = "Quantidade de compras", example = "4")
        Integer count,
        @Schema(description = "Soma dos totais das compras", example = "9999.60")
        BigDecimal total,
        @Schema(description = "Valor médio por compra", example = "2499.90")
        BigDecimal mean) {
}
