package ru.university.equiprent.dto;
import jakarta.validation.constraints.Min; import jakarta.validation.constraints.NotNull;
public record InventoryRequest(@NotNull Long storeId,@NotNull Long productId,@Min(0) int quantity) {}
