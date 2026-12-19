package com.foodwaste.dao;

public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) { super(message); }
}
