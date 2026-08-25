package com.techkabala.makaiagent.controller;

import com.techkabala.makaiagent.dtos.*;
import com.techkabala.makaiagent.Service.InvoiceService;
import com.techkabala.makaiagent.models.User;
import com.techkabala.makaiagent.repository.UserRepository;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/student/fees")
@CrossOrigin(origins = "http://localhost:5173")
public class FeesController {

    private final InvoiceService invoiceService;
    private final UserRepository userRepository;

    public FeesController(InvoiceService invoiceService, UserRepository userRepository) {
        this.invoiceService = invoiceService;
        this.userRepository = userRepository;
    }


    @GetMapping("/period")
    public AcademicPeriodResponse getAcademicPeriod(
            @RequestParam String studentNumber
    ) throws Exception {

        User user = userRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new IllegalStateException("User not found "+studentNumber));
        return invoiceService.getMostRecentAcademicPeriod(user);

    }

    @GetMapping("/breakdown")
    public FeeBreakdownResponse getFeeBreakDown(
            @RequestParam String studentNumber
    ) throws Exception {

        User user = userRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new IllegalStateException("User not found "+studentNumber));
        return invoiceService.getFeeBreakdown(user);

    }

    @GetMapping("/financial-summary")
    public FinancialSummaryResponse getFinancialSummaryResponse(
            @RequestParam String studentNumber
    ) throws Exception {

        User user = userRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new IllegalStateException("User not found "+studentNumber));
        return invoiceService.getFinancialSummaryRecord(user);

    }
}
