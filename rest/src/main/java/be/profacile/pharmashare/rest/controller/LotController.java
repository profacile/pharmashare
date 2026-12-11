package be.profacile.pharmashare.rest.controller;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.LotService;
import be.profacile.pharmashare.rest.dto.request.CreationLotRequest;
import be.profacile.pharmashare.rest.dto.request.LotRequest;
import be.profacile.pharmashare.rest.dto.response.LotResponse;
import be.profacile.pharmashare.rest.mapper.LotMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LotController {
    private final LotService service;
    private final LotMapper mapper;
    public LotController(LotService service, LotMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping("/lots")
    public ResponseEntity<LotResponse> creer(@Valid @RequestBody LotRequest request,
            @AuthenticationPrincipal CompteConnecte compte) {
        var lot = service.creer(request.pharmacieId(), request.medicamentId(), mapper.toEntity(request), compte);
        return ResponseEntity.created(URI.create("/api/lots/" + lot.getId())).body(mapper.toResponse(lot));
    }

    @PostMapping("/pharmacies/{pharmacieId}/lots")
    public ResponseEntity<LotResponse> creerPourPharmacie(@PathVariable Long pharmacieId,
            @Valid @RequestBody CreationLotRequest request, @AuthenticationPrincipal CompteConnecte compte) {
        var lot = service.creer(pharmacieId, request.medicamentId(), mapper.toEntity(request), compte);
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
