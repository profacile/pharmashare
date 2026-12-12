package be.profacile.pharmashare.rest.mapper;

import be.profacile.pharmashare.rest.controller.LotController;
import be.profacile.pharmashare.rest.controller.MedicamentController;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchitectureRestTest {
    @Test void controllersEtMappersNeConsultentJamaisLaBase() throws Exception {
        for (Class<?> classe : new Class<?>[]{LotController.class, MedicamentController.class,
                LotMapper.class, MedicamentMapper.class, PharmacieMapper.class, PartenaireMapper.class}) {
            try (var source = classe.getResourceAsStream("/" + classe.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String bytecode = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertFalse(bytecode.contains("be/profacile/pharmashare/domain/repository/"), classe.getSimpleName());
                assertFalse(bytecode.contains("jakarta/persistence/EntityManager"), classe.getSimpleName());
            }
        }
    }

    @Test void controllersNeRenvoientPasDEntitesJpa() {
        for (Class<?> classe : new Class<?>[]{LotController.class, MedicamentController.class}) {
            for (var methode : classe.getDeclaredMethods()) {
                assertFalse(methode.getGenericReturnType().getTypeName().contains(".domain.model."));
            }
        }
    }
}
