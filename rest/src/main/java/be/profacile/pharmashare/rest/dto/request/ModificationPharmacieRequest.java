package be.profacile.pharmashare.rest.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** PATCH : null ou champ absent conserve la valeur ; blanc interdit lorsqu'il est fourni. */
public record ModificationPharmacieRequest(
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String nom,
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String adresse) { }
