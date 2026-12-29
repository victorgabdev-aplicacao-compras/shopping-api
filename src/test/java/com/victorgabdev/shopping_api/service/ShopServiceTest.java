package com.victorgabdev.shopping_api.service;

import com.victorgabdev.shopping_api.dto.ItemDTO;
import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.exception.ShopNotFoundException;
import com.victorgabdev.shopping_api.model.Shop;
import com.victorgabdev.shopping_api.repository.ShopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopServiceTest {

    @Mock
    private ShopRepository shopRepository;

    @InjectMocks
    private ShopService shopService;

    @Test
    void getAllReturnsEveryShop() {
        when(shopRepository.findAll()).thenReturn(List.of(shop()));

        assertEquals("user-1", shopService.getAll().getFirst().getUserIdentifier());
    }

    @Test
    void findByIdReturnsShop() {
        when(shopRepository.findById(1L)).thenReturn(Optional.of(shop()));

        assertEquals(1L, shopService.findById(1L).getId());
    }

    @Test
    void findByIdThrowsWhenShopDoesNotExist() {
        when(shopRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ShopNotFoundException.class, () -> shopService.findById(99L));
    }

    @Test
    void saveCalculatesTotalAndSetsServerDate() {
        ShopDTO dto = new ShopDTO();
        dto.setUserIdentifier("user-1");
        dto.setTotal(BigDecimal.ONE);
        dto.setDate(LocalDateTime.of(2000, 1, 1, 0, 0));
        dto.setItems(List.of(item("10.50"), item("4.25")));
        when(shopRepository.save(any(Shop.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LocalDateTime before = LocalDateTime.now();

        ShopDTO saved = shopService.save(dto);

        assertEquals(new BigDecimal("14.75"), saved.getTotal());
        assertFalse(saved.getDate().isBefore(before));
        assertFalse(saved.getDate().isAfter(LocalDateTime.now()));
    }

    @Test
    void getByUserReturnsShopsOfUser() {
        when(shopRepository.findAllByUserIdentifier("user-1")).thenReturn(List.of(shop()));

        assertEquals(1, shopService.getByUser("user-1").size());
    }

    @Test
    void getByDateSearchesTheWholeDay() {
        when(shopRepository.findAllByDateGreaterThanEqualAndDateLessThan(
                LocalDateTime.of(2026, 12, 29, 0, 0), LocalDateTime.of(2026, 12, 30, 0, 0)))
                .thenReturn(List.of(shop()));

        assertEquals(1, shopService.getByDate(LocalDate.of(2026, 12, 29)).size());
    }

    @Test
    void getByProductReturnsShopsWithProduct() {
        when(shopRepository.findDistinctByItemsProductIdentifier("TV-001")).thenReturn(List.of(shop()));

        assertEquals(1L, shopService.getByProduct("TV-001").getFirst().getId());
    }

    private static Shop shop() {
        Shop shop = new Shop();
        shop.setId(1L);
        shop.setUserIdentifier("user-1");
        return shop;
    }

    private static ItemDTO item(String price) {
        ItemDTO item = new ItemDTO();
        item.setProductIdentifier("TV-001");
        item.setPrice(new BigDecimal(price));
        return item;
    }
}
