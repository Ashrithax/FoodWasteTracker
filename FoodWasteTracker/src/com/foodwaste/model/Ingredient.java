package com.foodwaste.model;

public record Ingredient(int id, String name, String unit, double minStock, double totalStock) {
    @Override public String toString() { return name + " (" + unit + ")"; }
}
