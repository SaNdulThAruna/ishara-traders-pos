package com.isharatraders.pos.customer.credit.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CustomerCreditStatementEntryResponse(

        OffsetDateTime transactionDate,

        String transactionType,

        String referenceNumber,

        String description,

        BigDecimal debitAmount,

        BigDecimal creditAmount,

        BigDecimal runningBalance

) {
}
