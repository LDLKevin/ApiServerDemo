package com.example.apiserver.primary.model;

import java.time.LocalDate;

public record Trip(Long id, String name, LocalDate startDate, LocalDate endDate, String region,
                   String mainCurrency, String homeCurrency, Long createdBy) {
}
