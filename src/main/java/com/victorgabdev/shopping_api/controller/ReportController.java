package com.victorgabdev.shopping_api.controller;

import com.victorgabdev.shopping_api.dto.ErrorResponse;
import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.dto.ShopReportDTO;
import com.victorgabdev.shopping_api.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Relatórios", description = "Busca filtrada e relatório de compras")
@Slf4j
@RestController
@RequestMapping("/shopping")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @Operation(summary = "Busca compras por filtros",
            description = "Todos os filtros são opcionais e inclusivos. Datas no formato AAAA-MM-DD")
    @ApiResponse(responseCode = "200", description = "Lista de compras (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Parâmetro inválido ou período invertido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/search")
    public List<ShopDTO> getShopByFilters(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) BigDecimal valorMinimo) {
        log.info("GET /shopping/search - dataInicio={}, dataFim={}, valorMinimo={}", dataInicio, dataFim, valorMinimo);
        return service.getShopByFilters(dataInicio, dataFim, valorMinimo);
    }

    @Operation(summary = "Relatório de compras de um período",
            description = "Quantidade, soma e média das compras. Datas inclusivas no formato AAAA-MM-DD")
    @ApiResponse(responseCode = "200", description = "Relatório (zerado se não houver compras)")
    @ApiResponse(responseCode = "400", description = "Data ausente ou inválida, ou período invertido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/report")
    public ShopReportDTO getReportByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        log.info("GET /shopping/report - dataInicio={}, dataFim={}", dataInicio, dataFim);
        return service.getReportByDate(dataInicio, dataFim);
    }
}
