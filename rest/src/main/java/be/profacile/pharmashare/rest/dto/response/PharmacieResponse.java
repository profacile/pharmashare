package be.profacile.pharmashare.rest.dto.response;

import java.time.LocalDateTime;

/** Profil public uniquement : aucun compte ni lot. */
public record PharmacieResponse(
        Long id,
        String nom,
        String adresse,
        LocalDateTime dateDernierePublication
) {}
