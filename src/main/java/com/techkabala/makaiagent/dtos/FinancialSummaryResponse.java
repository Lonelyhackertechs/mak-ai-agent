package com.techkabala.makaiagent.dtos;


import java.math.BigDecimal;

public record FinancialSummaryResponse(
        String academicYear,
        String semester,

        BigDecimal totalAmount,
        BigDecimal totalPaid,
        BigDecimal totalDue,

        BigDecimal percentageCompletion,

        String currency
) {}
