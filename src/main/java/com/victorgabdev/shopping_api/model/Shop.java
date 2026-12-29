package com.victorgabdev.shopping_api.model;

import com.victorgabdev.shopping_api.dto.ShopDTO;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Entity
@Table(name = "shop")
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_identifier", nullable = false, length = 100)
    private String userIdentifier;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    // Fora do toString/equals: o log e a comparação da compra não dependem dos itens
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "item", joinColumns = @JoinColumn(name = "shop_id"))
    private List<Item> items = new ArrayList<>();

    public static Shop convert(ShopDTO dto) {
        Shop shop = new Shop();
        shop.setUserIdentifier(dto.getUserIdentifier());
        shop.setDate(dto.getDate());
        shop.setTotal(dto.getTotal());
        shop.setItems(dto.getItems().stream()
                .map(Item::convert)
                .collect(Collectors.toCollection(ArrayList::new)));
        return shop;
    }
}
