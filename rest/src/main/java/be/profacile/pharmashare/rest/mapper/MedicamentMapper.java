package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.domain.model.Medicament;
import be.profacile.pharmashare.rest.dto.request.CreationMedicamentRequest;
import be.profacile.pharmashare.rest.dto.response.MedicamentResponse;
import org.springframework.stereotype.Component;

/** Mapping pur des champs autorisés ; aucun repository, aucune règle métier. */
@Component
public class MedicamentMapper {
    public Medicament toEntity(CreationMedicamentRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Medicament entity = new Medicament();
        entity.setCodeCnk(request.codeCnk());
        entity.setNom(request.nom());
        entity.setPrincipeActif(request.principeActif());
        return entity;
    }

    public MedicamentResponse toResponse(Medicament entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new MedicamentResponse(entity.getId(), entity.getCodeCnk(), entity.getNom(), entity.getPrincipeActif());
    }
}
