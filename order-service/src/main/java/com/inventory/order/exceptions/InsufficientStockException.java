package com.inventory.order.exceptions;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class InsufficientStockException extends RuntimeException {

    private final List<String> shortfalls;

    public InsufficientStockException(String message) {
        super(message);
        this.shortfalls = Collections.emptyList();
    }

    public InsufficientStockException(String message, List<String> shortfalls) {
        super(message);
        this.shortfalls = shortfalls != null ? List.copyOf(shortfalls) : Collections.emptyList();
    }

    public InsufficientStockException(String message, List<String> shortfalls, Throwable cause) {
        super(message, cause);
        this.shortfalls = shortfalls != null ? List.copyOf(shortfalls) : Collections.emptyList();
    }

    public List<String> getShortfalls() {
        return shortfalls;
    }
}
