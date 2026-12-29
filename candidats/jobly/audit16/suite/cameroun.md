# Cameroun · échantillon Jobicy du 29 décembre 2026

**Aucun crédit Cameroun sur les 18 résultats de cette lecture.** La réponse de cette requête ne mesure ni le catalogue total de Jobicy ni les embauches sur le territoire. Elle ne permet pas d’estimer un rendement mensuel. La recommandation est de réserver ce fournisseur au complément distant et de privilégier les employeurs locaux pour le socle du catalogue.

## Autorisation et périmètre

Vérification le 29 décembre de la [documentation officielle](https://jobicy.com/jobs-rss-feed), notamment accès public, schéma de réponse, règles de bon usage §12 et FAQ §14. Le fournisseur autorise les applications commerciales, l’agrégation, l’indexation, les résumés et le stockage avec synchronisation. La source doit être visible, l’URL Jobicy de l’annonce conservée sur l’offre gratuite et les offres indisponibles retirées du catalogue actif. Ne jamais présenter une annonce partenaire comme celle de Jobly. Les analyses dérivées autorisées ne justifient aucun traitement de données de candidats. Aucun droit d’exploitation d’un visage, de la voix, d’une marque ou d’un logo ne découle du contrat de données.

L’API publique admet une requête sans clé, de 1 à 100 résultats. Quota publié de 30 requêtes par seconde et par IP, commun aux points d’entrée Jobs. La lecture s’est limitée à un GET sans authentification, sans redirection, sans pagination ni nouvelle tentative. Aucun contournement, plan payant, stockage de réponse brute, CV, clic ou contact. L’essai n’ajoute aucun connecteur actif au produit.

## Résultat observé

- [Source privée 917c2bee](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/917c2beee386508526f5b4399c06042f4d2d4ae3/candidats/jobly/audit16/suite/jobicy.py) et [action Jobly 52487752342](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52487752342). Démarrage du GET le 29 décembre à 09 h 07 min 14 s UTC.
- Hôte `jobicy.com`, chemin `/api/jobs?count=20&tag=cameroon,cameroun,douala,yaounde,africa`. Paramètre de recherche textuelle, pas un filtre géographique probant. Réponse HTTP 200, 18 entrées, aucune autre page signalée pour cette requête. Fenêtre annoncée de sept jours et retard de publication de trois heures.
- [Reçu minimal](compteurs-jobicy.json). SHA-256 du corps initial `1534c69298741f1b453ea675c710d46a3b017d98912a9ca5df4b2ea6fbc2e433`. SHA-256 du reçu récupéré en privé `68a9d1772a4b23751fa5e047687c8d91c69d96e568e1123b16864a5a9610bd16`. Les contrôles temporaires ont été retirés de la branche de recette au commit `34af2ec84f9c0dccd7e5f3be368e0aa52bce216a`.

| Étape | Nombre | Interprétation |
| --- | ---: | --- |
| Objets retournés | 18 | Ni stock mensuel ni nombre de postes |
| Identifiants et liens originaux valides et distincts | 18 | Déduplication technique sur cette page |
| Doublons techniques | 0 | Ne prouve pas l’absence de republication ailleurs |
| Lieu de travail local CM prouvé | 0 | Un flux de télétravail ne donne pas ce renseignement |
| Télétravail explicitement ouvert au CM | 0 | Aucune référence admissible dans le champ jobGeo selon la règle conservatrice |
| Sans preuve CM, premier motif exclusif | 18 | Aucune répartition inventée entre les pays ou les motifs secondaires |
| Présélection pour vérification | 0 | Aucun identifiant à conserver ou à présenter |

Le filtre considère les localisations distantes explicitement libellées Cameroun, Cameroon ou CM dans une liste structurée. Une expression restrictive ambiguë, un nom dans la description, la langue, une portée continentale ou mondiale ne suffisent pas. Les seuls renseignements conservés sont les compteurs et les empreintes. Le motif géographique étant éliminatoire pour ces 18 entrées, le test ne déduit rien sur la validité des échéances, la disponibilité ou les doublons métier de ce lot. La règle ne remplace pas une future validation d’offre par l’employeur.

Le connecteur de laboratoire vérifie les identifiants, l’URL HTTPS de la fiche Jobicy, le type d’emploi, la date de publication, l’échéance, le titre, l’employeur et les possibles republications. Sur fixtures, 19 variantes négatives plus attribution et lien inchangé, admissibilité explicite en français et anglais, doublon et possible republication. Une présélection reste soumise à revue. Aucune ingestion, candidature native ou attribution d’un emploi local. Les options de longueur à 60 caractères et de date de clôture absente restent au laboratoire. Le seuil de 300 nouvelles offres admissibles par pays sur 30 jours reste non établi.

## Dossier de partenariat proposé, sans envoi

| Interlocuteur potentiel | Objet précis à soumettre après autorisation | Conditions de passage |
| --- | --- | --- |
| [FNE, service employeurs](https://fnecm.org/employeurs) et [mesures d’appui](https://fnecm.org/mesures-appui-entreprises) | Chercher une convention de référencement des seules annonces autorisées, avec flux de fermeture et renvoi au FNE. Le FNE garde la mise en relation. | Accord écrit sur la diffusion mobile commerciale, provenance et champs. Aucune extraction de profil, aucun accès à l’espace employeur. |
| [CCIMA](https://ccima.cm/la-ccima-en-bref/) et employeurs volontaires | Proposer un pilote de dépôt direct bilingue par les entreprises des dix régions. L’organisation peut relayer le dispositif sans céder son fichier consulaire. | Mandat par employeur et par annonce. Identité et pouvoir de publication vérifiés. Droits de candidature, gestion de CV et logos consignés distinctement. |
| [MinaJobs, piste historique de syndication](https://www.minajobs.net/rss) | Demander confirmation du flux actuel, des pays et des langues, du cache, de la traduction et des liens permis pour une application commerciale. | L’ancien lien et la visibilité des pages ne valent pas accord. Aucune activation tant que les conditions ne sont pas établies. |

Le [MINEFOP](https://minefop.gov.cm/fr/organisation/minefop/direction-de-la-regulation-de-la-main-duvre/) décrit la compétence de la direction chargée de l’agrément et du suivi des organismes privés de placement. Faire distinguer l’édition de liens et une éventuelle activité de placement avant extension. Aucun agrément n’est présumé.

Données minimales à convenir pour un pilote local — référence stable de réquisition et d’employeur, identifiant de source, langue, titre, commune et région, lieu effectif ou liste des pays admis à distance, type d’emploi, première publication, échéance, dernier contrôle, fermeture et URL source. Séparer la licence d’affichage, les champs éditables, la durée de cache, les analyses autorisées et le droit explicite de candidature native. Demander les modalités de retrait, les quotas et le traitement des corrections. Aucun logo ou contact personnel requis.

Bilan futur par source, région et langue — captées, distinctes, autorisées, admissibles, consultables, publiées et clôturées, avec un premier motif exclusif par rejet. Dédupliquer les republications d’une même réquisition, mesurer les nouvelles éligibles sur 30 jours séparément du stock, puis dédupliquer au niveau continental. Les 16 200 crédits pays visés ne sont pas automatiquement 16 200 réquisitions continentales uniques.
