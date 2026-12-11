package be.profacile.pharmashare.rest.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Entrée de la route /api/lots : le service vérifie la pharmacie et fixe le statut. */
public record LotRequest(String numeroLot, LocalDate datePeremption, Integer quantite,
                         BigDecimal prixNormal, BigDecimal prixReduit,
                         Long medicamentId, Long pharmacieId) { }
