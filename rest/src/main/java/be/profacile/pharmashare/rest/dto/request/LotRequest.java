package be.profacile.pharmashare.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Les identifiants sont chargés par le service ; id et statut ne font pas partie de la saisie. */
public record LotRequest(
        @NotBlank @Size(max = 255) String numeroLot,
        @NotNull LocalDate datePeremption,
        @NotNull @Positive Integer quantite,
        @NotNull @DecimalMin("0") @Digits(integer = 36, fraction = 2) BigDecimal prixNormal,
        @DecimalMin("0") @Digits(integer = 36, fraction = 2) BigDecimal prixReduit,
        @NotNull @Positive Long medicamentId,
        @NotNull @Positive Long pharmacieId
) {}
