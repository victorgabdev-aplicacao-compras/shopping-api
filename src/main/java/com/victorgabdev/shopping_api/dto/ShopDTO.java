package com.victorgabdev.shopping_api.dto;

import com.victorgabdev.shopping_api.model.Shop;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Schema(description = "Dados de uma compra")
public class ShopDTO {

    @Schema(description = "Identificador gerado pelo servidor", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Código que identifica o usuário", example = "123.456.789-00")
    private String userIdentifier;

    @Schema(description = "Data e hora da compra, definida pelo servidor", accessMode = Schema.AccessMode.READ_ONLY,
            example = "2026-12-29T17:30:00")
    private LocalDateTime date;

    @Schema(description = "Soma dos preços dos itens, calculada pelo servidor", accessMode = Schema.AccessMode.READ_ONLY,
            example = "2499.90")
    private BigDecimal total;

    @Valid
    @NotEmpty
    @Schema(description = "Itens da compra")
    private List<@NotNull ItemDTO> items;

    public static ShopDTO convert(Shop shop) {
        ShopDTO dto = new ShopDTO();
        dto.setId(shop.getId());
        dto.setUserIdentifier(shop.getUserIdentifier());
        dto.setDate(shop.getDate());
        dto.setTotal(shop.getTotal());
        dto.setItems(shop.getItems().stream()
                .map(ItemDTO::convert)
                .collect(Collectors.toCollection(ArrayList::new)));
        return dto;
    }
}
