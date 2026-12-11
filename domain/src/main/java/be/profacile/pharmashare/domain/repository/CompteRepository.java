package be.profacile.pharmashare.domain.repository;

import be.profacile.pharmashare.domain.model.Compte;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompteRepository extends JpaRepository<Compte, UUID> {
    Optional<Compte> findByEmail(String email);
    boolean existsByEmail(String email);
}
