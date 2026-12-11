package ru.university.retail.dto;

public record TopProductDto(
    Long productId, String productTitle, long quantitySold, long totalRevenue) {}
