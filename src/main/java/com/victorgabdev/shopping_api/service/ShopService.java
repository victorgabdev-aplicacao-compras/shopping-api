package com.victorgabdev.shopping_api.service;

import com.victorgabdev.shopping_api.dto.ItemDTO;
import com.victorgabdev.shopping_api.dto.ShopDTO;
import com.victorgabdev.shopping_api.exception.ShopNotFoundException;
import com.victorgabdev.shopping_api.model.Shop;
import com.victorgabdev.shopping_api.repository.ShopRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ShopService {

    private final ShopRepository shopRepository;

    public ShopService(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    @Transactional(readOnly = true)
    public List<ShopDTO> getAll() {
        List<ShopDTO> shops = toDTOs(shopRepository.findAll());
        log.debug("Compras encontradas: quantidade={}", shops.size());
        return shops;
    }

    @Transactional(readOnly = true)
    public ShopDTO findById(Long id) {
        ShopDTO shop = shopRepository.findById(id)
                .map(ShopDTO::convert)
                .orElseThrow(() -> new ShopNotFoundException(id));
        log.debug("Compra encontrada: id={}", id);
        return shop;
    }

    @Transactional
    public ShopDTO save(ShopDTO dto) {
        Shop shop = Shop.convert(dto);
        // Total e data são definidos pelo servidor: o que vier do cliente é ignorado
        shop.setTotal(dto.getItems().stream()
                .map(ItemDTO::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        shop.setDate(LocalDateTime.now());
        Shop saved = shopRepository.save(shop);
        log.info("Compra cadastrada: id={}, itens={}", saved.getId(), saved.getItems().size());
        return ShopDTO.convert(saved);
    }

    @Transactional(readOnly = true)
    public List<ShopDTO> getByUser(String userIdentifier) {
        List<ShopDTO> shops = toDTOs(shopRepository.findAllByUserIdentifier(userIdentifier));
        log.debug("Compras encontradas por usuário: quantidade={}", shops.size());
        return shops;
    }

    @Transactional(readOnly = true)
    public List<ShopDTO> getByDate(LocalDate date) {
        List<ShopDTO> shops = toDTOs(shopRepository.findAllByDateGreaterThanEqualAndDateLessThan(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay()));
        log.debug("Compras encontradas na data {}: quantidade={}", date, shops.size());
        return shops;
    }

    @Transactional(readOnly = true)
    public List<ShopDTO> getByProduct(String productIdentifier) {
        List<ShopDTO> shops = toDTOs(shopRepository.findDistinctByItemsProductIdentifier(productIdentifier));
        log.debug("Compras encontradas por produto: quantidade={}", shops.size());
        return shops;
    }

    private List<ShopDTO> toDTOs(List<Shop> shops) {
        return shops.stream().map(ShopDTO::convert).toList();
    }
}
