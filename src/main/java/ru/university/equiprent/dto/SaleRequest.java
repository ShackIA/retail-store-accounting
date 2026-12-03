package ru.university.equiprent.dto;
import java.util.List; import jakarta.validation.Valid; import jakarta.validation.constraints.*;
public record SaleRequest(@NotNull Long storeId,@NotNull Long cashierId,@NotEmpty List<@Valid SaleLineRequest> items) { public record SaleLineRequest(@NotNull Long productId,@Min(1) int quantity) {} }
