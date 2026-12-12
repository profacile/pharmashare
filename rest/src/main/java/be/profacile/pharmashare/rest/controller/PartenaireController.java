package be.profacile.pharmashare.rest.controller;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.PartenaireService;
import be.profacile.pharmashare.rest.dto.request.CreationPartenaireRequest;
import be.profacile.pharmashare.rest.dto.request.ModificationHabilitationRequest;
import be.profacile.pharmashare.rest.dto.response.PartenaireResponse;
import be.profacile.pharmashare.rest.mapper.PartenaireMapper;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/partenaires")
public class PartenaireController {
    private final PartenaireService service;
    private final PartenaireMapper mapper;

    public PartenaireController(PartenaireService service, PartenaireMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<PartenaireResponse> rechercher(
            @RequestParam(required = false) Boolean habilite,
            @AuthenticationPrincipal CompteConnecte compte) {
        return service.rechercher(habilite, compte).stream().map(mapper::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<PartenaireResponse> creer(
            @Valid @RequestBody CreationPartenaireRequest request,
            @AuthenticationPrincipal CompteConnecte compte) {
        var response = mapper.toResponse(service.creer(mapper.toEntity(request), compte));
        return ResponseEntity.created(URI.create("/api/partenaires")).body(response);
    }

    @PatchMapping("/{id}/habilitation")
    public PartenaireResponse habiliter(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ModificationHabilitationRequest request,
            @AuthenticationPrincipal CompteConnecte compte) {
        return mapper.toResponse(service.modifierHabilitation(id, request.habilite(), compte));
    }
}
