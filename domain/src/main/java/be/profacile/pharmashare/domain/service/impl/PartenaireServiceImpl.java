package be.profacile.pharmashare.domain.service.impl;
import be.profacile.pharmashare.domain.exception.AccesInterditException;
import be.profacile.pharmashare.domain.exception.RessourceIntrouvableException;

import be.profacile.pharmashare.domain.model.Partenaire;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import be.profacile.pharmashare.domain.service.PartenaireService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** PHARMA-18 — Florent : compléter les étapes TODO sans changer le contrat. */
@Service
@Transactional(readOnly = true)
public class PartenaireServiceImpl implements PartenaireService {
    private final PartenaireRepository partenaires;

    public PartenaireServiceImpl(PartenaireRepository partenaires) {
        this.partenaires = partenaires;
    }

    @Override
    public List<Partenaire> rechercher(Boolean habilite, CompteConnecte compte) {
        if (compte == null) {
            throw new AccesInterditException("Compte non authentifié");
        }
        if (habilite == null) {
            return partenaires.findAll();
        }
        if (habilite) {
            return partenaires.findByHabiliteTrue();
        }
        return partenaires.findByHabiliteFalse();
    }

    @Override
    @Transactional
    public Partenaire creer(Partenaire donnees, CompteConnecte compte) {
        if (compte == null || !compte.estAdmin()) {
            throw new AccesInterditException("Seul un administrateur peut créer un partenaire");
        }
        if (donnees == null) {
            throw new IllegalArgumentException("Données du partenaire absentes");
        }
        exigerTexte(donnees.getNom(), "nom");
        exigerTexte(donnees.getType(), "type");
        exigerTexte(donnees.getPays(), "pays");
        exigerTexte(donnees.getAdresse(), "adresse");

        Partenaire partenaire = new Partenaire();
        partenaire.setNom(donnees.getNom());
        partenaire.setType(donnees.getType());
        partenaire.setPays(donnees.getPays());
        partenaire.setAdresse(donnees.getAdresse());
        partenaire.setHabilite(false);
        return partenaires.saveAndFlush(partenaire);
    }

    @Override
    @Transactional
    public Partenaire modifierHabilitation(Long id, boolean habilite, CompteConnecte compte) {
        if (compte == null || !compte.estAdmin()) {
            throw new AccesInterditException("Seul un administrateur peut modifier l'habilitation");
        }
        if (id == null) {
            throw new IllegalArgumentException("Identifiant du partenaire absent");
        }
        Partenaire partenaire = partenaires.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Partenaire introuvable : " + id));
        partenaire.setHabilite(habilite);
        return partenaires.saveAndFlush(partenaire);
    }

    private static void exigerTexte(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Le champ " + champ + " est obligatoire");
        }
    }
}