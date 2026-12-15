# PharmaShare

Backend pédagogique PharmaFacile - Java 25, Spring Boot 4.1.2 et Maven Wrapper 3.9.16.

## État de cette branche

Les services médicaments, lots, pharmacies et partenaires sont implémentés. Chaque service expose une interface dans `domain.service`, avec son implémentation transactionnelle dans `domain.service.impl`. Les repositories sont injectés par constructeur dans les implémentations ; aucun service n'utilise EntityManager.

Les DTO request/response et les quatre mappers métier sont prêts dans `rest`. Les contrôleurs médicaments, lots, authentification et santé existants restent fonctionnels. **PharmacieController et PartenaireController sont maintenant raccordés**, avec leurs tests HTTP et la recette complète. Les services, DTO et mappers nécessaires sont déjà disponibles : voir [le guide de branchement](docs/services-sprint-3.md).

## Vérifier et démarrer

```powershell
.\mvnw.cmd clean install
.\scripts\start-local.ps1
```

Le build standard exécute aussi tous les contrats de services précédemment appelés exercices. Aucun test de service n'est exclu. `-Pexercices-services` reste une commande compatible pour cibler une classe et placer ses rapports dans un dossier séparé ; il n'est plus nécessaire pour activer ces tests.

Le [guide du socle](docs/sprint-3-socle.md) décrit les comptes fictifs, les secrets locaux et JWT. Le mode local prépare ses secrets dans `.local/`, ignoré par Git, et sa base H2 persistante. L'API écoute sur `http://127.0.0.1:8080`. Le démarrage local est idempotent : les mots de passe existants ne sont pas réinitialisés.

## Séparation des couches

```text
bootstrap -> rest -> domain

rest/controller -> domain/service (interface) -> service/impl -> repository -> DB
        |                                                    |
        +-> mapper : Request DTO -> entité de saisie          +-> entité sauvegardée
        +-> mapper : entité retournée par le service -> Response DTO
```

Les contrôleurs ne consultent pas la base et ne renvoient pas d'entités JPA. Les mappers copient uniquement les champs autorisés ; ils ne chargent aucune relation et ne décident pas des droits. Les services valident les règles métier et les droits, chargent les relations et sauvegardent dans une transaction. Les méthodes de recherche supplémentaires appartiennent aux repositories Spring Data.

## Recette API complète

Voir [les routes et commandes de test](docs/PHARMA-16-18-api.md) et [les requêtes HTTP](docs/recette-pharma-api.http). Les tests de sécurité utilisent désormais les vrais contrôleurs, sans endpoints factices.

## Documents et tests

- [Services, mappers et contrôleurs livrés](docs/services-sprint-3.md)
- [Socle JWT et démarrage local](docs/sprint-3-socle.md)
- [Routes des lots](docs/PHARMA-17-correction.md)
- [Contrat JPA du sprint 2](docs/sprint-2.md)
- [Checklist de recette](docs/recette-sprint-3.md)

La CI vérifie le démarrage, les tests JPA, tous les services, les mappers, la validation des DTO, les tests HTTP existants et la séparation des couches. `ServicesPersistenceTest` vérifie les parcours de pharmacie et partenaire avec une vraie base H2 migrée. H2 ne remplace pas la recette PostgreSQL avant déploiement.

## Préproduction et exploitation

Voir [la configuration de production](docs/production.md) : PostgreSQL/Flyway, identité, secrets, santé, CORS, image et recette. Le mode local reste réservé aux données fictives.
