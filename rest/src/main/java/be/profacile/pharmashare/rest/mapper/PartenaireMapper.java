package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Partenaire;
import be.profacile.pharmashare.rest.dto.request.CreationPartenaireRequest;
import be.profacile.pharmashare.rest.dto.response.PartenaireResponse;
import org.springframework.stereotype.Component;

/** Mapping pur des champs autorisés ; aucun repository, aucune règle métier. */
@Component
public class PartenaireMapper {
    public Partenaire toEntity(CreationPartenaireRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Partenaire entity = new Partenaire();
        entity.setNom(request.nom());
        entity.setType(request.type());
        entity.setPays(request.pays());
        entity.setAdresse(request.adresse());
        return entity;
    }

    public PartenaireResponse toResponse(Partenaire entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PartenaireResponse(entity.getId(), entity.getNom(), entity.getType(), entity.getPays(), entity.getAdresse(), entity.getHabilite());
    }
}
