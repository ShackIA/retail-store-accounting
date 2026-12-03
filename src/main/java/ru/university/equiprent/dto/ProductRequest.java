package ru.university.equiprent.dto;
import java.math.BigDecimal; import java.time.LocalDate; import jakarta.validation.constraints.*;
public record ProductRequest(@NotBlank String title,@NotNull Long categoryId,@NotNull Long supplierId,@NotNull @DecimalMin("0.01") BigDecimal price,@Min(0) int stockQuantity,LocalDate lastRestockedAt) {}
