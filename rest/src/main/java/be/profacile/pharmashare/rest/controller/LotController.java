package be.profacile.pharmashare.rest.controller;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.LotService;
import be.profacile.pharmashare.rest.dto.request.*;
import be.profacile.pharmashare.rest.dto.response.LotResponse;
import be.profacile.pharmashare.rest.mapper.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class LotController {
    private final LotService service;
    private final LotMapper mapper;
    private final CreationLotMapper creation;
    public LotController(LotService service, LotMapper mapper, CreationLotMapper creation) {
        this.service = service; this.mapper = mapper; this.creation = creation;
    }

    @PostMapping("/lots")
    public ResponseEntity<LotResponse> creer(@RequestBody LotRequest request,
            @AuthenticationPrincipal CompteConnecte compte) {
        var lot = service.creer(request.pharmacieId(), request.medicamentId(), mapper.toEntity(request), compte);
        return ResponseEntity.created(URI.create("/api/lots/" + lot.getId())).body(mapper.toResponse(lot));
    }

    @PostMapping("/pharmacies/{pharmacieId}/lots")
    public ResponseEntity<LotResponse> creerPourPharmacie(@PathVariable Long pharmacieId,
            @RequestBody CreationLotRequest request, @AuthenticationPrincipal CompteConnecte compte) {
        var lot = service.creer(pharmacieId, request.medicamentId(), creation.toEntity(request), compte);
        return ResponseEntity.created(URI.create("/api/lots/" + lot.getId())).body(mapper.toResponse(lot));
    }

    @GetMapping("/lots/{id}")
    public LotResponse consulter(@PathVariable Long id, @AuthenticationPrincipal CompteConnecte compte) {
        return mapper.toResponse(service.consulter(id, compte));
    }

    @GetMapping({"/lots/pharmacie/{pharmacieId}", "/pharmacies/{pharmacieId}/lots"})
    public List<LotResponse> rechercher(@PathVariable Long pharmacieId,
            @AuthenticationPrincipal CompteConnecte compte) {
        return service.rechercherParPharmacie(pharmacieId, compte).stream().map(mapper::toResponse).toList();
    }

    /** Pas de liste globale des lots de toutes les officines. */
    @GetMapping("/lots")
    public List<LotResponse> rechercherAvecFiltre(@RequestParam Long pharmacieId,
            @AuthenticationPrincipal CompteConnecte compte) {
        return rechercher(pharmacieId, compte);
    }
}
