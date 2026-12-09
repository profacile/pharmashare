
package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.domain.model.Pharmacie;
import be.profacile.pharmashare.domain.repository.LotRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LotService {

    private final LotRepository lotRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public LotService(LotRepository lotRepository) {
        this.lotRepository = lotRepository;
    }

    public List<Lot> obtenirTousLesLots() {
        return lotRepository.findAll();
    }

    public Lot obtenirLotParId(Long id) {
        return lotRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Lot introuvable avec l'identifiant : " + id
                    )
                );
    }

    public List<Lot> obtenirLotsParPharmacie(Long pharmacieId) {
        return lotRepository.findByPharmacieId(pharmacieId);
    }

    @Transactional
    public Lot enregistrerLot(Lot lot) {
        return lotRepository.save(lot);
    }

    @Transactional
    public Lot creerLot(
            Lot lot,
            Long medicamentId,
            Long pharmacieId) {

        Medicament medicament =
                entityManager.find(Medicament.class, medicamentId);

        if (medicament == null) {
            throw new IllegalArgumentException(
                    "Médicament introuvable : " + medicamentId);
        }

        Pharmacie pharmacie =
                entityManager.find(Pharmacie.class, pharmacieId);

        if (pharmacie == null) {
            throw new IllegalArgumentException(
                    "Pharmacie introuvable : " + pharmacieId);
        }

        lot.setMedicament(medicament);
        lot.setPharmacie(pharmacie);

        return lotRepository.save(lot);
    }

    @Transactional
    public void supprimerLot(Long id) {
        Lot lot = obtenirLotParId(id);
        lotRepository.delete(lot);
    }


@Transactional
public Lot modifierLot(
        Long id,
        Lot donnees,
        Long medicamentId,
        Long pharmacieId) {

    Lot lotExistant = obtenirLotParId(id);

    Medicament medicament =
            entityManager.find(Medicament.class, medicamentId);

    if (medicament == null) {
        throw new IllegalArgumentException(
                "Médicament introuvable : " + medicamentId);
    }

    Pharmacie pharmacie =
            entityManager.find(Pharmacie.class, pharmacieId);

    if (pharmacie == null) {
        throw new IllegalArgumentException(
                "Pharmacie introuvable : " + pharmacieId);
    }

    lotExistant.setNumeroLot(donnees.getNumeroLot());
    lotExistant.setDatePeremption(donnees.getDatePeremption());
    lotExistant.setQuantite(donnees.getQuantite());
    lotExistant.setPrixNormal(donnees.getPrixNormal());
    lotExistant.setPrixReduit(donnees.getPrixReduit());
    lotExistant.setStatut(donnees.getStatut());
    lotExistant.setMedicament(medicament);
    lotExistant.setPharmacie(pharmacie);

    return lotRepository.save(lotExistant);
}

}
