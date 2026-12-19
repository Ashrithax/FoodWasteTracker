package com.foodwaste.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Batch(int id, int ingredientId, String ingredientName, String unit, String supplierName,
                    double qtyRemaining, double unitCost, LocalDate expiryDate) {
    public long daysLeft() { return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate); }
}
