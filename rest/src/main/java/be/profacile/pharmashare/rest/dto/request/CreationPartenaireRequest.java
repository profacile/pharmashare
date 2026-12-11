package be.profacile.pharmashare.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreationPartenaireRequest(
        @NotBlank @Size(max = 255) String nom,
        @NotBlank @Size(max = 255) String type,
        @NotBlank @Size(max = 255) String pays,
        @NotBlank @Size(max = 255) String adresse) { }
