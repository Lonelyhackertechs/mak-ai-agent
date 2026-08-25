package com.techkabala.makaiagent.controller;

import com.techkabala.makaiagent.Service.InvoiceService;
import com.techkabala.makaiagent.invoice.InvoiceResponse;
import com.techkabala.makaiagent.models.User;
import com.techkabala.makaiagent.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portal")
@CrossOrigin(origins = "http://localhost:5173")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final UserRepository userRepository;

    public InvoiceController(
            InvoiceService invoiceService,
            UserRepository userRepository
    ) {
        this.invoiceService = invoiceService;
        this.userRepository = userRepository;
    }

    @GetMapping("/invoices")
    public InvoiceResponse getInvoices(
            @RequestParam String studentNumber
    ) throws Exception {

        User user =
                userRepository
                        .findByStudentNumber(studentNumber)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "User not found"
                                )
                        );

        return invoiceService.getInvoices(user);
    }


}