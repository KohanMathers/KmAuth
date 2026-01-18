package me.kmathers.kmauth.config;

import me.kmathers.kmauth.repository.GameSessionRepository;
import me.kmathers.kmauth.repository.TokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@EnableScheduling
public class ScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);

    private final TokenRepository tokenRepository;
    private final GameSessionRepository sessionRepository;

    public ScheduledTasks(TokenRepository tokenRepository,
                          GameSessionRepository sessionRepository) {
        this.tokenRepository = tokenRepository;
        this.sessionRepository = sessionRepository;
    }

    /**
     * Clean up expired tokens every hour.
     */
    @Scheduled(fixedRate = 3600000) // 1 hour
    @Transactional
    public void cleanupExpiredTokens() {
        log.debug("Running expired token cleanup");
        tokenRepository.deleteExpiredTokens(Instant.now());
    }

    /**
     * Clean up expired game sessions every minute.
     */
    @Scheduled(fixedRate = 60000) // 1 minute
    @Transactional
    public void cleanupExpiredSessions() {
        log.debug("Running expired session cleanup");
        sessionRepository.deleteExpiredSessions(Instant.now());
    }
}
