package ru.university.retail.dto;

import java.math.BigDecimal;

public record AbcAnalysisDto(
    Long productId, String productTitle, BigDecimal totalRevenue, String abcClass) {}
