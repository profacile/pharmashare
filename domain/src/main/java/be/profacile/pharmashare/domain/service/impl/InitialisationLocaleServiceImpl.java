package be.profacile.pharmashare.domain.service.impl;

import be.profacile.pharmashare.domain.model.Compte;
import be.profacile.pharmashare.domain.model.Pharmacie;
import be.profacile.pharmashare.domain.repository.CompteRepository;
import be.profacile.pharmashare.domain.repository.PharmacieRepository;
import be.profacile.pharmashare.domain.security.MotsDePasse;
import be.profacile.pharmashare.domain.security.RoleCompte;
import be.profacile.pharmashare.domain.service.InitialisationLocaleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;

@Service
public class InitialisationLocaleServiceImpl implements InitialisationLocaleService {
    private final CompteRepository comptes;
    private final PharmacieRepository pharmacies;
    private final MotsDePasse motsDePasse;

    public InitialisationLocaleServiceImpl(CompteRepository comptes, PharmacieRepository pharmacies, MotsDePasse motsDePasse) {
        this.comptes = comptes;
        this.pharmacies = pharmacies;
        this.motsDePasse = motsDePasse;
    }

    @Override
    @Transactional
    public void initialiser(String admin, String pharmacie1, String pharmacie2) {
        creerSiAbsent("admin@example.invalid", admin, null);
        creerSiAbsent("pharmacie1@example.invalid", pharmacie1, "Pharmacie fictive A");
        creerSiAbsent("pharmacie2@example.invalid", pharmacie2, "Pharmacie fictive B");
    }

    private void creerSiAbsent(String email, String password, String nomPharmacie) {
        if (comptes.existsByEmail(email)) return;
        if (password == null || password.length() < 16 || password.length() > 72
                || !StandardCharsets.US_ASCII.newEncoder().canEncode(password)) {
            throw new IllegalArgumentException("Le mot de passe local doit contenir 16 à 72 caractères ASCII");
        }
        Pharmacie pharmacie = null;
        if (nomPharmacie != null) {
            pharmacie = new Pharmacie();
            pharmacie.setNom(nomPharmacie);
            pharmacie.setAdresse("Adresse fictive de démonstration");
            pharmacie = pharmacies.saveAndFlush(pharmacie);
        }
        comptes.save(new Compte(email, motsDePasse.encoder(password),
            pharmacie == null ? RoleCompte.ADMIN : RoleCompte.PHARMACIE, pharmacie));
    }
}
