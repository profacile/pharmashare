package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.exception.AccesInterditException;
import be.profacile.pharmashare.domain.exception.RessourceIntrouvableException;
import be.profacile.pharmashare.domain.model.Partenaire;
import be.profacile.pharmashare.domain.repository.PartenaireRepository;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.PartenaireService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PartenaireServiceImpl implements PartenaireService {
    private final PartenaireRepository partenaires;

    public PartenaireServiceImpl(PartenaireRepository partenaires) {
        this.partenaires = partenaires;
    }

    @Override
    public List<Partenaire> rechercher(Boolean habilite, CompteConnecte compte) {
        if (compte == null) throw new AccesInterditException("Compte connecté requis");
        if (habilite == null) return partenaires.findAll();
        return habilite ? partenaires.findByHabiliteTrue() : partenaires.findByHabilite(false);
    }

    @Override
    @Transactional
    public Partenaire creer(Partenaire donnees, CompteConnecte compte) {
        verifierAdmin(compte);
        if (donnees == null) throw new IllegalArgumentException("Partenaire requis");
        String nom = texteRequis(donnees.getNom());
        String type = texteRequis(donnees.getType());
        String pays = texteRequis(donnees.getPays());
        String adresse = texteRequis(donnees.getAdresse());
        Partenaire partenaire = new Partenaire();
        partenaire.setNom(nom);
        partenaire.setType(type);
        partenaire.setPays(pays);
        partenaire.setAdresse(adresse);
        partenaire.setHabilite(false);
        return partenaires.saveAndFlush(partenaire);
    }

    @Override
    @Transactional
    public Partenaire modifierHabilitation(Long id, boolean habilite, CompteConnecte compte) {
        verifierAdmin(compte);
        if (id == null || id <= 0) throw new IllegalArgumentException("Identifiant positif requis");
        Partenaire partenaire = partenaires.findById(id)
            .orElseThrow(() -> new RessourceIntrouvableException("Partenaire introuvable"));
        partenaire.setHabilite(habilite);
        return partenaires.saveAndFlush(partenaire);
    }

    private static void verifierAdmin(CompteConnecte compte) {
        if (compte == null || !compte.estAdmin()) throw new AccesInterditException("Administrateur requis");
    }

    private static String texteRequis(String valeur) {
        if (valeur == null || valeur.isBlank() || valeur.length() > 255) {
            throw new IllegalArgumentException("Champ obligatoire, maximum 255 caractères");
        }
        return valeur.strip();
    }
}
