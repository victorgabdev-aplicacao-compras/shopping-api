package com.victorgabdev.shopping_api.repository;

import com.victorgabdev.shopping_api.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopRepository extends JpaRepository<Shop, Long> {
}
