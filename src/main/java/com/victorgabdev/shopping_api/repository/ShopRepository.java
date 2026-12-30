package com.victorgabdev.shopping_api.repository;

import com.victorgabdev.shopping_api.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ShopRepository extends JpaRepository<Shop, Long>, ReportRepository {

    List<Shop> findAllByUserIdentifier(String userIdentifier);

    List<Shop> findAllByTotalGreaterThan(BigDecimal total);

    List<Shop> findAllByDateGreaterThanEqual(LocalDateTime date);

    List<Shop> findAllByDateGreaterThanEqualAndDateLessThan(LocalDateTime start, LocalDateTime end);

    List<Shop> findDistinctByItemsProductIdentifier(String productIdentifier);
}
