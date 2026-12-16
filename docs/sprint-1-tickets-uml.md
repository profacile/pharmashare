# PharmaFacile — Répartition et tickets UML du sprint 1

## Tickets existants à attribuer

| Ticket | Personne | Mission |
| --- | --- | --- |
| PHARMA-1 | Cynthia | Cadrer le périmètre, les acteurs et leurs responsabilités |
| PHARMA-2 | Jordan Fometio | Écrire les scénarios nominaux, alternatifs et d’erreur |
| PHARMA-3 | Idriss Kenfack Nguemi Blancha | Définir les données, les règles de traçabilité et le cycle de vie des lots |
| PHARMA-4 | Florent | Décrire les échanges, le retrait en officine et la réception en établissement |

Utiliser les [descriptions détaillées](sprint-1-descriptions-jira.md) pour aligner ces quatre tickets sur le cahier des charges. Les neuf tâches ci-dessous isolent les livrables de modélisation et leur revue. Les clés seront générées par Jira à la création.

## Neuf tâches à créer

### Cynthia — Créer le diagramme de cas d’utilisation

À partir de PHARMA-1, représenter le public, la pharmacie, le pharmacien et l’établissement partenaire. Couvrir la recherche, la mise à jour du stock, la demande d’alternative, la réservation et le transfert. **Livrable :** source modifiable et export lisible. **Validation :** chaque cas principal a un identifiant, un acteur et un objectif. Les décisions du pharmacien sont repérables.

### Cynthia — Relire les diagrammes et vérifier la couverture des besoins

En fin de sprint, comparer les diagrammes de l’équipe aux cas d’utilisation. **Livrable :** tableau reliant chaque cas à sa fiche de scénario et aux diagrammes correspondants. **Validation :** identifier les écarts, les hypothèses et les décisions métier à faire valider.

### Jordan — Créer le diagramme d’activité de la recherche publique

À partir de PHARMA-2, représenter une recherche par produit et localité, les résultats disponibles, le stock ancien à confirmer et l’absence de résultat. **Livrable :** diagramme avec couloirs public, plateforme et officine. **Validation :** chaque décision comporte des branches explicites et chaque parcours mène à un résultat observable.

### Jordan — Créer le diagramme de séquence d’une demande d’alternative

Représenter la demande transmise au pharmacien lorsqu’un produit manque. **Livrable :** séquence du cas nominal avec variantes « aucune alternative validée » et « réponse indisponible ». **Validation :** la séquence montre la décision du pharmacien avant toute réponse au public.

### Idriss — Créer le diagramme de classes métier

À partir de PHARMA-3, modéliser médicament, officine, disponibilité horodatée, lot, offre, réservation et transfert. **Livrable :** diagramme avec multiplicités et dictionnaire des principaux attributs. **Validation :** distinguer l’heure de publication du stock de la péremption du lot et relier un lot à ses contrôles.

### Idriss — Créer le diagramme d’état d’un lot

Représenter les événements depuis le signalement jusqu’au retrait, à la réception ou au blocage. **Livrable :** diagramme et table des transitions avec déclencheur, condition et acteur. **Validation :** couvrir le contrôle refusé, l’expiration et le délai d’utilisation insuffisant.

### Idriss — Créer l’ERD de la base de données

À partir du diagramme de classes, modéliser les données persistées pour les médicaments, officines, stocks horodatés, lots, contrôles, offres, réservations et transferts. **Livrable :** diagramme entité-association modifiable et export lisible, avec clés primaires et étrangères, cardinalités, champs obligatoires et contraintes d’unicité. **Validation :** suivre un lot fictif jusqu’à son retrait ou sa réception, conserver l’historique des publications de stock et justifier les écarts avec le diagramme de classes. Réaliser la modélisation pendant le sprint d’analyse, puis utiliser le résultat pour préparer les migrations SQL.

### Florent — Créer le diagramme de séquence de publication du stock

Représenter l’envoi du stock chaque soir, sa validation, son affichage public et la correction en journée. **Livrable :** séquence nominale et variante où la publication échoue. **Validation :** la dernière mise à jour réussie est identifiable et un stock trop ancien apparaît à confirmer.

### Florent — Créer le diagramme d’activité du retrait ou du transfert

À partir de PHARMA-4, comparer le parcours de réservation et retrait en officine au parcours de transfert et réception par un établissement. **Livrable :** diagramme avec décisions, responsabilités et preuve de réception. **Validation :** représenter le refus et l’arrêt si le délai d’utilisation est insuffisant.

## Consigne commune

Utiliser le même lot fictif dans tous les livrables. Ajouter la source modifiable et un export au ticket. Avant la revue, vérifier la cohérence des noms, des règles et des états entre les diagrammes. Les quatre étudiants doivent disposer d’un compte Jira assignable sur le site PharmaFacile avant l’affectation.
