package be.profacile.pharmashare.security;

import be.profacile.pharmashare.domain.exception.AuthentificationRefuseeException;
import be.profacile.pharmashare.domain.service.AuthentificationService;
import java.util.List;
import java.util.UUID;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Recharge le compte : une désactivation ou un changement de droits prend effet immédiatement. */
@Component
public class CompteJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final AuthentificationService service;
    public CompteJwtConverter(AuthentificationService service) { this.service = service; }
    @Override public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            var compte = service.identifier(UUID.fromString(jwt.getSubject()));
            return UsernamePasswordAuthenticationToken.authenticated(compte, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + compte.role().name())));
        } catch (IllegalArgumentException | AuthentificationRefuseeException e) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_token"));
        }
    }
}
