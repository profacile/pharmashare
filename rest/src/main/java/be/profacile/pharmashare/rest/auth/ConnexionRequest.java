package be.profacile.pharmashare.rest.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConnexionRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 72) String motDePasse
) {
    @Override
    public String toString() {
        return "ConnexionRequest[identifiants masqués]";
    }
}
