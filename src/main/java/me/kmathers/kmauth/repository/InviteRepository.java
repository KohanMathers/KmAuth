package me.kmathers.kmauth.repository;

import me.kmathers.kmauth.model.Invite;
import me.kmathers.kmauth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InviteRepository extends JpaRepository<Invite, UUID> {

    Optional<Invite> findByCode(String code);

    List<Invite> findByCreatedBy(User createdBy);

    boolean existsByCode(String code);
}
