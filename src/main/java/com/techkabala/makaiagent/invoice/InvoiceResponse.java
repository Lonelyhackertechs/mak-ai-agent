package com.techkabala.makaiagent.invoice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record InvoiceResponse(

        @JsonProperty("server")
        ServerResponse server,

        @JsonProperty("data")
        List<InvoiceAcademicRecord> data

) {

    public record ServerResponse(
            boolean status,
            String message
    ) {
    }
}
