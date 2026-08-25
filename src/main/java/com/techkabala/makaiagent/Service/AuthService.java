package com.techkabala.makaiagent.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.techkabala.makaiagent.auth.AccessToken;
import com.techkabala.makaiagent.auth.LoginRequest;
import com.techkabala.makaiagent.auth.LoginResponse;
import com.techkabala.makaiagent.models.PortalSession;
import com.techkabala.makaiagent.models.User;
import com.techkabala.makaiagent.repository.PortalSessionRepository;
import com.techkabala.makaiagent.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {

    private final RestClient client;
    private final AESPasswordService aesPasswordService;
    private final TokenEncryptionService tokenEncryptionService;
    private final UserRepository userRepository;
    private final PortalSessionRepository portalSessionRepository;
    private final ObjectMapper objectMapper;

    public AuthService(
            RestClient.Builder builder,
            AESPasswordService aesPasswordService,
            TokenEncryptionService tokenEncryptionService,
            UserRepository userRepository,
            PortalSessionRepository portalSessionRepository,
            ObjectMapper objectMapper,
            @Value("${portal.base-url}") String baseUrl
    ) {
        this.client = builder
                .baseUrl(baseUrl)
                .build();

        this.aesPasswordService = aesPasswordService;
        this.tokenEncryptionService = tokenEncryptionService;
        this.userRepository = userRepository;
        this.portalSessionRepository = portalSessionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public LoginResponse login(
            String username,
            String password
    ) throws Exception {

        String encryptedPassword =
                aesPasswordService.encrypt(password);


        LoginRequest request =
                new LoginRequest(
                        username,
                        encryptedPassword
                );

        LoginResponse response = client
                .post()
                .uri("/student-portal/auth/login")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .body(request)
                .retrieve()
                .body(LoginResponse.class);

        if (response == null
                || response.accessToken() == null
                || response.accessToken().token() == null
                || response.accessToken().token().isBlank()) {

            throw new IllegalStateException(
                    "Makerere login did not return an access token"
            );
        }

        AccessToken accessToken =
                response.accessToken();

        String jwt =
                accessToken.token();

        JwtTimes jwtTimes =
                extractJwtTimes(jwt);

        Instant now =
                Instant.now();

        if (!jwtTimes.expiresAt().isAfter(now)) {
            throw new IllegalStateException(
                    "Makerere returned an already expired access token"
            );
        }

        User user =
                userRepository
                        .findByStudentNumber(username)
                        .orElseGet(() ->
                                userRepository.save(
                                        new User(username)
                                )
                        );

        PortalSession session =
                portalSessionRepository
                        .findByUser(user)
                        .orElseGet(() -> {
                            PortalSession newSession = new PortalSession();
                            newSession.setUser(user);
                            newSession.setCreatedAt(now);
                            return newSession;
                        });

        String encryptedToken =
                tokenEncryptionService.encrypt(jwt);

        session.setEncryptedAccessToken(encryptedToken);
        session.setTokenType(accessToken.tokenType());
        session.setIssuedAt(jwtTimes.issuedAt());
        session.setExpiresAt(jwtTimes.expiresAt());
        session.setUpdatedAt(now);

        portalSessionRepository.save(session);

        return response;
    }

    private JwtTimes extractJwtTimes(
            String jwt
    ) throws Exception {

        String[] parts =
                jwt.split("\\.");

        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Invalid JWT returned by Makerere"
            );
        }

        String payload =
                new String(
                        Base64.getUrlDecoder().decode(parts[1]),
                        StandardCharsets.UTF_8
                );

        JsonNode claims =
                objectMapper.readTree(payload);

        JsonNode issuedAtClaim =
                claims.get("iat");

        JsonNode expiresAtClaim =
                claims.get("exp");

        if (issuedAtClaim == null
                || expiresAtClaim == null
                || !issuedAtClaim.isNumber()
                || !expiresAtClaim.isNumber()) {

            throw new IllegalArgumentException(
                    "Makerere JWT does not contain valid iat and exp claims"
            );
        }

        Instant issuedAt =
                Instant.ofEpochSecond(
                        issuedAtClaim.asLong()
                );

        Instant expiresAt =
                Instant.ofEpochSecond(
                        expiresAtClaim.asLong()
                );

        return new JwtTimes(
                issuedAt,
                expiresAt
        );
    }

    private record JwtTimes(
            Instant issuedAt,
            Instant expiresAt
    ) {
    }
}