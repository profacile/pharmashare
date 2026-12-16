# PharmaFacile — descriptions du sprint 1

Ces textes sont prêts à coller dans les quatre tickets existants. Le sprint porte sur l’analyse, avec un scénario commun et des données fictives.

## PHARMA-1 — Cynthia — Acteurs, périmètre et cas d’utilisation

Identifier le public, les pharmacies participantes, les pharmaciens et les établissements partenaires. Décrire les parcours de recherche publique, de publication du stock chaque soir, de demande d’alternative, de réservation d’une offre à prix réduit et de transfert entre établissements.

**Livrable :** fiche de cadrage et diagramme de cas d’utilisation. La fiche distingue les actions accessibles au public, les décisions réservées au pharmacien et les points à valider avant un pilote réel.

## PHARMA-2 — Jordan — Scénarios nominaux, alternatifs et d’erreur

Écrire les scénarios de recherche d’un médicament disponible, de stock ancien à confirmer, de produit absent avec demande d’alternative, et d’offre à prix réduit pour un besoin immédiat. Couvrir aussi le transfert entre établissements et le cas où le délai disponible ne permet pas d’utiliser le traitement avant péremption.

**Livrable :** fiches avec déclencheur, préconditions, étapes et résultat. Chaque scénario identifie la décision du pharmacien et le message affiché à l’utilisateur.

## PHARMA-3 — Idriss — Stocks horodatés et traçabilité des lots

Modéliser le médicament, l’officine, la disponibilité publiée chaque soir, le lot, la demande, la réservation et le transfert. Distinguer l’heure de mise à jour du stock de la date de péremption du lot. Décrire les états et les transitions pour un lot signalé, contrôlé, réservé, reçu, retiré ou expiré.

**Livrable :** modèle de données, diagramme d’état et table des transitions. Un exemple fictif doit permettre de retrouver la provenance, les contrôles et la destination d’un lot.

## PHARMA-4 — Florent — Publication, réservation et réception

Représenter la publication nocturne du stock et sa correction en journée, la recherche publique et l’orientation vers le pharmacien en cas d’absence du produit. Modéliser deux suites possibles pour un lot proche de la péremption : demande de réservation suivie d’un retrait en officine, ou transfert suivi d’une réception par un établissement.

**Livrable :** diagrammes d’activité et de séquence. Inclure une disponibilité qui change avant confirmation et un lot bloqué parce que son délai d’utilisation est insuffisant.

## Revue collective

Utiliser le même lot fictif dans les quatre livrables. Vérifier que la date de mise à jour est visible, que les alternatives sont examinées par un pharmacien, et que la réservation et le transfert tiennent compte du délai d’utilisation. Présenter les questions ouvertes sur l’affichage des stocks, les prix, la délivrance et les conditions du pilote.
