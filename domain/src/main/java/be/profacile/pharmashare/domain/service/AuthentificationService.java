package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.security.CompteConnecte;

import java.util.UUID;
/** Contrat du socle déjà implémenté et testé ; les étudiants ne doivent pas le remplacer par des TODO. */
public interface AuthentificationService {
    CompteConnecte connecter(String email, String motDePasse);
    CompteConnecte identifier(UUID id);
}
