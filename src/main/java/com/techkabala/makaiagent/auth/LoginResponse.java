package com.techkabala.makaiagent.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginResponse(
        @JsonProperty("server")
        ServerResponse serverResponse,

        @JsonProperty("access_token")
        AccessToken accessToken
) {
}
