package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.model.*;
import be.profacile.pharmashare.domain.repository.*;
import be.profacile.pharmashare.domain.exception.*;
import be.profacile.pharmashare.domain.service.impl.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static be.profacile.pharmashare.domain.support.ExerciceFixtures.*;

class LotServiceTest {
    final LotRepository lots = mock(LotRepository.class);
    final PharmacieRepository pharmacies = mock(PharmacieRepository.class);
    final MedicamentRepository medicaments = mock(MedicamentRepository.class);
    final LotService service = new LotServiceImpl(lots, pharmacies, medicaments, new AutorisationPharmacieImpl());

    @Test void creationInterditePourUneAutrePharmacie() {
        assertThrows(AccesInterditException.class, () -> service.creer(20L, 20L, lot(), officine(10)));
        verifyNoInteractions(lots, pharmacies, medicaments);
    }

    @Test void nouvelleEntiteSansIdentiteNiStatutClient() {
        var pharmacie = pharmacie();
        var medicament = medicament();
        when(pharmacies.findById(10L)).thenReturn(Optional.of(pharmacie));
        when(medicaments.findById(20L)).thenReturn(Optional.of(medicament));
        echo(lots);
        var saisie = id(lot(), 99);
        saisie.setStatut(EtatLot.PROPOSE);
        saisie.setPharmacie(id(new Pharmacie(), 999));
        var resultat = service.creer(10L, 20L, saisie, adminCompte());
        assertNotSame(saisie, resultat);
        assertNull(resultat.getId());
        assertEquals(EtatLot.A_COMPLETER, resultat.getStatut());
        assertSame(pharmacie, resultat.getPharmacie());
        assertSame(medicament, resultat.getMedicament());
        verify(lots).saveAndFlush(resultat);
    }

    @Test void medicamentAbsentRefuseSansSauvegarde() {
        when(pharmacies.findById(10L)).thenReturn(Optional.of(pharmacie()));
        assertThrows(RessourceIntrouvableException.class, () -> service.creer(10L, 20L, lot(), officine(10)));
        sansEcriture(lots);
    }

    @Test void pharmacieAbsenteRefuseSansSauvegarde() {
        assertThrows(RessourceIntrouvableException.class, () -> service.creer(10L, 20L, lot(), officine(10)));
        sansEcriture(lots);
    }

    @Test void quantiteNullePrixNegatifsEtNumeroVideSontRefuses() {
        var quantiteNulle = lot(); quantiteNulle.setQuantite(null);
        var prixNegatif = lot(); prixNegatif.setPrixNormal(new java.math.BigDecimal("-1"));
        var reductionNegative = lot(); reductionNegative.setPrixReduit(new java.math.BigDecimal("-1"));
        var numeroVide = lot(); numeroVide.setNumeroLot("  ");
        for (var invalide : List.of(quantiteNulle, prixNegatif, reductionNegative, numeroVide)) {
            assertThrows(IllegalArgumentException.class, () -> service.creer(10L, 20L, invalide, officine(10)));
        }
        verifyNoInteractions(lots, pharmacies, medicaments);
    }

    @Test void lotAbsentRetourneIntrouvable() {
        assertThrows(RessourceIntrouvableException.class, () -> service.consulter(123L, officine(10)));
    }

    @Test void precisionSqlIncompatibleRefuseeAvantTouteEcriture() {
        for (String valeur : List.of("0.001", "1E+37")) {
            var saisie = lot();
            saisie.setPrixNormal(new java.math.BigDecimal(valeur));
            saisie.setPrixReduit(null);
            assertThrows(IllegalArgumentException.class, () -> service.creer(10L, 20L, saisie, officine(10)));
        }
        verifyNoInteractions(lots, pharmacies, medicaments);
    }

    @Test void consultationReserveeAuProprietaireOuAdmin() {
        var lot = lot(); lot.setPharmacie(pharmacie());
        when(lots.findById(1L)).thenReturn(Optional.of(lot));
        assertSame(lot, service.consulter(1L, officine(10)));
        assertSame(lot, service.consulter(1L, adminCompte()));
        assertThrows(AccesInterditException.class, () -> service.consulter(1L, officine(20)));
        sansEcriture(lots);
    }

    @Test void listeVidePourUnePharmacieExistante() {
        when(pharmacies.existsById(10L)).thenReturn(true);
        when(lots.findByPharmacieId(10L)).thenReturn(List.of());
        assertTrue(service.rechercherParPharmacie(10L, officine(10)).isEmpty());
        verify(lots).findByPharmacieId(10L);
    }

    @Test void listePharmacieAbsenteRetourneIntrouvable() {
        assertThrows(RessourceIntrouvableException.class, () -> service.rechercherParPharmacie(99L, adminCompte()));
        verifyNoInteractions(lots);
    }
}
