# PharmaShare - Services prêts, branchement REST

## Règle de lecture du code

1. Le contrôleur reçoit et valide le Request DTO avec `@Valid`.
2. Le mapper REST convertit les champs autorisés en entité de saisie, sans identifiant ni relation persistante fabriquée.
3. Le contrôleur appelle l'interface du service et transmet les identifiants de relation ainsi que le compte authentifié.
4. Le ServiceImpl vérifie les droits et les règles, charge les références et l'entité existante via les repositories, puis sauvegarde dans une transaction.
5. Le repository retourne l'entité sauvegardée au service, puis au contrôleur.
6. Le contrôleur utilise le même mapper pour convertir cette entité en Response DTO. Le JSON ne contient jamais le graphe JPA ni les informations de compte sensibles.

Le service dépend des repositories, jamais de REST. Le mapper n'appelle ni un service ni un repository. Il n'y a pas de package command. Une méthode de recherche manquante est ajoutée au repository et testée ; aucun EntityManager ne doit être introduit dans les services.

## Fichiers à suivre

| Ressource | Interface / implémentation | Mapper REST | DTO disponibles |
| --- | --- | --- | --- |
| Médicament | MedicamentService / MedicamentServiceImpl | MedicamentMapper | CreationMedicamentRequest, MedicamentResponse |
| Lot | LotService / LotServiceImpl | LotMapper | CreationLotRequest, LotRequest, LotResponse |
| Pharmacie | PharmacieService / PharmacieServiceImpl | PharmacieMapper | ModificationPharmacieRequest, PharmacieResponse |
| Partenaire | PartenaireService / PartenaireServiceImpl | PartenaireMapper | CreationPartenaireRequest, ModificationHabilitationRequest, PartenaireResponse |

Les interfaces sont dans `domain.service`, les implémentations dans `domain.service.impl`, les DTO dans `rest.dto.request` et `rest.dto.response`, les mappers dans `rest.mapper`.

Les contrats techniques de mot de passe, identité connectée et autorisation sont dans `domain.security`. L'interface AuthentificationService est également dans `domain.service`. L'initialisation des comptes fictifs du profil local appelle InitialisationLocaleService ; même l'adaptateur de démarrage n'accède plus directement aux repositories.

## Contrôleurs à écrire

Conserver les contrôleurs médicaments, lots, authentification et santé déjà présents. Les contrôleurs restants ne nécessitent plus de TODO métier dans les services.

| Contrôleur restant | Route | Méthode de service | Accès |
| --- | --- | --- | --- |
| PharmacieController | GET /api/pharmacies?nom=... | rechercher(nom) | Public |
| PharmacieController | GET /api/pharmacies/{id} | consulter(id) | Public |
| PharmacieController | PATCH /api/pharmacies/{id} | modifier(id, mapper.toEntity(request), compte) | Propriétaire ou ADMIN |
| PartenaireController | GET /api/partenaires?habilite=true | rechercher(habilite, compte) | Authentifié |
| PartenaireController | POST /api/partenaires | creer(mapper.toEntity(request), compte) | ADMIN |
| PartenaireController | PATCH /api/partenaires/{id}/habilitation | modifierHabilitation(id, request.habilite(), compte) | ADMIN |

L'habilitation est une **action** sur un partenaire existant : le DTO contient un Boolean `@NotNull`, puis le service reçoit le booléen validé. Il charge lui-même le partenaire par son id ; il n'est pas nécessaire de construire une nouvelle entité pour cette action. Un champ absent est refusé, tandis que `false` signifie désactiver l'habilitation.

Pour ne pas bloquer les tests HTTP du socle, retirer les routes fictives correspondantes de `PharmaSecurityApiTest.EndpointsDeTest` au moment où les vrais contrôleurs sont ajoutés. Conserver les assertions d'autorisation et adapter les requêtes à leurs vrais corps JSON. Ces contrôleurs de test ne constituent pas une API métier.

## Exemple : PATCH du profil pharmacie

```java
@PatchMapping("/{id}")
public PharmacieResponse modifier(
        @PathVariable Long id,
        @Valid @RequestBody ModificationPharmacieRequest request,
        @AuthenticationPrincipal CompteConnecte compte) {
    Pharmacie saisie = mapper.toEntity(request);
    Pharmacie sauvegardee = service.modifier(id, saisie, compte);
    return mapper.toResponse(sauvegardee);
}
```

Injecter `PharmacieService` et `PharmacieMapper` par constructeur. Le contrôleur ne met ni `@Transactional` ni requête de base de données. Le compte vient du principal JWT, pas d'un champ JSON.

Un PATCH vide conserve les valeurs. Les champs non null sont validés avant toute mutation. La date de publication et l'id existants restent intacts. Le service ne sauvegarde jamais directement l'objet reconstruit par le mapper pour remplacer une entité existante.

## Règles implémentées

- Médicaments : lecture publique, CNK de sept chiffres conservant ses zéros, création ADMIN, doublon refusé et contrainte SQL unique conservée.
- Lots : création/lecture privées, propriétaire ou ADMIN ; médicament et pharmacie chargés en base ; quantité positive ; prix non négatifs et prix réduit inférieur ou égal au prix normal, compatibles avec NUMERIC(38,2). État initial A_COMPLETER déterminé par le serveur.
- Pharmacies : recherche publique par nom, consultation et PATCH du propriétaire ou ADMIN ; aucune exposition des comptes ou lots dans PharmacieResponse.
- Partenaires : lecture authentifiée avec filtre null/true/false ; création ADMIN et habilitation initiale false ; changement d'habilitation ADMIN sur une référence existante.

Les autres transitions de lots, dons, réservations, suppression ou modification d'un lot engagé restent hors du contrat courant. Elles nécessitent des cas d'utilisation distincts ; ce ne sont pas des CRUD arbitraires à ajouter dans un contrôleur.

## Vérification

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -pl domain test
.\mvnw.cmd -Pexercices-services -pl domain test "-Dtest=*ServiceExerciceTest"
```

Le build standard exécute **tous** les tests, y compris les anciens exercices de service. Le profil reste compatible et change seulement le répertoire des rapports ; il ne cache plus des services incomplets.

`ArchitectureServiceTest` vérifie les interfaces/implémentations et l'absence de dépendance HTTP/EntityManager. `ArchitectureRestTest` interdit l'accès repository dans les contrôleurs et mappers et l'exposition d'entités en réponse. `ServicesPersistenceTest` traverse DTO, mapper, service, repositories et base H2 migrée pour les fonctionnalités dont les contrôleurs restent à écrire.

Pour chaque nouveau contrôleur, ajouter sa recette HTTP : nominal, validation 400, authentification 401, propriété/rôle 403, référence absente 404 et conflit 409 selon le parcours. La création retourne 201 avec Location ; la lecture et le PATCH retournent 200. ApiExceptionHandler centralise les erreurs.
