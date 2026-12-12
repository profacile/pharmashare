# PHARMA-16 / PHARMA-18 — Contrôleurs Pharmacie et Partenaire

Les deux contrôleurs sont raccordés aux interfaces de services et aux mappers déjà présents. Les contrôleurs médicaments, lots, login et santé sont conservés. Les faux endpoints de `PharmaSecurityApiTest` sont retirés ; ses assertions d'authentification, de rôle et de propriété appellent désormais les vrais contrôleurs.

## Routes

| Route | Accès et comportement |
|---|---|
| GET /api/pharmacies?nom=... | Public, filtre nom facultatif et insensible à la casse |
| GET /api/pharmacies/{id} | Public, profil explicite sans comptes ni lots |
| PATCH /api/pharmacies/{id} | Propriétaire de cette pharmacie ou ADMIN |
| GET /api/partenaires?habilite=true | Authentifié ; filtre facultatif null/true/false |
| POST /api/partenaires | ADMIN, 201 + Location vers /api/partenaires |
| PATCH /api/partenaires/{id}/habilitation | ADMIN, corps `{"habilite":true}` ou `false` |

Les lectures et modifications retournent 200. Les erreurs 400/401/403/404/409 sont conservées suivant le parcours. La création d'un partenaire impose l'habilitation initiale false côté serveur ; le JSON de création ne peut pas la choisir. Le booléen absent/null de l'action d'habilitation est refusé (400), tandis que false désactive réellement l'habilitation.

Le PATCH pharmacie ne copie que nom/adresse. Un champ absent ou null conserve sa valeur. L'id et la date de dernière publication ne sont jamais modifiés par la saisie ; les champs inconnus sont refusés. Une erreur de validation ne modifie aucun autre champ. Le compte authentifié provient du JWT converti par le socle, jamais du JSON.

## Démarrer et tester

Prérequis : JDK 25, JAVA_HOME, Git. À la racine du dépôt :

```powershell
.\mvnw.cmd clean install
.\scripts\start-local.ps1
```

Les comptes et secrets locaux existants sont conservés : `admin@example.invalid`, `pharmacie1@example.invalid`, `pharmacie2@example.invalid`. Voir [le guide du socle](sprint-3-socle.md). Ne pas partager les fichiers `.local/` ni les jetons. La base H2 locale est persistante et migrée par Flyway.

Tests ciblés :

```powershell
.\mvnw.cmd -pl bootstrap -am test '-Dtest=PharmaRecetteApiTest,PharmaSecurityApiTest,MedicamentApiTest,LotApiTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

`PharmaRecetteApiTest` n'a pas de transaction de test : il obtient de vrais jetons via le login, traverse contrôleurs/mappers/services/repositories, vérifie les commits et sérialise sans OSIV, avec une base H2 migrée. Il couvre la recherche et le PATCH pharmacie, l'isolation des propriétaires, les partenaires et leurs filtres, l'habilitation, les validations/refus et le parcours médicament/lot/partenaire complet.

Les anciens tests JWT sont conservés, avec de vrais corps JSON et des vérifications persistées. Les contrôleurs restent sans repository ni EntityManager ; les tests d'architecture incluent les deux nouvelles classes.

## Recette HTTP

Le fichier [recette-pharma-api.http](recette-pharma-api.http) parcourt login des trois comptes, profil pharmacie, médicament, lot, création et habilitation partenaire. Définir les mots de passe dans un environnement HTTP privé ignoré par Git. Choisir un CNK de sept chiffres non déjà utilisé, ou réutiliser l'identifiant d'un médicament existant pour rejouer la partie lots.

Les transitions de publication/don/réservation des lots ne font pas partie des contrats courants : cette livraison respecte les services existants et l'état initial A_COMPLETER. La validation PostgreSQL avant déploiement reste dans la checklist de recette.
