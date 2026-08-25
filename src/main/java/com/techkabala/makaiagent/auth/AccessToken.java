package com.techkabala.makaiagent.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccessToken(

        @JsonProperty("token_type")
        String tokenType,

        String token
) {
}
