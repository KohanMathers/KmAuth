package me.kmathers.kmauth.repository;

import me.kmathers.kmauth.model.GameSession;
import me.kmathers.kmauth.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, UUID> {

    Optional<GameSession> findByServerIdAndPlayer(String serverId, Player player);

    Optional<GameSession> findByServerIdAndPlayerAndVerifiedFalse(String serverId, Player player);

    @Modifying
    @Query("DELETE FROM GameSession gs WHERE gs.expiresAt < :now")
    void deleteExpiredSessions(@Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM GameSession gs WHERE gs.player = :player")
    void deleteByPlayer(@Param("player") Player player);
}
