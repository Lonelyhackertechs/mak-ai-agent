package com.techkabala.makaiagent.Service;

import com.techkabala.makaiagent.models.PortalSession;
import com.techkabala.makaiagent.models.User;
import com.techkabala.makaiagent.repository.PortalSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class PortalSessionService {

    private final PortalSessionRepository portalSessionRepository;
    private final TokenEncryptionService tokenEncryptionService;

    public PortalSessionService(
            PortalSessionRepository portalSessionRepository,
            TokenEncryptionService tokenEncryptionService
    ) {
        this.portalSessionRepository = portalSessionRepository;
        this.tokenEncryptionService = tokenEncryptionService;
    }

    @Transactional
    public String getValidAccessToken(User user)
            throws Exception {

        PortalSession session =
                portalSessionRepository
                        .findByUser(user)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "No Makerere portal session found"
                                )
                        );

        Instant now = Instant.now();

        if (!session.getExpiresAt().isAfter(now)) {

            portalSessionRepository.delete(session);

            throw new IllegalStateException(
                    "Makerere portal session has expired"
            );
        }

        return tokenEncryptionService.decrypt(
                session.getEncryptedAccessToken()
        );
    }
}