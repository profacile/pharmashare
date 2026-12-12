package be.profacile.pharmashare;

import be.profacile.pharmashare.domain.exception.*;
import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import be.profacile.pharmashare.domain.service.*;
import be.profacile.pharmashare.rest.dto.request.*;
import be.profacile.pharmashare.rest.mapper.*;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

/** Prouve les parcours DTO -> mapper -> service -> vraie base -> mapper -> response. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:pharma-services;DB_CLOSE_DELAY=-1")
@Transactional
class ServicesPersistenceTest extends JwtTestSupport {
    @Autowired PharmacieService pharmacieService;
    @Autowired PartenaireService partenaireService;
    @Autowired InitialisationLocaleService initialisation;
    @Autowired AuthentificationService authentification;
    @Autowired PharmacieRepository pharmacies;
    @Autowired PartenaireRepository partenaires;
    @Autowired CompteRepository comptes;
    @Autowired PharmacieMapper pharmacieMapper;
    @Autowired PartenaireMapper partenaireMapper;
    @Autowired MotsDePasse motsDePasse;
    Pharmacie pharmacie;
    CompteConnecte proprietaire;
    final CompteConnecte admin = new CompteConnecte(UUID.randomUUID(), "admin-test@example.invalid", RoleCompte.ADMIN, null);

    @BeforeEach void donnees() {
        pharmacie = new Pharmacie();
        pharmacie.setNom("Officine initiale");
        pharmacie.setAdresse("Adresse initiale");
        pharmacie.setDateDernierePublication(LocalDateTime.of(2026, 1, 1, 9, 0));
        pharmacie = pharmacies.saveAndFlush(pharmacie);
        proprietaire = new CompteConnecte(UUID.randomUUID(), "officine@example.invalid", RoleCompte.PHARMACIE, pharmacie.getId());
    }

    @Test void patchMappePuisPersisteEtRetourneUneResponse() {
        var saisie = pharmacieMapper.toEntity(new ModificationPharmacieRequest(" Nouveau nom ", null));
        assertNull(saisie.getId());
        assertNull(saisie.getDateDernierePublication());
        var sauvegardee = pharmacieService.modifier(pharmacie.getId(), saisie, proprietaire);
        var response = pharmacieMapper.toResponse(sauvegardee);
        assertEquals(pharmacie.getId(), response.id());
        assertEquals("Nouveau nom", response.nom());
        assertEquals("Adresse initiale", response.adresse());
        assertEquals(pharmacie.getDateDernierePublication(), response.dateDernierePublication());
        assertEquals("Nouveau nom", pharmacies.findById(response.id()).orElseThrow().getNom());
    }

    @Test void champInvalideNeModifiePasLesAutresChampsDuPatch() {
        var saisie = pharmacieMapper.toEntity(new ModificationPharmacieRequest("Nom à ne pas enregistrer", "   "));
        assertThrows(IllegalArgumentException.class, () -> pharmacieService.modifier(pharmacie.getId(), saisie, proprietaire));
        assertEquals("Officine initiale", pharmacie.getNom());
        assertEquals("Adresse initiale", pharmacie.getAdresse());
    }

    @Test void unAutreProprietaireNeModifieRien() {
        var autre = new CompteConnecte(UUID.randomUUID(), "autre@example.invalid", RoleCompte.PHARMACIE, pharmacie.getId() + 1);
        var saisie = pharmacieMapper.toEntity(new ModificationPharmacieRequest("Intrusion", null));
        assertThrows(AccesInterditException.class, () -> pharmacieService.modifier(pharmacie.getId(), saisie, autre));
        assertEquals("Officine initiale", pharmacie.getNom());
    }

    @Test void adminModifieLeProfilSansModifierLaPublication() {
        var saisie = pharmacieMapper.toEntity(new ModificationPharmacieRequest(null, " Nouvelle adresse "));
        var resultat = pharmacieService.modifier(pharmacie.getId(), saisie, admin);
        assertEquals("Nouvelle adresse", resultat.getAdresse());
        assertEquals(LocalDateTime.of(2026, 1, 1, 9, 0), resultat.getDateDernierePublication());
    }

    @Test void consultationEtRecherchePubliquesFiltrentLeNom() {
        assertEquals(pharmacie.getId(), pharmacieService.consulter(pharmacie.getId()).getId());
        assertEquals(1, pharmacieService.rechercher("  INITIALE  ").size());
        assertEquals(1, pharmacieService.rechercher(null).size());
        assertTrue(pharmacieService.rechercher("inexistant").isEmpty());
    }

    @Test void pharmacieAbsenteEtIdentifiantInvalideSontDistincts() {
        assertThrows(IllegalArgumentException.class, () -> pharmacieService.consulter(0L));
        assertThrows(RessourceIntrouvableException.class, () -> pharmacieService.consulter(Long.MAX_VALUE));
    }

    Partenaire creerPartenaire() {
        var request = new CreationPartenaireRequest(" Partenaire fictif ", "Association", "BE", "Adresse fictive");
        return partenaireService.creer(partenaireMapper.toEntity(request), admin);
    }

    @Test void creationPartenaireRetourneLaResponseDeLEntiteSauvegardee() {
        var partenaire = creerPartenaire();
        var response = partenaireMapper.toResponse(partenaire);
        assertNotNull(response.id());
        assertEquals("Partenaire fictif", response.nom());
        assertEquals("Association", response.type());
        assertEquals("BE", response.pays());
        assertEquals("Adresse fictive", response.adresse());
        assertEquals(Boolean.FALSE, response.habilite());
        assertFalse(partenaires.findById(response.id()).orElseThrow().getHabilite());
    }

    @Test void filtresHabilitesEtNonHabilitesExecutentLesRequetesRepository() {
        var a = creerPartenaire();
        var b = creerPartenaire();
        partenaireService.modifierHabilitation(a.getId(), true, admin);
        assertEquals(2, partenaireService.rechercher(null, proprietaire).size());
        assertEquals(a.getId(), partenaireService.rechercher(true, proprietaire).getFirst().getId());
        assertEquals(b.getId(), partenaireService.rechercher(false, proprietaire).getFirst().getId());
        partenaireService.modifierHabilitation(a.getId(), false, admin);
        assertTrue(partenaireService.rechercher(true, proprietaire).isEmpty());
        assertEquals(2, partenaireService.rechercher(false, proprietaire).size());
    }

    @Test void creationPartenaireReserveeAdminEtLectureAuthentifiee() {
        var saisie = partenaireMapper.toEntity(new CreationPartenaireRequest("Fictif", "Association", "BE", "Adresse"));
        assertThrows(AccesInterditException.class, () -> partenaireService.creer(saisie, proprietaire));
        assertThrows(AccesInterditException.class, () -> partenaireService.rechercher(null, null));
        assertEquals(0, partenaires.count());
    }

    @Test void habilitationInconnueRetourneIntrouvable() {
        assertThrows(RessourceIntrouvableException.class, () -> partenaireService.modifierHabilitation(Long.MAX_VALUE, true, admin));
    }

    @Test void creationPartenaireInvalideNePersistePas() {
        var saisie = partenaireMapper.toEntity(new CreationPartenaireRequest("Fictif", "Association", "   ", "Adresse"));
        assertThrows(IllegalArgumentException.class, () -> partenaireService.creer(saisie, admin));
        assertEquals(0, partenaires.count());
    }

    @Test void initialisationLocaleEstIdempotenteEtConserveLesMotsDePasse() {
        String password = UUID.randomUUID().toString();
        initialisation.initialiser(password, password, password);
        assertEquals(3, comptes.count());
        assertEquals(3, pharmacies.count()); // La pharmacie de cette fixture + les deux officines de démonstration.
        var compte = comptes.findByEmail("admin@example.invalid").orElseThrow();
        String hash = compte.getMotDePasseHash();
        assertTrue(motsDePasse.correspond(password, hash));
        initialisation.initialiser("non utilise", "non utilise", "non utilise");
        assertEquals(3, comptes.count());
        assertEquals(hash, comptes.findByEmail("admin@example.invalid").orElseThrow().getMotDePasseHash());
        assertEquals(RoleCompte.ADMIN, authentification.connecter(" ADMIN@example.invalid ", password).role());
    }
}
