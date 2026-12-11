package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.rest.dto.request.*;
import be.profacile.pharmashare.rest.dto.response.LotResponse;
import org.springframework.stereotype.Component;

/** Mapping explicite, sans accès à la base ni décision d'autorisation. */
@Component
public class LotMapper {
    private final CreationLotMapper creation;
    public LotMapper(CreationLotMapper creation) { this.creation = creation; }
    public Lot toEntity(LotRequest request) {
        return creation.toEntity(new CreationLotRequest(request.medicamentId(), request.numeroLot(),
            request.datePeremption(), request.quantite(), request.prixNormal(), request.prixReduit()));
    }
    public LotResponse toResponse(Lot lot) {
        return new LotResponse(lot.getId(), lot.getNumeroLot(), lot.getDatePeremption(),
            lot.getQuantite(), lot.getPrixNormal(), lot.getPrixReduit(), lot.getStatut().name(),
            lot.getMedicament().getId(), lot.getPharmacie().getId());
    }
}
