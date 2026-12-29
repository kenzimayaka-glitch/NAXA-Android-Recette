# Cameroun · passage naturel du 29 décembre 2026 à 12 h 15 UTC

[Requêtes de contrôle et résultats agrégés](lecture.json) · [Point de comparaison à 11 h 47](../lecture-release/controle-bascule/preuves.json) · [Droits documentés](../lecture-v2/sources.md)

## Écritures effectivement constatées

Le déclencheur de découverte est actif toutes les six heures à la minute 15. Une seule requête HTTP dans la fenêtre étudiée, réponse 200 en 39 618 ms selon le corps, comporte 50 découvertes, deux insertions, zéro mise à jour et 33 expirations. Les expirations concernent le nettoyage global, leur attribution au CM serait erronée. Quatre sources consultées par le traitement planifié, 51 entrées trouvées avant enrichissement. Aucune requête de collecte déclenchée pour le contrôle.

JobInfoCamer compte 25 entrées trouvées, deux créations et l’erreur générique `DISCOVERY_SOURCE_ERROR`. La fonction active v36 est capable de répondre `ok:true` après une exception locale. Le relevé ne contient pas de code de stockage précis pour cette exception. Il ne démontre ni une correction durable du 546 ni que les 23 autres éléments aient tous été rejetés par les critères. Sur l’ensemble des sources, 29 motifs LOCATION_REVIEW, neuf INACTIVE_REVIEW, un SOURCE_PUBLICATION_OVER_2_MONTHS. On ne dispose pas d’un entonnoir exclusif par source. Les autres écarts ne sont attribués à aucune cause.

Deux lignes créées à 12 h 15 min 37 s et 38 s UTC, date de publication du 22 décembre, normalisées, sans échéance communiquée, signal applicationReady présent. Les deux clés d’origine, chemins normalisés et empreintes disponibles sont distincts et n’ont aucune collision historique détectée. Les deux ont un employeur renseigné. Aucun titre normalisé identique plus ancien dans le stock CM. Une réquisition reformulée reste possible. Les empreintes de contenu des onze autres lignes fraîches sont absentes. Le compteur de JobHarvestCapture et celui de DiscoveryRun restent à zéro pour la journée au point de contrôle. La réponse du traitement et les deux écritures sont concordantes.

## Lecture au 29 décembre à 12 h 17 UTC

| Mesure CM | Avant | Après |
|---|---:|---:|
| Emplois historiques | 489 | 491 |
| Actifs | 105 | 107 |
| Frais selon les dates | 11 | 13 |
| Indicateur de candidature | 5 | 7 |
| Dans les 600 actifs mondiaux les plus récents | 0 | 2 |
| Frais datés des 30 derniers jours | 0 | 2 |

Stock global frais mesuré 739. Ni les 600 mondiaux ni les 13 locaux ne représentent les résultats effectivement lus dans une session. Le filtrage local avant pagination est nécessaire. Aucune ouverture via un compte réel. Dates et 307 enregistrements historiques conservés sans intervention.

| Source | Fraîches | Sans échéance | Indicateur candidature | Nouvelles datées sur 30 jours | Permission de présentation établie |
|---|---:|---:|---:|---:|---|
| Emplois Cameroun | 9 | 9 | 5 | 0 | Aucune pièce retrouvée |
| JobInfoCamer | 3 | 3 | 2 | 2 | Aucune pièce retrouvée |
| Africarrières | 1 | 0 | 0 | 0 | Aucune pièce retrouvée |

**Écart à 300.** Deux publications datées en base donnent un écart brut de 298. Zéro crédit attribué au KPI de diffusion vérifiée, écart documenté de 300. Aucune extrapolation, aucune déclaration de fermeture d’une annonce sans échéance, aucune attribution de licence ou candidature déduite du seul indicateur. Les deux créations restent à confirmer quant à la géographie exacte, la réquisition, l’ouverture récente et la permission de présentation.

## Décision d’exploitation

Conserver la cadence existante. Ne pas redémarrer la collecte ni rediffuser ces fiches sur la seule foi du stock. Le titulaire et le responsable de diffusion doivent documenter la source, la portée autorisée (texte complet, faits ou lien), le pays, le retrait, la durée et la preuve d’ouverture avant une décision positive. L’option FACTS reste séparée des annonces ordinaires et de la candidature. Le contrat de contrôle de la fonction bornée exige la présence du RPC jobly_discovery_take, absent au contrôle. Le code actif ne doit pas être remplacé par l’archive privée sans le préflight et les autorisations de traitement.
