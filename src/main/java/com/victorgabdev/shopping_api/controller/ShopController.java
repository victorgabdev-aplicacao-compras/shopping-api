package com.victorgabdev.shopping_api.controller;

import com.victorgabdev.shopping_api.dto.ErrorResponse;
import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Compras", description = "Cadastro e consulta de compras")
@Slf4j
@RestController
@RequestMapping("/shopping")
public class ShopController {

    private final ShopService service;

    public ShopController(ShopService service) {
        this.service = service;
    }

    @Operation(summary = "Lista todas as compras")
    @ApiResponse(responseCode = "200", description = "Lista de compras (pode ser vazia)")
    @GetMapping
    public List<ShopDTO> getAll() {
        log.info("GET /shopping - lista as compras");
        return service.getAll();
    }

    @Operation(summary = "Busca uma compra pelo id")
    @ApiResponse(responseCode = "200", description = "Compra encontrada")
    @ApiResponse(responseCode = "400", description = "Id inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Compra não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public ShopDTO findById(@PathVariable Long id) {
        log.info("GET /shopping/{} - busca por id", id);
        return service.findById(id);
    }

    @Operation(summary = "Lista as compras de um usuário")
    @ApiResponse(responseCode = "200", description = "Lista de compras (pode ser vazia)")
    @GetMapping("/user/{userIdentifier}")
    public List<ShopDTO> getByUser(@PathVariable String userIdentifier) {
        // O identificador do usuário é um dado pessoal e não vai para o log
        log.info("GET /shopping/user/{userIdentifier} - busca por usuário");
        return service.getByUser(userIdentifier);
    }

    @Operation(summary = "Lista as compras feitas em uma data", description = "Data no formato AAAA-MM-DD")
    @ApiResponse(responseCode = "200", description = "Lista de compras (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Data ausente ou inválida",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/date")
    public List<ShopDTO> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("GET /shopping/date - date={}", date);
        return service.getByDate(date);
    }

    @Operation(summary = "Lista as compras que contêm um produto")
    @ApiResponse(responseCode = "200", description = "Lista de compras (pode ser vazia)")
    @GetMapping("/product/{productIdentifier}")
    public List<ShopDTO> getByProduct(@PathVariable String productIdentifier) {
        log.info("GET /shopping/product/{} - busca por produto", sanitize(productIdentifier));
        return service.getByProduct(productIdentifier);
    }

    @Operation(summary = "Cadastra uma compra", description = "O total e a data são definidos pelo servidor")
    @ApiResponse(responseCode = "201", description = "Compra cadastrada")
    @ApiResponse(responseCode = "400", description = "Dados ausentes ou inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShopDTO save(@Valid @RequestBody ShopDTO dto) {
        log.info("POST /shopping - cadastro de compra");
        return service.save(dto);
    }

    /** Remove quebras de linha de valores vindos do cliente (evita log forjado). */
    private static String sanitize(String value) {
        return value.replaceAll("[\\r\\n]", "_");
    }
}
