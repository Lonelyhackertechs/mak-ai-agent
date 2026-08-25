package com.techkabala.makaiagent.Service;

import com.techkabala.makaiagent.Config.MakererePortalClient;
import com.techkabala.makaiagent.dtos.AcademicPeriodResponse;
import com.techkabala.makaiagent.dtos.FeeBreakdownResponse;
import com.techkabala.makaiagent.dtos.FinancialSummaryResponse;
import com.techkabala.makaiagent.invoice.InvoiceAcademicRecord;
import com.techkabala.makaiagent.invoice.InvoiceItem;
import com.techkabala.makaiagent.invoice.InvoiceResponse;
import com.techkabala.makaiagent.models.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class InvoiceService {

    private final PortalSessionService portalSessionService;
    private final MakererePortalClient makererePortalClient;

    public InvoiceService(
            PortalSessionService portalSessionService,
            MakererePortalClient makererePortalClient
    ) {
        this.portalSessionService = portalSessionService;
        this.makererePortalClient = makererePortalClient;
    }

    public InvoiceResponse getInvoices(User user)
            throws Exception {

        String accessToken =
                portalSessionService.getValidAccessToken(user);

        return makererePortalClient.getInvoices(
                accessToken
        );
    }

    public AcademicPeriodResponse getMostRecentAcademicPeriod(User user) throws Exception {
        InvoiceResponse response = getInvoices(user);

        List<InvoiceAcademicRecord> records = response.data();

        if (records == null || records.isEmpty()) {
            throw new IllegalStateException("No invoice records found");
        }

    // 4. Find the most recent academic year and semester
    InvoiceAcademicRecord latest =
            records.stream()
                    .max(
                            Comparator
                                    .comparing((InvoiceAcademicRecord
                                            record) ->
                                                    getAcademicYearStart(
                                                            record.academicYear()
                                                    )
                                    ).thenComparing(
                                            record -> Integer.parseInt(
                                                    record.semesterId()
                                            )
                                    )

                    )
                    .orElseThrow();

        List<InvoiceItem> functional =
                latest.functionalFeesInvoices();

        List<InvoiceItem> tuition =
                latest.tuitionInvoices();

        return new AcademicPeriodResponse(
                latest.academicYear(),
                latest.semester(),
                latest.programmeStudyYears(),
                latest.enrollmentStatus(),
                latest.enrolled()
        );

    }

    public FinancialSummaryResponse getFinancialSummaryRecord(User user) throws Exception {

        InvoiceResponse response = getInvoices(user);

        AcademicPeriodResponse academicPeriodResponse = getMostRecentAcademicPeriod(user);

        InvoiceAcademicRecord records = getMostRecentRecord(response.data());

        List<InvoiceItem> invoices = getAllInvoices(records);

        BigDecimal totalAmount = invoices.stream()
                .map(InvoiceItem::invoiceAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = invoices.stream()
                .map(InvoiceItem::amountPaid)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDue = invoices.stream()
                .map(InvoiceItem::amountDue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        BigDecimal percentageCompletion =
                calculatePercentage(totalPaid, totalAmount);

        String currency = invoices.stream()
                .map(InvoiceItem::currency)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("UGX");

        return new FinancialSummaryResponse(
                academicPeriodResponse.academicYear(),
                academicPeriodResponse.semester(),
                totalAmount,
                totalPaid,
                totalDue,
                percentageCompletion,
                currency
        );

    }

    private BigDecimal calculatePercentage(
            BigDecimal paid,
            BigDecimal total) {

        if (total == null ||
                total.compareTo(BigDecimal.ZERO) == 0) {

            return BigDecimal.ZERO;
        }

        return paid
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        total,
                        2,
                        java.math.RoundingMode.HALF_UP
                );
    }


    private InvoiceAcademicRecord getMostRecentRecord(
            List<InvoiceAcademicRecord> records) {

        if (records == null || records.isEmpty()) {
            throw new IllegalStateException(
                    "No academic invoice records found"
            );
        }

        return records.stream()
                .max(
                        Comparator
                                .comparing(
                                        InvoiceAcademicRecord::academicYear
                                )
                                .thenComparing(
                                        InvoiceAcademicRecord::semesterId
                                )
                )
                .orElseThrow();
    }

    private List<InvoiceItem> getAllInvoices(
            InvoiceAcademicRecord record) {

        return java.util.stream.Stream.of(
                        record.tuitionInvoices(),
                        record.functionalFeesInvoices(),
                        record.otherFeesInvoices(),
                        record.billingCategoryInvoices(),
                        record.manualInvoices()
                )
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .toList();
    }

    private int getAcademicYearStart(String academicYear) {
        return Integer.parseInt(
                academicYear.substring(0, 4)
        );
    }


    private FeeBreakdownResponse.Fee calculateFee(
            List<InvoiceItem> invoices) {

        if (invoices == null || invoices.isEmpty()) {

            return new FeeBreakdownResponse.Fee(
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }
        BigDecimal amount = invoices.stream()
                .map(InvoiceItem::invoiceAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal paid = invoices.stream()
                .map(InvoiceItem::amountPaid)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal due = invoices.stream()
                .map(InvoiceItem::amountDue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal percentage =
                calculatePercentage(paid, amount);

        return new FeeBreakdownResponse.Fee(
                amount,
                paid,
                due,
                percentage
        );
    }

    public FeeBreakdownResponse getFeeBreakdown(User user) throws Exception {

        InvoiceResponse response = getInvoices(user);

        InvoiceAcademicRecord latest =
                getMostRecentRecord(response.data());

        FeeBreakdownResponse.Fee tuition =
                calculateFee(latest.tuitionInvoices());

        FeeBreakdownResponse.Fee functional =
                calculateFee(latest.functionalFeesInvoices());

        return new FeeBreakdownResponse(
                latest.academicYear(),
                latest.semester(),
                tuition,
                functional,
                "UGX"
        );
    }


}

