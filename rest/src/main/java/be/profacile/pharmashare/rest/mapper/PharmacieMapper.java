package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Pharmacie;
import be.profacile.pharmashare.rest.dto.request.ModificationPharmacieRequest;
import be.profacile.pharmashare.rest.dto.response.PharmacieResponse;
import org.springframework.stereotype.Component;

/** Mapping pur des champs autorisés ; aucun repository, aucune règle métier. */
@Component
public class PharmacieMapper {
    public Pharmacie toEntity(ModificationPharmacieRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Pharmacie entity = new Pharmacie();
        entity.setNom(request.nom());
        entity.setAdresse(request.adresse());
        return entity;
    }

    public PharmacieResponse toResponse(Pharmacie entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new PharmacieResponse(entity.getId(), entity.getNom(), entity.getAdresse(), entity.getDateDernierePublication());
    }
}
