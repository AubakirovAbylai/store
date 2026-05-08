package com.opencode.store.web;

import java.time.LocalDate;

public record SaleDaySummary(
        LocalDate soldOn,
        int salesCount,
        int totalAmount
) {
}
