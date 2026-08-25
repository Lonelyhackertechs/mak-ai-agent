package com.techkabala.makaiagent.invoice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record InvoiceItem(

        Long id,

        @JsonProperty("invoice_number")
        String invoiceNumber,

        @JsonProperty("invoice_amount")
        BigDecimal invoiceAmount,

        @JsonProperty("amount_paid")
        BigDecimal amountPaid,

        @JsonProperty("amount_due")
        BigDecimal amountDue,

        @JsonProperty("percentage_completion")
        int percentageCompletion,

        String currency,

        @JsonProperty("invoice_type_id")
        Long invoiceTypeId,

        @JsonProperty("invoice_type")
        String invoiceType,

        String description,

        @JsonProperty("invoice_status")
        String invoiceStatus,

        @JsonProperty("credit_note")
        long creditNote,

        @JsonProperty("debit_note")
        long debitNote,

        @JsonProperty("exempted_amount")
        long exemptedAmount,

        @JsonProperty("exempted_percentage")
        long exemptedPercentage,

        @JsonProperty("exemption_comments")
        String exemptionComments,

        @JsonProperty("de_allocated_amount")
        long deAllocatedAmount,

        @JsonProperty("de_allocation_comments")
        String deAllocationComments,

        @JsonProperty("due_date")
        String dueDate

) {
}