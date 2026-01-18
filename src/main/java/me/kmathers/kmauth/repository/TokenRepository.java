package me.kmathers.kmauth.repository;

import me.kmathers.kmauth.model.Token;
import me.kmathers.kmauth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TokenRepository extends JpaRepository<Token, UUID> {

    Optional<Token> findByAccessToken(String accessToken);

    Optional<Token> findByAccessTokenAndClientToken(String accessToken, String clientToken);

    @Modifying
    @Query("UPDATE Token t SET t.valid = false WHERE t.user = :user")
    void invalidateAllByUser(@Param("user") User user);

    @Modifying
    @Query("DELETE FROM Token t WHERE t.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") Instant now);

    @Modifying
    @Query("UPDATE Token t SET t.valid = false WHERE t.accessToken = :accessToken")
    void invalidateByAccessToken(@Param("accessToken") String accessToken);
}
