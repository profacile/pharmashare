# PHARMA-17 - Création et consultation des lots

La fusion avait imbriqué deux POM dans rest/pom.xml et remplacé l'interface LotService par une classe. Le contrôleur était dans rest/controller, hors des sources Maven. La correction conserve DTO et mappers dans rest, service et repositories dans domain ; LotServiceImpl reprend la création/lecture d'Idriss avec les validations et autorisations prévues par le contrat.

## Routes authentifiées

| Route | Contrat |
| --- | --- |
| POST /api/lots | LotRequest avec pharmacieId et medicamentId |
| POST /api/pharmacies/{pharmacieId}/lots | CreationLotRequest avec medicamentId |
| GET /api/lots/{id} | Propriétaire de la pharmacie du lot ou ADMIN |
| GET /api/pharmacies/{pharmacieId}/lots | Propriétaire ou ADMIN |
| GET /api/lots/pharmacie/{pharmacieId} | Alias de la liste privée |
| GET /api/lots?pharmacieId={id} | Liste privée filtrée, jamais globale |

Le statut initial est A_COMPLETER, déterminé par le service. Un champ JSON statut ou id est refusé. Quantité positive, prix normal non négatif, prix réduit entre zéro et le prix normal ; médicament et pharmacie chargés en base. Les erreurs passent par ApiExceptionHandler : 400 saisie, 401 JWT, 403 propriété, 404 référence absente.

Le PUT et le DELETE génériques proposés initialement ne sont pas exposés : PHARMA-17 porte sur création et consultation. Les transitions, suppression et modification d'un lot déjà proposé/réservé nécessitent un contrat d'état distinct. Le code initial reste dans l'historique de la PR.

## Vérifier

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -Pexercices-services -pl domain test "-Dtest=LotServiceExerciceTest"
.\mvnw.cmd -pl bootstrap -am test "-Dtest=LotApiTest" -Dsurefire.failIfNoSpecifiedTests=false
```

Les quatre services métier sont désormais implémentés. Le build standard exécute tous leurs contrats. Voir docs/services-sprint-3.md pour les contrôleurs restant à écrire.
