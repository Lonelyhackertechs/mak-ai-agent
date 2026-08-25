package com.techkabala.makaiagent.Config;

import com.techkabala.makaiagent.invoice.InvoiceResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MakererePortalClient {

    private final RestClient client;

    public MakererePortalClient(
            RestClient.Builder builder,
            @Value("${portal.base-url}") String baseUrl
    ) {
        this.client = builder
                .baseUrl(baseUrl)
                .build();
    }

    public InvoiceResponse getInvoices(String accessToken) {

        return client
                .get()
                .uri("/student-portal/invoices")
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .header(
                        "Accept",
                        "application/json"
                )
                .retrieve()
                .body(InvoiceResponse.class);
    }
}