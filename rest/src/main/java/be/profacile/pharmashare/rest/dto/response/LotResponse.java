
package be.profacile.pharmashare.rest.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LotResponse(
        Long id,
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
