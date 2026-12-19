package com.foodwaste.model;

public record Supplier(int id, String name, String phone) {
    @Override public String toString() { return name; }
}
