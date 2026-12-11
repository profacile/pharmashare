package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.exception.AccesInterditException;
import be.profacile.pharmashare.domain.exception.ConflitMetierException;
import be.profacile.pharmashare.domain.exception.RessourceIntrouvableException;
import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.domain.repository.MedicamentRepository;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.MedicamentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MedicamentServiceImpl implements MedicamentService {
    private final MedicamentRepository medicaments;

    public MedicamentServiceImpl(MedicamentRepository medicaments) {
        this.medicaments = medicaments;
    }

    @Override
    public List<Medicament> rechercher(String codeCnk) {
        if (codeCnk == null || codeCnk.isBlank()) return medicaments.findAll();
        verifierCnk(codeCnk);
        return medicaments.findByCodeCnk(codeCnk).map(List::of).orElse(List.of());
    }

    @Override
    public Medicament consulter(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Identifiant positif requis");
        return medicaments.findById(id)
            .orElseThrow(() -> new RessourceIntrouvableException("Médicament introuvable"));
    }

    @Override
    @Transactional
    public Medicament creer(Medicament donnees, CompteConnecte compte) {
        if (compte == null || !compte.estAdmin()) throw new AccesInterditException("Administrateur requis");
        if (donnees == null) throw new IllegalArgumentException("Médicament requis");
        verifierCnk(donnees.getCodeCnk());
        String nom = texteRequis(donnees.getNom());
        String principeActif = texteRequis(donnees.getPrincipeActif());
        if (medicaments.findByCodeCnk(donnees.getCodeCnk()).isPresent()) {
            throw new ConflitMetierException("Ce code CNK existe déjà");
        }
        Medicament medicament = new Medicament();
        medicament.setCodeCnk(donnees.getCodeCnk());
        medicament.setNom(nom);
        medicament.setPrincipeActif(principeActif);
        // La contrainte SQL unique couvre également les créations concurrentes.
        return medicaments.saveAndFlush(medicament);
    }

    private static void verifierCnk(String codeCnk) {
        if (codeCnk == null || !codeCnk.matches("[0-9]{7}")) {
            throw new IllegalArgumentException("Le CNK contient exactement 7 chiffres");
        }
    }

    private static String texteRequis(String valeur) {
        if (valeur == null || valeur.isBlank() || valeur.length() > 255) {
            throw new IllegalArgumentException("Champ obligatoire, maximum 255 caractères");
        }
        return valeur.strip();
    }
}
