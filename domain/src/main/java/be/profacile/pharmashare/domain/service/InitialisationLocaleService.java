package be.profacile.pharmashare.domain.service;

/** Initialisation idempotente des comptes fictifs, appelée uniquement par le profil local. */
public interface InitialisationLocaleService {
    void initialiser(String motDePasseAdmin, String motDePassePharmacie1, String motDePassePharmacie2);
}
