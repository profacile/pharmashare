package be.profacile.pharmashare.domain.repository;

import be.profacile.pharmashare.domain.model.Pharmacie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Intermédiaire entre le service et la base
public interface PharmacieRepository extends JpaRepository<Pharmacie, Long> {

    // Cherche les pharmacies
    List<Pharmacie> findByNomContainingIgnoreCase(String nom);
}
