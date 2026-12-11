package be.profacile.pharmashare.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreationMedicamentRequest(
        @NotBlank @Pattern(regexp = "[0-9]{7}") String codeCnk,
        @NotBlank @Size(max = 255) String nom,
        @NotBlank @Size(max = 255) String principeActif
) {}
