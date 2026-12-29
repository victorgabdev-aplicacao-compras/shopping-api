package com.victorgabdev.shopping_api.exception;

public class ShopNotFoundException extends RuntimeException {
    public ShopNotFoundException(Long id) {
        super("Compra não encontrada: " + id);
    }
}
