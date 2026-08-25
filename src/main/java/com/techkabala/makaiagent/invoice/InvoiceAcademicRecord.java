package com.techkabala.makaiagent.invoice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record InvoiceAcademicRecord(

        @JsonProperty("metadata_academic_year_id")
        String metadataAcademicYearId,

        @JsonProperty("metadata_semester_id")
        String metadataSemesterId,

        @JsonProperty("student_id")
        String studentId,

        @JsonProperty("student_programme_id")
        String studentProgrammeId,

        @JsonProperty("academic_year_id")
        String academicYearId,

        @JsonProperty("academic_year")
        String academicYear,

        @JsonProperty("semester_id")
        String semesterId,

        @JsonProperty("semester")
        String semester,

        @JsonProperty("study_year_id")
        String studyYearId,

        @JsonProperty("programme_study_years")
        String programmeStudyYears,

        @JsonProperty("enrollment_status")
        String enrollmentStatus,

        @JsonProperty("is_enrolled")
        boolean enrolled,

        @JsonProperty("tuition_invoices")
        List<InvoiceItem> tuitionInvoices,

        @JsonProperty("functional_fees_invoices")
        List<InvoiceItem> functionalFeesInvoices,

        @JsonProperty("other_fees_invoices")
        List<InvoiceItem> otherFeesInvoices,

        @JsonProperty("billing_category_invoices")
        List<InvoiceItem> billingCategoryInvoices,

        @JsonProperty("manual_invoices")
        List<InvoiceItem> manualInvoices

) {
}
