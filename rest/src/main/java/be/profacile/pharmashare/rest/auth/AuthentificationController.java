package be.profacile.pharmashare.rest.auth;

import be.profacile.pharmashare.domain.security.CompteConnecte;
import be.profacile.pharmashare.domain.service.AuthentificationService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthentificationController {
    private final AuthentificationService service;
    private final EmissionJeton jetons;
    private final CompteMapper mapper;
    public AuthentificationController(AuthentificationService service, EmissionJeton jetons, CompteMapper mapper) {
        this.service = service; this.jetons = jetons; this.mapper = mapper;
    }
    @PostMapping("/login")
    public ResponseEntity<JetonResponse> connecter(@Valid @RequestBody ConnexionRequest request) {
        var jeton = jetons.emettre(service.connecter(request.email(), request.motDePasse()));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(jeton);
    }
    @GetMapping("/me")
    public CompteResponse profil(@AuthenticationPrincipal CompteConnecte compte) { return mapper.toResponse(compte); }
}
