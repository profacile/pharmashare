
package be.profacile.pharmashare.rest.controller;

import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.domain.model.EtatLot;
import be.profacile.pharmashare.domain.service.LotService;
import be.profacile.pharmashare.rest.dto.request.LotRequest;
import be.profacile.pharmashare.rest.dto.response.LotResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lots")
public class LotController {

    private final LotService lotService;

    public LotController(LotService lotService) {
        this.lotService = lotService;
    }

    // Récupérer tous les lots
    @GetMapping
    public List<LotResponse> obtenirTousLesLots() {
        return lotService.obtenirTousLesLots()
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

   // Récupérer un lot par son identifiant
@GetMapping("/{id}")
public ResponseEntity<?> obtenirLotParId(@PathVariable Long id) {
    try {
        Lot lot = lotService.obtenirLotParId(id);

        return ResponseEntity.ok(convertirEnResponse(lot));

    } catch (IllegalArgumentException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }
}

    // Récupérer les lots d'une pharmacie
    @GetMapping("/pharmacie/{pharmacieId}")
    public List<LotResponse> obtenirLotsParPharmacie(
            @PathVariable Long pharmacieId) {

        return lotService.obtenirLotsParPharmacie(pharmacieId)
                .stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    
// Créer un nouveau lot
@PostMapping
public ResponseEntity<?> creerLot(@RequestBody LotRequest request) {
    try {
        Lot lot = new Lot();

        lot.setNumeroLot(request.numeroLot());
        lot.setDatePeremption(request.datePeremption());
        lot.setQuantite(request.quantite());
        lot.setPrixNormal(request.prixNormal());
        lot.setPrixReduit(request.prixReduit());
        lot.setStatut(EtatLot.valueOf(request.statut()));

        Lot nouveauLot = lotService.creerLot(
                lot,
                request.medicamentId(),
                request.pharmacieId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertirEnResponse(nouveauLot));

    } catch (IllegalArgumentException e) {
        return ResponseEntity
                .badRequest()
                .body(e.getMessage());
    }
}


    // Convertir une entité Lot en LotResponse
    private LotResponse convertirEnResponse(Lot lot) {
        return new LotResponse(
                lot.getId(),
                lot.getNumeroLot(),
                lot.getDatePeremption(),
                lot.getQuantite(),
                lot.getPrixNormal(),
                lot.getPrixReduit(),
                lot.getStatut().name(),
                lot.getMedicament().getId(),
                lot.getPharmacie().getId()
        );
    }

    // Supprimer un lot
@DeleteMapping("/{id}")
public ResponseEntity<?> supprimerLot(@PathVariable Long id) {
    try {
        lotService.supprimerLot(id);

        return ResponseEntity.noContent().build();

    } catch (IllegalArgumentException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }
}


    
// Modifier un lot existant
@PutMapping("/{id}")
public ResponseEntity<?> modifierLot(
        @PathVariable Long id,
        @RequestBody LotRequest request) {

    try {
        Lot donnees = new Lot();

        donnees.setNumeroLot(request.numeroLot());
        donnees.setDatePeremption(request.datePeremption());
        donnees.setQuantite(request.quantite());
        donnees.setPrixNormal(request.prixNormal());
        donnees.setPrixReduit(request.prixReduit());
        donnees.setStatut(EtatLot.valueOf(request.statut()));

        Lot lotModifie = lotService.modifierLot(
                id,
                donnees,
                request.medicamentId(),
                request.pharmacieId()
        );

        return ResponseEntity.ok(convertirEnResponse(lotModifie));

    } catch (IllegalArgumentException e) {
        return ResponseEntity
                .badRequest()
                .body(e.getMessage());
    }
}


}
