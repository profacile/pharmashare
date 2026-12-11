package be.profacile.pharmashare.domain.security;

import be.profacile.pharmashare.domain.exception.AuthentificationRefuseeException;
import be.profacile.pharmashare.domain.repository.CompteRepository;
import be.profacile.pharmashare.domain.service.AuthentificationService;
import be.profacile.pharmashare.domain.service.impl.AuthentificationServiceImpl;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthentificationEntreesTest {
    final CompteRepository comptes = mock(CompteRepository.class);
    final MotsDePasse motsDePasse = mock(MotsDePasse.class);
    final AuthentificationService service = new AuthentificationServiceImpl(comptes, motsDePasse);

    @Test void emailAbsentRefuseMemeSansValidationHttp() {
        assertThrows(IllegalArgumentException.class, () -> service.connecter(null, "fictif"));
        assertThrows(IllegalArgumentException.class, () -> service.connecter("   ", "fictif"));
        verifyNoInteractions(comptes, motsDePasse);
    }

    @Test void identiteAbsenteNeDeclenchePasUneRequeteInvalide() {
        assertThrows(AuthentificationRefuseeException.class, () -> service.identifier(null));
        verifyNoInteractions(comptes);
    }
}
