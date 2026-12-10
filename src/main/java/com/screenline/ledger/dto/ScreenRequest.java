package com.screenline.ledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ScreenRequest(
        @NotBlank String name,
        @NotNull @PositiveOrZero BigDecimal amount,
        @NotBlank String currency) {
}
