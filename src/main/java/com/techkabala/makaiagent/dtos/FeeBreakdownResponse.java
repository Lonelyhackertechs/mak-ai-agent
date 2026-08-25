package com.techkabala.makaiagent.dtos;

import java.math.BigDecimal;

public record FeeBreakdownResponse(
        String academicYear,
        String semester,

        Fee tuition,
        Fee functionalFees,

        String currency
) {

    public record Fee(
            BigDecimal amount,
            BigDecimal paid,
            BigDecimal due,
            BigDecimal percentageCompletion
    ) {}
}
