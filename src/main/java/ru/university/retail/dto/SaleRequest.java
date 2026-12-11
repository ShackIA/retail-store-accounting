package ru.university.retail.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;

public record SaleRequest(@NotNull Long storeId, @NotEmpty List<@Valid Line> items) {
  public record Line(@NotNull Long productId, @Positive int quantity) {}
}
