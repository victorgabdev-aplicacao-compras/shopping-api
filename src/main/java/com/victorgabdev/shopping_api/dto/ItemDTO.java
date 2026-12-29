package com.victorgabdev.shopping_api.dto;

import com.victorgabdev.shopping_api.model.Item;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Item de uma compra")
public class ItemDTO {

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Código que identifica o produto", example = "TV-001")
    private String productIdentifier;

    @NotNull
    @Positive
    @Digits(integer = 8, fraction = 2)
    @Schema(description = "Preço do produto na compra", example = "2499.90")
    private BigDecimal price;

    public static ItemDTO convert(Item item) {
        ItemDTO dto = new ItemDTO();
        dto.setProductIdentifier(item.getProductIdentifier());
        dto.setPrice(item.getPrice());
        return dto;
    }
}
