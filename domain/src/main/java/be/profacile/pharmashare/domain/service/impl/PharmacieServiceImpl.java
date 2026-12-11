package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.exception.RessourceIntrouvableException;
import be.profacile.pharmashare.domain.model.Pharmacie;
import be.profacile.pharmashare.domain.repository.PharmacieRepository;
import be.profacile.pharmashare.domain.security.AutorisationPharmacie;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.PharmacieService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PharmacieServiceImpl implements PharmacieService {
    private final PharmacieRepository pharmacies;
    private final AutorisationPharmacie autorisation;

    public PharmacieServiceImpl(PharmacieRepository pharmacies, AutorisationPharmacie autorisation) {
        this.pharmacies = pharmacies;
        this.autorisation = autorisation;
    }

    @Override
    public List<Pharmacie> rechercher(String nom) {
        if (nom == null || nom.isBlank()) return pharmacies.findAll();
        if (nom.length() > 255) throw new IllegalArgumentException("Filtre nom trop long");
        return pharmacies.findByNomContainingIgnoreCase(nom.strip());
    }

    @Override
    public Pharmacie consulter(Long id) {
        verifierId(id);
        return pharmacies.findById(id)
            .orElseThrow(() -> new RessourceIntrouvableException("Pharmacie introuvable"));
    }

    @Override
    @Transactional
    public Pharmacie modifier(Long id, Pharmacie donnees, CompteConnecte compte) {
        autorisation.verifier(compte, id);
        verifierId(id);
        if (donnees == null) throw new IllegalArgumentException("Modifications requises");
        // Valider l'ensemble du PATCH avant de modifier une entité persistante.
        String nom = champFourni(donnees.getNom());
        String adresse = champFourni(donnees.getAdresse());
        Pharmacie pharmacie = consulter(id);
        if (nom != null) pharmacie.setNom(nom);
        if (adresse != null) pharmacie.setAdresse(adresse);
        // Ni l'identifiant ni la date de publication ne viennent de la saisie.
        return pharmacies.saveAndFlush(pharmacie);
    }

    private static String champFourni(String valeur) {
        if (valeur == null) return null;
        if (valeur.isBlank() || valeur.length() > 255) throw new IllegalArgumentException("Champ vide ou trop long");
        return valeur.strip();
    }

    private static void verifierId(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Identifiant positif requis");
    }
}
