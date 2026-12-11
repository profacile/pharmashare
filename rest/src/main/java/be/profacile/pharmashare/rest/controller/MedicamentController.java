package be.profacile.pharmashare.rest.controller;

import jakarta.validation.Valid;

import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.MedicamentService;
import be.profacile.pharmashare.rest.dto.request.CreationMedicamentRequest;
import be.profacile.pharmashare.rest.dto.response.MedicamentResponse;
import be.profacile.pharmashare.rest.mapper.MedicamentMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/medicaments")
public class MedicamentController {
    private final MedicamentService service;
    private final MedicamentMapper mapper;

    public MedicamentController(MedicamentService service, MedicamentMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<MedicamentResponse> rechercher(@RequestParam(required = false) String codeCnk) {
        return service.rechercher(codeCnk).stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public MedicamentResponse consulter(@PathVariable Long id) {
        return mapper.toResponse(service.consulter(id));
    }

    @PostMapping
    public ResponseEntity<MedicamentResponse> creer(@Valid @RequestBody CreationMedicamentRequest request,
                                                    @AuthenticationPrincipal CompteConnecte compte) {
        Medicament cree = service.creer(mapper.toEntity(request), compte);
        return ResponseEntity.created(URI.create("/api/medicaments/" + cree.getId()))
                .body(mapper.toResponse(cree));
    }
}
