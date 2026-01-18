package me.kmathers.kmauth.repository;

import me.kmathers.kmauth.model.Player;
import me.kmathers.kmauth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlayerRepository extends JpaRepository<Player, UUID> {

    Optional<Player> findByName(String name);

    Optional<Player> findByNameIgnoreCase(String name);

    List<Player> findByUser(User user);

    @Query("SELECT p FROM Player p WHERE LOWER(p.name) IN :names")
    List<Player> findByNameInIgnoreCase(@Param("names") List<String> names);

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);
}
