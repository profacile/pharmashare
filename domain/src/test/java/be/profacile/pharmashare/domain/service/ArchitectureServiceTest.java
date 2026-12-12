package be.profacile.pharmashare.domain.service;

import be.profacile.pharmashare.domain.service.impl.*;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchitectureServiceTest {
    private static final Map<Class<?>, Class<?>> SERVICES = Map.of(
        LotService.class, LotServiceImpl.class,
        MedicamentService.class, MedicamentServiceImpl.class,
        PharmacieService.class, PharmacieServiceImpl.class,
        PartenaireService.class, PartenaireServiceImpl.class,
        AuthentificationService.class, AuthentificationServiceImpl.class,
        InitialisationLocaleService.class, InitialisationLocaleServiceImpl.class);

    @Test void chaqueServicePossedeUneInterfaceEtUneImplementation() {
        SERVICES.forEach((contrat, implementation) -> {
            assertTrue(contrat.isInterface());
            assertTrue(contrat.isAssignableFrom(implementation));
            assertEquals(contrat.getSimpleName() + "Impl", implementation.getSimpleName());
            assertEquals("be.profacile.pharmashare.domain.service.impl", implementation.getPackageName());
        });
    }

    @Test void aucunServiceNeDependDeHttpDesDtoOuDeEntityManager() throws IOException {
        for (Class<?> classe : SERVICES.values()) {
            String bytecode;
            try (var source = classe.getResourceAsStream("/" + classe.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                bytecode = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
            }
            for (String interdit : new String[]{"jakarta/persistence/EntityManager", "jakarta/persistence/PersistenceContext",
                    "be/profacile/pharmashare/rest/", "org/springframework/web/"}) {
                assertFalse(bytecode.contains(interdit), classe.getSimpleName() + " dépend de " + interdit);
            }
            for (var champ : classe.getDeclaredFields()) {
                if (champ.getType().getSimpleName().endsWith("Repository")) {
                    assertTrue(Modifier.isPrivate(champ.getModifiers()));
                    assertTrue(Modifier.isFinal(champ.getModifiers()), "Injection des repositories par constructeur");
                }
            }
        }
    }
}
