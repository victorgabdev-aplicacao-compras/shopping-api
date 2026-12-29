package com.victorgabdev.shopping_api.dto;

import com.victorgabdev.shopping_api.model.Item;
import com.victorgabdev.shopping_api.model.Shop;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ShopDTOTest {

    @Test
    void convertsEntityToDtoAndBack() {
        Item item = new Item();
        item.setProductIdentifier("TV-001");
        item.setPrice(new BigDecimal("2499.90"));

        Shop shop = new Shop();
        shop.setId(1L);
        shop.setUserIdentifier("user-1");
        shop.setDate(LocalDateTime.of(2026, 12, 29, 17, 30));
        shop.setTotal(new BigDecimal("2499.90"));
        shop.setItems(List.of(item));

        ShopDTO dto = ShopDTO.convert(shop);

        assertEquals("TV-001", dto.getItems().getFirst().getProductIdentifier());
        assertEquals(1L, dto.getId());
        Shop converted = Shop.convert(dto);
        // o id é somente leitura: não volta do DTO para a entidade
        assertNull(converted.getId());
        assertEquals(shop.getUserIdentifier(), converted.getUserIdentifier());
        assertEquals(shop.getDate(), converted.getDate());
        assertEquals(shop.getTotal(), converted.getTotal());
        // items fica fora do equals de Shop, por isso é comparado à parte
        assertEquals(shop.getItems(), converted.getItems());
    }
}
