package be.profacile.pharmashare.rest.dto.response;

public record PartenaireResponse(
        Long id,
        String nom,
        String type,
        String pays,
        String adresse,
        Boolean habilite
) {}
