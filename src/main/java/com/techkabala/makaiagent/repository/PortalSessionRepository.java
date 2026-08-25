package com.techkabala.makaiagent.repository;

import com.techkabala.makaiagent.models.PortalSession;
import com.techkabala.makaiagent.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface PortalSessionRepository
        extends JpaRepository<PortalSession, Long> {

    Optional<PortalSession> findByUser(User user);

    void deleteByUser(User user);

    void deleteByExpiresAtLessThanEqual(Instant time);
}