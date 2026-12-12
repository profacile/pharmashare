package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.exception.RessourceIntrouvableException;
import be.profacile.pharmashare.domain.model.EtatLot;
import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.domain.repository.LotRepository;
import be.profacile.pharmashare.domain.repository.MedicamentRepository;
import be.profacile.pharmashare.domain.repository.PharmacieRepository;
import be.profacile.pharmashare.domain.security.AutorisationPharmacie;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.LotService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** PHARMA-17 : création et consultation privées des lots, selon le contrat UML. */
@Service
@Transactional(readOnly = true)
public class LotServiceImpl implements LotService {
    private final LotRepository lots;
    private final PharmacieRepository pharmacies;
    private final MedicamentRepository medicaments;
    private final AutorisationPharmacie autorisation;

    public LotServiceImpl(
            LotRepository lots,
            PharmacieRepository pharmacies,
            MedicamentRepository medicaments,
            AutorisationPharmacie autorisation) {
        this.lots = lots;
        this.pharmacies = pharmacies;
        this.medicaments = medicaments;
        this.autorisation = autorisation;
    }

    @Override
    @Transactional
    public Lot creer(Long pharmacieId, Long medicamentId, Lot donnees, CompteConnecte compte) {
        // L'acteur est authentifié par le socle ; le JSON ne lui donne aucun droit.
        autorisation.verifier(compte, pharmacieId);
        identifiantValide(pharmacieId);
        identifiantValide(medicamentId);
        valider(donnees);
        var pharmacie =
                pharmacies
                        .findById(pharmacieId)
                        .orElseThrow(
                                () -> new RessourceIntrouvableException("Pharmacie introuvable"));
        var medicament =
                medicaments
                        .findById(medicamentId)
                        .orElseThrow(
                                () -> new RessourceIntrouvableException("Médicament introuvable"));

        // Nouvelle entité : ne jamais accepter id, propriétaire ou état venant du client.
        var lot = new Lot();
        lot.setNumeroLot(donnees.getNumeroLot().strip());
        lot.setDatePeremption(donnees.getDatePeremption());
        lot.setQuantite(donnees.getQuantite());
        lot.setPrixNormal(donnees.getPrixNormal());
        lot.setPrixReduit(donnees.getPrixReduit());
        lot.setMedicament(medicament);
        lot.setPharmacie(pharmacie);
        lot.setStatut(EtatLot.A_COMPLETER);
        return lots.saveAndFlush(lot);
    }

    @Override
    public List<Lot> rechercherParPharmacie(Long pharmacieId, CompteConnecte compte) {
        autorisation.verifier(compte, pharmacieId);
        identifiantValide(pharmacieId);
        if (!pharmacies.existsById(pharmacieId)) {
            throw new RessourceIntrouvableException("Pharmacie introuvable");
        }
        return lots.findByPharmacieId(pharmacieId);
    }

    @Override
    public Lot consulter(Long id, CompteConnecte compte) {
        identifiantValide(id);
        var lot =
                lots.findById(id)
                        .orElseThrow(() -> new RessourceIntrouvableException("Lot introuvable"));
        autorisation.verifier(compte, lot.getPharmacie().getId());
        return lot;
    }

    private static void identifiantValide(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Identifiant positif requis");
    }

    private static void valider(Lot d) {
        if (d == null
                || d.getNumeroLot() == null
                || d.getNumeroLot().isBlank()
                || d.getNumeroLot().length() > 255
                || d.getDatePeremption() == null
                || d.getQuantite() == null
                || d.getQuantite() <= 0
                || d.getPrixNormal() == null
                || d.getPrixNormal().signum() < 0) {
            throw new IllegalArgumentException("Données du lot invalides");
        }
        if (d.getPrixReduit() != null
                && (d.getPrixReduit().signum() < 0
                        || d.getPrixReduit().compareTo(d.getPrixNormal()) > 0)) {
            throw new IllegalArgumentException("Prix réduit invalide");
        }
        verifierPrecision(d.getPrixNormal());
        if (d.getPrixReduit() != null) verifierPrecision(d.getPrixReduit());
        // A_COMPLETER est un brouillon ; aucun seuil de péremption n'est inventé ici.
    }

    private static void verifierPrecision(BigDecimal prix) {
        if (prix.scale() > 2 || prix.precision() - prix.scale() > 36) {
            throw new IllegalArgumentException(
                    "Prix incompatible avec la précision SQL (36 chiffres, 2 décimales)");
        }
    }
}
