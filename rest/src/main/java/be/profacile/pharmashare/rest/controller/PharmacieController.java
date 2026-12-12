package be.profacile.pharmashare.rest.controller;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.PharmacieService;
import be.profacile.pharmashare.rest.dto.request.ModificationPharmacieRequest;
import be.profacile.pharmashare.rest.dto.response.PharmacieResponse;
import be.profacile.pharmashare.rest.mapper.PharmacieMapper;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacies")
public class PharmacieController {
    private final PharmacieService service;
    private final PharmacieMapper mapper;

    public PharmacieController(PharmacieService service, PharmacieMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<PharmacieResponse> rechercher(@RequestParam(required = false) String nom) {
        return service.rechercher(nom).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PharmacieResponse consulter(@PathVariable @Positive Long id) {
        return mapper.toResponse(service.consulter(id));
    }

    @PatchMapping("/{id}")
    public PharmacieResponse modifier(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ModificationPharmacieRequest request,
            @AuthenticationPrincipal CompteConnecte compte) {
        return mapper.toResponse(service.modifier(id, mapper.toEntity(request), compte));
    }
}
