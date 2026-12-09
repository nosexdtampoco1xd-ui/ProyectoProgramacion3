package com.inventario.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(String producto, int stockActual, int solicitado) {
        super(String.format("Stock insuficiente para el producto '%s'. Stock disponible: %d, solicitado: %d",
                producto, stockActual, solicitado));
    }
}
