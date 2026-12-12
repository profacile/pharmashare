package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Lot;
import be.profacile.pharmashare.rest.dto.request.CreationLotRequest;
import be.profacile.pharmashare.rest.dto.request.LotRequest;
import be.profacile.pharmashare.rest.dto.response.LotResponse;
import org.springframework.stereotype.Component;

@Component
public class LotMapper {
    public Lot toEntity(CreationLotRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Lot entity = new Lot();
        entity.setNumeroLot(request.numeroLot());
        entity.setDatePeremption(request.datePeremption());
        entity.setQuantite(request.quantite());
        entity.setPrixNormal(request.prixNormal());
        entity.setPrixReduit(request.prixReduit());
        return entity;
    }

    public Lot toEntity(LotRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Lot entity = new Lot();
        entity.setNumeroLot(request.numeroLot());
        entity.setDatePeremption(request.datePeremption());
        entity.setQuantite(request.quantite());
        entity.setPrixNormal(request.prixNormal());
        entity.setPrixReduit(request.prixReduit());
        return entity;
    }

    public LotResponse toResponse(Lot entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new LotResponse(entity.getId(), entity.getNumeroLot(), entity.getDatePeremption(),
            entity.getQuantite(), entity.getPrixNormal(), entity.getPrixReduit(), entity.getStatut().name(),
            entity.getMedicament().getId(), entity.getPharmacie().getId());
    }
}
