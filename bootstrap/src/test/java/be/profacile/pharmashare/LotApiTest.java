package be.profacile.pharmashare;

import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.*;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Vrais contrôleurs, login/JWT signé, services et base migrée ; aucune donnée réelle. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:pharma-lots;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class LotApiTest extends JwtTestSupport {
    @Autowired MockMvc mvc;
    @Autowired CompteRepository comptes;
    @Autowired PharmacieRepository pharmacies;
    @Autowired MedicamentRepository medicaments;
    @Autowired LotRepository lots;
    @Autowired MotsDePasse motsDePasse;
    final String password = UUID.randomUUID().toString();
    Long pharmacieId, medicamentId;
    String proprietaire, autre, admin;

    @BeforeEach void preparer() throws Exception {
        String hash = motsDePasse.encoder(password);
        var pharmacie = new Pharmacie(); pharmacie.setNom("Officine fictive"); pharmacie.setAdresse("Adresse fictive");
        pharmacie = pharmacies.saveAndFlush(pharmacie); pharmacieId = pharmacie.getId();
        var seconde = new Pharmacie(); seconde.setNom("Autre officine fictive"); seconde.setAdresse("Autre adresse fictive");
        seconde = pharmacies.saveAndFlush(seconde);
        var medicament = new Medicament(); medicament.setCodeCnk("0012345");
        medicament.setNom("Produit fictif"); medicament.setPrincipeActif("Substance fictive");
        medicamentId = medicaments.saveAndFlush(medicament).getId();
        comptes.saveAndFlush(new Compte("proprietaire@example.invalid", hash, RoleCompte.PHARMACIE, pharmacie));
        comptes.saveAndFlush(new Compte("autre@example.invalid", hash, RoleCompte.PHARMACIE, seconde));
        comptes.saveAndFlush(new Compte("admin-lots@example.invalid", hash, RoleCompte.ADMIN, null));
        proprietaire = login("proprietaire@example.invalid");
        autre = login("autre@example.invalid");
        admin = login("admin-lots@example.invalid");
    }

    String login(String email) throws Exception {
        var contenu = mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + password + "\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + new tools.jackson.databind.ObjectMapper().readTree(contenu).get("accessToken").asString();
    }

    String corps() {
        return "{\"numeroLot\":\"LOT-FICTIF\",\"datePeremption\":\"" + LocalDate.now().plusMonths(6)
            + "\",\"quantite\":5,\"prixNormal\":10,\"prixReduit\":8,\"medicamentId\":" + medicamentId + "}";
    }

    Long creer() throws Exception {
        var contenu = mvc.perform(post("/api/pharmacies/{id}/lots", pharmacieId)
            .header("Authorization", proprietaire).contentType("application/json").content(corps()))
            .andExpect(status().isCreated()).andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.statut").value("A_COMPLETER"))
            .andExpect(jsonPath("$.pharmacieId").value(pharmacieId.intValue()))
            .andReturn().getResponse().getContentAsString();
        return new tools.jackson.databind.ObjectMapper().readTree(contenu).get("id").asLong();
    }

    @Test void creationLectureEtListeAvecLeVraiProprietaire() throws Exception {
        Long id = creer();
        assertEquals(EtatLot.A_COMPLETER, lots.findById(id).orElseThrow().getStatut());
        mvc.perform(get("/api/lots/{id}", id).header("Authorization", proprietaire))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numeroLot").value("LOT-FICTIF"))
            .andExpect(jsonPath("$.medicamentId").value(medicamentId.intValue()));
        mvc.perform(get("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", proprietaire))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test void sansJwtToutesLesRoutesDeLotsRestentPrivees() throws Exception {
        mvc.perform(get("/api/lots/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/pharmacies/{id}/lots", pharmacieId)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/pharmacies/{id}/lots", pharmacieId).contentType("application/json").content(corps()))
            .andExpect(status().isUnauthorized());
        assertEquals(0, lots.count());
    }

    @Test void uneAutrePharmacieNePeutNiLireNiCreer() throws Exception {
        Long id = creer();
        mvc.perform(get("/api/lots/{id}", id).header("Authorization", autre)).andExpect(status().isForbidden());
        mvc.perform(get("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", autre))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", autre)
            .contentType("application/json").content(corps())).andExpect(status().isForbidden());
        assertEquals(1, lots.count());
    }

    @Test void adminPeutConsulterUneAutreOfficine() throws Exception {
        Long id = creer();
        mvc.perform(get("/api/lots/{id}", id).header("Authorization", admin)).andExpect(status().isOk());
        mvc.perform(get("/api/lots").param("pharmacieId", pharmacieId.toString()).header("Authorization", admin))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test void identiteEtStatutDuJsonNeSontPasAcceptes() throws Exception {
        for (String ajout : new String[]{",\"statut\":\"PROPOSE\"", ",\"id\":99", ",\"role\":\"ADMIN\""}) {
            String json = corps(); json = json.substring(0, json.length() - 1) + ajout + "}";
            mvc.perform(post("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", proprietaire)
                .contentType("application/json").content(json)).andExpect(status().isBadRequest());
        }
        assertEquals(0, lots.count());
    }

    @Test void saisieInvalideRetourne400SansSauvegarder() throws Exception {
        for (String json : new String[]{corps().replace("\"quantite\":5", "\"quantite\":0"),
                corps().replace("\"prixReduit\":8", "\"prixReduit\":11"), "{}", "{\"numeroLot\":"}) {
            mvc.perform(post("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", proprietaire)
                .contentType("application/json").content(json)).andExpect(status().isBadRequest());
        }
        assertEquals(0, lots.count());
    }

    @Test void referencesAbsentesRetournent404() throws Exception {
        mvc.perform(get("/api/lots/999999").header("Authorization", proprietaire)).andExpect(status().isNotFound());
        mvc.perform(post("/api/pharmacies/{id}/lots", pharmacieId).header("Authorization", proprietaire)
            .contentType("application/json").content(corps().replace("\"medicamentId\":" + medicamentId,
                "\"medicamentId\":999999"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/pharmacies/999999/lots").header("Authorization", admin)).andExpect(status().isNotFound());
        assertEquals(0, lots.count());
    }

    @Test void routesInitialesIdrissSontFiltreesEtMappees() throws Exception {
        String json = corps(); json = json.substring(0, json.length() - 1) + ",\"pharmacieId\":" + pharmacieId + "}";
        mvc.perform(post("/api/lots").header("Authorization", proprietaire).contentType("application/json").content(json))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("A_COMPLETER"));
        mvc.perform(get("/api/lots/pharmacie/{id}", pharmacieId).header("Authorization", proprietaire))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/lots").header("Authorization", proprietaire)).andExpect(status().isBadRequest());
    }
}
