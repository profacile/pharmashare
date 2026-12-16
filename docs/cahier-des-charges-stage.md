# PharmaFacile — Cahier des charges de stage

**Organisme d’accueil :** PROFACILE SRL  
**Étudiant·e :** [Nom et prénom]  
**Établissement et formation :** [À compléter]  
**Période et durée du stage :** [À compléter avec l’école]  
**Maître de stage :** [Nom et coordonnées à compléter]  
**Intitulé :** Analyse, conception et prototypage d’une plateforme de coordination des surplus de médicaments

## Contexte et objectif

PharmaFacile s’inspire des initiatives de lutte contre le gaspillage alimentaire. Une pharmacie signale des lots de médicaments dont elle prévoit de ne pas utiliser tout le stock. Un établissement partenaire décrit un besoin réel. La plateforme aide les professionnels à déterminer si une proposition de transfert mérite d’être examinée, compte tenu de la quantité, de la traçabilité, des conditions de conservation et du temps restant avant la péremption.

Le stage vise à concevoir puis à démontrer un **prototype avec des données fictives**. Une éventuelle expérimentation réelle constitue une phase distincte, soumise à la validation des professionnels, des partenaires habilités et des autorités concernées.

## Périmètre fonctionnel

1. **Déclarer un surplus.** Saisir le médicament, le dosage, la forme, le numéro de lot, la quantité, la date de péremption et les conditions de conservation.
2. **Déclarer un besoin.** Indiquer le produit recherché, la quantité utile, la date souhaitée et la capacité prévue d’utilisation de l’établissement.
3. **Examiner une correspondance.** Comparer le produit, le besoin et les délais. Afficher le temps disponible pour le contrôle, le transport, la réception et l’utilisation. Expliquer les motifs de blocage et permettre une décision documentée par un professionnel.
4. **Suivre le lot.** Enregistrer les changements d’état, les contrôles, les anomalies et la confirmation de réception. Distinguer les quantités proposées, reçues et déclarées utilisées.

**Cas d’étude.** Simuler un lot avec un mois de durée restante. Comparer un trajet court à un trajet plus long et montrer pourquoi une proposition peut être bloquée même lorsque le produit correspond au besoin. Le mois restant est une donnée de simulation. Pour les dons internationaux, l’OMS recommande en principe une durée restante d’au moins un an à l’arrivée et décrit des exceptions encadrées pour certains dons directs. Le seuil applicable à un circuit réel doit être confirmé pour le produit et la destination. [Guide OMS](https://www.who.int/publications/i/item/9789241501989) · [Informations AFMPS sur l’exportation](https://www.afmps.be/fr/usage_humain/medicaments/medicaments/declarations_enregistrements/autorisation_dexportation_de)

## Recherche publique et offres de proximité

5. **Trouver un médicament.** Rechercher par nom, substance active, dosage, forme et localité. Afficher les pharmacies participantes, leur disponibilité déclarée et l’heure de mise à jour. Chaque pharmacie publie son état de stock chaque soir, avec possibilité de correction en journée. Un stock ancien est indiqué comme « à confirmer ». Étudier l’affichage d’un statut de disponibilité plutôt que des quantités exactes.
6. **Demander une alternative.** Si le produit exact manque, transmettre la demande à un pharmacien. Le prototype peut présenter au professionnel des références à comparer selon la substance, le dosage et la forme. Le pharmacien vérifie l’alternative et les conditions de délivrance. L’application ne recommande pas automatiquement de changer de traitement.
7. **Explorer une offre à prix réduit.** Simuler une offre au public pour un lot encore utilisable, avec prix proposé par l’officine, date de péremption, délai de retrait et quantité limitée au besoin immédiat. Le pharmacien confirme que le traitement peut être utilisé dans son intégralité avant péremption. Une demande est bloquée si le délai est insuffisant ou le lot retiré. Étudier en priorité la demande de réservation et le retrait à l’officine.

**Conditions d’un déploiement réel.** En Belgique, la vente en ligne de médicaments soumis à prescription est interdite. La vente en ligne de médicaments sans prescription est encadrée et réservée aux pharmacies autorisées. L’analyse doit distinguer information de disponibilité, réservation et vente, puis vérifier avec les pharmaciens et les autorités les règles de publication, de prix, de publicité et de délivrance. Le prototype utilise des stocks et des prix fictifs, sans paiement ni remise de médicaments. [AFMPS - Pharmacie sur internet](https://www.afmps.be/fr/humain/medicaments/medicaments/distribution/pharmacies_ouvertes_au_public/Site_Internet_d_une_pharmacie)

## Missions individuelles du premier sprint

Pour la version remise à l’école, conserver la ligne correspondant à l’étudiant·e.

| Étudiant·e | Mission | Livrable individuel |
| --- | --- | --- |
| Cynthia | Définir les acteurs et les parcours de recherche, d’offre et de transfert | Fiche de cadrage et diagramme de cas d’utilisation — PHARMA-1 |
| Jordan Fometio | Décrire les scénarios de recherche, d’alternative et de contrôle des lots | Fiches nominales, alternatives et d’erreur — PHARMA-2 |
| Idriss Kenfack Nguemi Blancha | Modéliser les stocks horodatés et le cycle de vie des lots | Modèle de données, diagramme d’état et transitions — PHARMA-3 |
| Florent | Décrire la mise à jour du stock, la réservation et la réception | Diagrammes d’activité et de séquence — PHARMA-4 |

## Déroulement et encadrement

- **Sprint 1 — Analyse.** Les quatre étudiants utilisent le même lot fictif et harmonisent leurs livrables. Le maître de stage valide le périmètre et les questions métier ouvertes.
- **Préparation technique.** PROFACILE prépare l’environnement et le squelette Spring Boot à partir de l’analyse. L’équipe confirme le découpage des tâches de développement.
- **Sprints suivants — Prototype.** Selon la durée du stage, les étudiants réalisent des fonctionnalités ciblées, les testent et les documentent. L’architecture envisagée comprend Spring Boot, une interface web et une base relationnelle. Git sert à versionner les contributions, Jira à suivre les tickets et Teams aux échanges de l’équipe.
- **Clôture.** Chaque étudiant explique sa contribution, ses choix, les tests effectués et les limites du prototype lors d’une démonstration collective.

## Livrables et critères d’évaluation

- Dossier d’analyse commun et livrable individuel identifiable dans Jira.
- Prototype démontrable avec données fictives et guide de démarrage, selon le périmètre validé avec l’école.
- Scénarios de validation couvrant une proposition recevable pour revue, un lot expiré, une traçabilité incomplète et un délai insuffisant.
- Démonstration d’une recherche fructueuse, d’un stock à confirmer et d’une alternative transmise au pharmacien.
- Historique permettant de retrouver le lot, les contrôles, les décisions et la réception dans la démonstration.
- Évaluation de la cohérence de l’analyse, de la qualité de la contribution individuelle, de la documentation et de la capacité à expliquer le travail réalisé.

**Validation du sujet :** Étudiant·e [à compléter] · Établissement [à compléter] · PROFACILE SRL [à compléter]
