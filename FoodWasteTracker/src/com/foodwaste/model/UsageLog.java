package com.foodwaste.model;

import java.time.LocalDateTime;

public record UsageLog(long id, String ingredient, String unit, double qty, String reason,
                       double value, LocalDateTime createdAt) { }
