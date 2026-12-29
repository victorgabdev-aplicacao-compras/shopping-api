package com.victorgabdev.shopping_api.model;

import com.victorgabdev.shopping_api.dto.ItemDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Embeddable
public class Item {

    @Column(name = "product_identifier", nullable = false, length = 100)
    private String productIdentifier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public static Item convert(ItemDTO dto) {
        Item item = new Item();
        item.setProductIdentifier(dto.getProductIdentifier());
        item.setPrice(dto.getPrice());
        return item;
    }
}
