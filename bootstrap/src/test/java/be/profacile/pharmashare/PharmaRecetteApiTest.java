package be.profacile.pharmashare;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.security.MotsDePasse;
import be.profacile.pharmashare.domain.security.RoleCompte;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.*;
import java.util.UUID;

/** Aucun @Transactional de test : JWT réel, services, base migrée, commits et JSON sans OSIV. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:pharma-recette;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class PharmaRecetteApiTest extends JwtTestSupport {
    @Autowired MockMvc mvc;
    @Autowired CompteRepository comptes;
    @Autowired PharmacieRepository pharmacies;
    @Autowired MedicamentRepository medicaments;
    @Autowired LotRepository lots;
    @Autowired PartenaireRepository partenaires;
    @Autowired MotsDePasse motsDePasse;
    final ObjectMapper json = new ObjectMapper();
    final String password = UUID.randomUUID().toString();
    String admin, proprietaire, autre;
    long pharmacieId, autreId;
    final LocalDateTime publication = LocalDateTime.of(2026, 1, 2, 3, 4, 5);
    final String partenaireJson =
            "{\"nom\":\"Association"
                + " fictive\",\"type\":\"Association\",\"pays\":\"Belgique\",\"adresse\":\"Adresse"
                + " fictive\"}";
    final String medicamentJson =
            "{\"codeCnk\":\"0012345\",\"nom\":\"Medicament fictif\",\"principeActif\":\"Substance"
                + " fictive\"}";

    @BeforeEach
    void donnees() throws Exception {
        lots.deleteAll();
        comptes.deleteAll();
        pharmacies.deleteAll();
        medicaments.deleteAll();
        partenaires.deleteAll();
        String hash = motsDePasse.encoder(password);
        comptes.saveAndFlush(
                new Compte("admin-recette@example.invalid", hash, RoleCompte.ADMIN, null));
        pharmacieId = creerPharmacie("Fictive A", "pharmacie-a@example.invalid", hash);
        autreId = creerPharmacie("Fictive B", "pharmacie-b@example.invalid", hash);
        admin = login("admin-recette@example.invalid");
        proprietaire = login("pharmacie-a@example.invalid");
        autre = login("pharmacie-b@example.invalid");
    }

    long creerPharmacie(String nom, String email, String hash) {
        Pharmacie p = new Pharmacie();
        p.setNom(nom);
        p.setAdresse("Adresse fictive");
        p.setDateDernierePublication(publication);
        p = pharmacies.saveAndFlush(p);
        comptes.saveAndFlush(new Compte(email, hash, RoleCompte.PHARMACIE, p));
        return p.getId();
    }

    JsonNode execute(
            MockHttpServletRequestBuilder request, String payload, String token, int attendu)
            throws Exception {
        if (payload != null) request.contentType(MediaType.APPLICATION_JSON).content(payload);
        if (token != null) request.header("Authorization", token);
        var r = mvc.perform(request).andExpect(status().is(attendu)).andReturn().getResponse();
        return r.getContentAsString().isBlank()
                ? json.readTree("null")
                : json.readTree(r.getContentAsString());
    }

    String login(String email) throws Exception {
        return "Bearer "
                + execute(
                                post("/api/auth/login"),
                                "{\"email\":\"" + email + "\",\"motDePasse\":\"" + password + "\"}",
                                null,
                                200)
                        .get("accessToken")
                        .asString();
    }

    @Test
    void rechercheEtConsultationPubliquesSansGrapheJpa() throws Exception {
        assertEquals(2, execute(get("/api/pharmacies"), null, null, 200).size());
        assertEquals(
                1,
                execute(get("/api/pharmacies").param("nom", "  fictive a  "), null, null, 200)
                        .size());
        assertTrue(
                execute(get("/api/pharmacies").param("nom", "absente"), null, null, 200).isEmpty());
        var r = execute(get("/api/pharmacies/" + pharmacieId), null, null, 200);
        assertEquals("Fictive A", r.get("nom").asString());
        assertFalse(r.has("comptes"));
        assertFalse(r.has("lots"));
        assertFalse(r.has("motDePasseHash"));
    }

    @Test
    void patchProprietaireConserveChampsAbsentsEtPublication() throws Exception {
        var r =
                execute(
                        patch("/api/pharmacies/" + pharmacieId),
                        "{\"nom\":\"Nouveau nom\"}",
                        proprietaire,
                        200);
        assertEquals("Adresse fictive", r.get("adresse").asString());
        execute(patch("/api/pharmacies/" + pharmacieId), "{}", proprietaire, 200);
        execute(patch("/api/pharmacies/" + pharmacieId), "{\"adresse\":null}", proprietaire, 200);
        var stocke = pharmacies.findById(pharmacieId).orElseThrow();
        assertEquals("Nouveau nom", stocke.getNom());
        assertEquals("Adresse fictive", stocke.getAdresse());
        assertEquals(publication, stocke.getDateDernierePublication());
        execute(
                patch("/api/pharmacies/" + pharmacieId),
                "{\"adresse\":\"Adresse admin\"}",
                admin,
                200);
        assertEquals("Adresse admin", pharmacies.findById(pharmacieId).orElseThrow().getAdresse());
    }

    @Test
    void autrePharmacieEtAnonymeNePeuventPasModifier() throws Exception {
        execute(patch("/api/pharmacies/" + pharmacieId), "{\"nom\":\"Interdit\"}", null, 401);
        execute(patch("/api/pharmacies/" + pharmacieId), "{\"nom\":\"Interdit\"}", autre, 403);
        assertEquals("Fictive A", pharmacies.findById(pharmacieId).orElseThrow().getNom());
    }

    @Test
    void patchInvalideNeMutileRienEtRefuseChampsServeur() throws Exception {
        for (String body :
                new String[] {
                    "{\"nom\":\"Changement\",\"adresse\":\" \"}",
                    "{\"nom\":\"" + "x".repeat(256) + "\"}",
                    "{\"id\":999}",
                    "{\"dateDernierePublication\":\"2027-01-01T10:00:00\"}",
                    "{\"nom\":"
                }) execute(patch("/api/pharmacies/" + pharmacieId), body, proprietaire, 400);
        assertEquals("Fictive A", pharmacies.findById(pharmacieId).orElseThrow().getNom());
        assertEquals(
                publication,
                pharmacies.findById(pharmacieId).orElseThrow().getDateDernierePublication());
    }

    @Test
    void identifiantsEtFiltresInvalides() throws Exception {
        execute(get("/api/pharmacies/999999999"), null, null, 404);
        execute(get("/api/pharmacies/0"), null, null, 400);
        execute(get("/api/pharmacies/texte"), null, null, 400);
        execute(get("/api/pharmacies").param("nom", "x".repeat(256)), null, null, 400);
        execute(patch("/api/pharmacies/999999999"), "{}", admin, 404);
        execute(patch("/api/pharmacies/-1"), "{}", admin, 400);
        execute(
                patch("/api/partenaires/999999999/habilitation"),
                "{\"habilite\":true}",
                admin,
                404);
        execute(patch("/api/partenaires/-1/habilitation"), "{\"habilite\":true}", admin, 400);
        execute(get("/api/partenaires").param("habilite", "invalide"), null, admin, 400);
    }

    @Test
    void creationPartenaireHabilitationEtFiltreTernaire() throws Exception {
        long id = execute(post("/api/partenaires"), partenaireJson, admin, 201).get("id").asLong();
        assertFalse(partenaires.findById(id).orElseThrow().getHabilite());
        assertEquals(1, execute(get("/api/partenaires"), null, proprietaire, 200).size());
        assertEquals(
                1,
                execute(get("/api/partenaires").param("habilite", "false"), null, proprietaire, 200)
                        .size());
        assertTrue(
                execute(get("/api/partenaires").param("habilite", "true"), null, proprietaire, 200)
                        .isEmpty());
        execute(
                patch("/api/partenaires/" + id + "/habilitation"),
                "{\"habilite\":true}",
                admin,
                200);
        assertTrue(partenaires.findById(id).orElseThrow().getHabilite());
        assertEquals(
                1,
                execute(get("/api/partenaires").param("habilite", "true"), null, autre, 200)
                        .size());
        execute(
                patch("/api/partenaires/" + id + "/habilitation"),
                "{\"habilite\":false}",
                admin,
                200);
        assertFalse(partenaires.findById(id).orElseThrow().getHabilite());
    }

    @Test
    void partenairesExigentAuthentificationEtEcrituresAdmin() throws Exception {
        execute(get("/api/partenaires"), null, null, 401);
        execute(post("/api/partenaires"), partenaireJson, null, 401);
        execute(post("/api/partenaires"), partenaireJson, proprietaire, 403);
        long id = execute(post("/api/partenaires"), partenaireJson, admin, 201).get("id").asLong();
        execute(
                patch("/api/partenaires/" + id + "/habilitation"),
                "{\"habilite\":true}",
                null,
                401);
        execute(
                patch("/api/partenaires/" + id + "/habilitation"),
                "{\"habilite\":true}",
                proprietaire,
                403);
        assertFalse(partenaires.findById(id).orElseThrow().getHabilite());
    }

    @Test
    void habilitationAbsenteEstDifferenteDeFalseEtValidationSansEcriture() throws Exception {
        long id = execute(post("/api/partenaires"), partenaireJson, admin, 201).get("id").asLong();
        execute(
                patch("/api/partenaires/" + id + "/habilitation"),
                "{\"habilite\":true}",
                admin,
                200);
        for (String body :
                new String[] {
                    "{}", "{\"habilite\":null}", "{\"habilite\":true,\"nom\":\"Interdit\"}"
                }) execute(patch("/api/partenaires/" + id + "/habilitation"), body, admin, 400);
        assertTrue(partenaires.findById(id).orElseThrow().getHabilite());
        execute(post("/api/partenaires"), "{}", admin, 400);
        execute(
                post("/api/partenaires"),
                partenaireJson.replace("Association fictive", "x".repeat(256)),
                admin,
                400);
        execute(
                post("/api/partenaires"),
                partenaireJson.replace("\"nom\":", "\"habilite\":true,\"nom\":"),
                admin,
                400);
        assertEquals(1, partenaires.count());
    }

    @Test
    void recetteCompleteLoginProfilMedicamentLotEtPartenaire() throws Exception {
        execute(
                patch("/api/pharmacies/" + pharmacieId),
                "{\"adresse\":\"Adresse mise a jour\"}",
                proprietaire,
                200);
        long medicamentId =
                execute(post("/api/medicaments"), medicamentJson, admin, 201).get("id").asLong();
        execute(post("/api/medicaments"), medicamentJson, admin, 409);
        String lot =
                "{\"numeroLot\":\"FICTIF-1\",\"datePeremption\":\""
                        + LocalDate.now().plusMonths(6)
                        + "\",\"quantite\":2,\"prixNormal\":10,\"prixReduit\":5,\"medicamentId\":"
                        + medicamentId
                        + ",\"pharmacieId\":"
                        + pharmacieId
                        + "}";
        var cree = execute(post("/api/lots"), lot, proprietaire, 201);
        long lotId = cree.get("id").asLong();
        assertEquals("A_COMPLETER", cree.get("statut").asString());
        execute(get("/api/lots/" + lotId), null, proprietaire, 200);
        execute(get("/api/lots/" + lotId), null, autre, 403);
        execute(get("/api/pharmacies/" + pharmacieId + "/lots"), null, null, 401);
        execute(get("/api/pharmacies/" + pharmacieId + "/lots"), null, autre, 403);
        assertEquals(
                1,
                execute(get("/api/pharmacies/" + pharmacieId + "/lots"), null, admin, 200).size());
        long partenaireId =
                execute(post("/api/partenaires"), partenaireJson, admin, 201).get("id").asLong();
        execute(
                patch("/api/partenaires/" + partenaireId + "/habilitation"),
                "{\"habilite\":true}",
                admin,
                200);
        assertEquals(
                1,
                execute(get("/api/partenaires").param("habilite", "true"), null, proprietaire, 200)
                        .size());
        assertEquals(1, lots.count());
        assertEquals(1, medicaments.count());
        assertEquals(
                "Adresse mise a jour", pharmacies.findById(pharmacieId).orElseThrow().getAdresse());
    }
}
