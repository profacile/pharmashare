package be.profacile.pharmashare.rest.dto.request;

import jakarta.validation.constraints.NotNull;

/** Action métier : passer habilite au service après @Valid, sans reconstruire le partenaire. */
public record ModificationHabilitationRequest(
        @NotNull Boolean habilite
) {}
