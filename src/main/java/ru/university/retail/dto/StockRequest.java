package ru.university.retail.dto;

import jakarta.validation.constraints.*;

public record StockRequest(@NotNull Long storeId, @NotNull Long productId, @Min(0) int quantity) {}
