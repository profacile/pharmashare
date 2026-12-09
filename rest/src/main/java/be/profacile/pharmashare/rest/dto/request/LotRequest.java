
package be.profacile.pharmashare.rest.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LotRequest(
        String numeroLot,
        LocalDate datePeremption,
        Integer quantite,
        BigDecimal prixNormal,
        BigDecimal prixReduit,
        String statut,
        Long medicamentId,
        Long pharmacieId
) {
}
