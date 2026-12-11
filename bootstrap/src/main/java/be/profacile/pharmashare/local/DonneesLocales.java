package be.profacile.pharmashare.local;

import be.profacile.pharmashare.domain.service.InitialisationLocaleService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Adaptateur de configuration : la transaction et les repositories restent dans le service. */
@Component
@Profile("local")
public class DonneesLocales implements CommandLineRunner {
    private final InitialisationLocaleService service;
    private final String admin;
    private final String pharmacie1;
    private final String pharmacie2;

    public DonneesLocales(InitialisationLocaleService service,
            @Value("${LOCAL_ADMIN_PASSWORD}") String admin,
            @Value("${LOCAL_PHARMACIE1_PASSWORD}") String pharmacie1,
            @Value("${LOCAL_PHARMACIE2_PASSWORD}") String pharmacie2) {
        this.service = service;
        this.admin = admin;
        this.pharmacie1 = pharmacie1;
        this.pharmacie2 = pharmacie2;
    }

    @Override
    public void run(String... args) {
        service.initialiser(admin, pharmacie1, pharmacie2);
    }
}
