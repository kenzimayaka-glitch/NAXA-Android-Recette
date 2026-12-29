# Jobly 0.1.15 · lecture locale et confirmation d’un lot

**Candidat privé non signé** · com.jobly.android · code 16 · branche jobly/cumulatif-native-20261229

[Manifeste du cumul](../../manifest.json) · [Preuves et empreintes](preuves.json) · [Situation au Cameroun et limites des droits](catalogue.md) · [Préparation et retour arrière](bascule.md) · [Adaptateur de notification isolé](../../../../laboratoire/jobly/notifications-fid-v2-20261229/README.md)

## Problème corrigé

Un marché local non résolu pouvait présenter une tranche mondiale de 600 lignes. Le [relevé agrégé](observations.json) y trouve zéro entrée camerounaise malgré onze fiches CM passant le critère de fraîcheur. La route et le client du cumul exigent un choix explicite de recherche en l’absence de pays reconnu. Le marché est appliqué en amont de la pagination. Le score ne prouve pas le droit de candidater. Cette correction ne renouvelle pas le stock.

La route de liste déduisait la possibilité de postuler de la présence de coordonnées ou d’une URL. Cette règle donnait deux réponses fausses sur le banc. Une annonce de découverte avec URL générique pouvait être promue. Une annonce interne acceptant les dossiers via Jobly pouvait être déclassée. La liste utilise maintenant le booléen enregistré, comme la fiche. Les contrôles à la préparation et à la confirmation restent indispensables. Aucune adresse ni URL nouvelle n’est fabriquée.

Le point de départ public du cumul est [2fe020b1](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b). Le déploiement Vercel observé contient déjà les cartes af2. Le candidat réconcilie la route avec cette évolution et conserve les dépendances de lecture correspondantes. Une sélection ponctuelle ne débloque pas le cache partenaire d’un autre pays. Les cartes restent attribuées et hors des compteurs d’offres internes. L’extrait RemoWork est borné à 300 points de code Unicode.

## Contrat effectivement exécuté

Le banc charge les gestionnaires TypeScript GET de liste et de fiche, POST de contrôle du lot et POST de préparation et confirmation. Les appels réseau sont interdits. Le profil, la table de données, les quotas, le calcul de score, les pièces et la procédure d’écriture sont simulés. L’exercice vérifie le contrat des routes, sans écriture réelle en base. Les réponses sont créées par les routes puis copiées dans les seules ressources de l’instrumentation Android. Le client consomme ces réponses via un transport de recette. Il ne s’agit pas d’une session HTTPS ni d’un test de candidature externe.

- Le dossier synthétique contient deux postes de recruteur et une annonce consultable à la source. Le banc compare les décisions liste et fiche, vérifie les missions, le pays et les dates, refuse les confirmations sans consentement avec HTTP 409, et contrôle la relecture des deux références simulées. L’appel de lot ne contient que deux candidatures possibles.
- Sur émulateur, le banc visite la liste, ouvre la fiche de découverte et revient à la liste. La revue de lot utilise les trois éléments de la réponse dans le composant de confirmation. L’ouverture du récapitulatif est commandée par le banc. Ce test n’atteste pas une nouvelle sélection manuelle des trois cases ni une réception par un employeur.
- Les résultats cumulés des autres campagnes sont conservés. Le rapprochement de 117 destinations et 157 repères est statique. Les 255 assertions antérieures n’ont pas été rejouées. La vérification concerne la modification de contrat et sa compatibilité avec la version déployée.

## Exécutions Jobly Actions

[52508891217](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52508891217) sur [11444952](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/114449522c51383aa1d62ba2eda950ade254e83a/candidats/jobly) a validé 52 contrôles du contrat et assemblé la Release. L’exécution entière a échoué. Le test a demandé un défilement sur la commande fixe de confirmation à la ligne 880 sur les deux API. Les images précèdent cet échec. Le contrôle corrigé exige que la commande soit affichée avant de l’actionner. Il conserve les assertions sur les reçus et le renvoi externe.

[52511589099](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52511589099) a réussi sur le [cumul privé b37b330b](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/b37b330bc6458861cf7101b0aa0ba45dc07ad496/candidats/jobly). Le banc a validé **52 assertions du contrat et 56 de compatibilité af2** sans appel réseau applicatif. Les deux contrats ont été confrontés à la route finale. Les contrôles af2 portent notamment sur l’absence de privilège par sélection ponctuelle, la première page, les filtres, l’attribution, la longueur de l’extrait, le marché et le retrait des cartes périmées. Deux scénarios instrumentés sur chacun des deux émulateurs, soit **4 réussites sur 4**.

| Scénario | API 26 | API 35 | Résultat vérifié |
|---|---|---|---|
| localContract | Réussi | Réussi | Liste CM, fiche sans dates, source, retour et revue. Deux reçus synthétiques, une finalisation externe, aucun POST pour la source externe. |
| handoff | Réussi | Réussi | Adaptateur FID hors Release, autorisation avant ouverture et refus de rejeu ou permutation. |

Les deux workflows temporaires ont été retirés. L’arbre du banc Jobly a retrouvé l’empreinte 7c0754aab4860676e63b02641a6923e42da705c6. Les objets de preuve sont dans le dépôt privé.

## Fiche sur Android

[Android 8, API 26](connectedLocal-26.png) · [Android 15, API 35](connectedLocal-35.png) · [dimensions, empreintes et révision](images-52508891217.json)

![Fiche synthétique locale sous Android 8](connectedLocal-26.png)
![Fiche synthétique locale sous Android 15](connectedLocal-35.png)

Images PNG du banc Compose autorisé, en français, en mode clair, en haut de la fiche défilante. Même intitulé, CDD, localisation Douala, deux mentions distinctes pour les dates inconnues, deux missions, profil et conditions dépliables. Le renvoi source est vérifié après défilement. Aucune information issue d’une candidature réelle. La protection de capture du produit est inchangée.

## Release et limites

La Release non signée contrôlée pèse **121 027 802 octets**. SHA-256 `1f7d3f9ab40c877fb3dc76789574dc6b8dac6d48d3634473d3e0bfa29f49062f`. Vérifications du paquet et de la version, minSdk 24, targetSdk 36, lanceur, permission Internet, absence de mode débogable, intégrité ZIP et contrôles ciblés d’origine et de marqueurs de laboratoire. Assemblage sans entrée de configuration FCM. L’APK transitoire n’est pas livré ni conservé. L’empreinte concerne ce seul fichier, elle ne prédit pas celle d’un fichier signé. Les tests instrumentés utilisent un APK de banc distinct.

Les sources de fabrication Android sont inchangées entre cet assemblage et le cumul final. Les modifications ultérieures portent sur les tests et la compatibilité serveur. Le contrôle de l’intégrité repose sur la comparaison des empreintes Android hors androidTest avec une même base. Aucun changement de dessin de l’authentification, de J’IA, de photo, de clé ou de code 15. Le raccordement distant des avis, le renouvellement du catalogue, les autorisations de contenu et de voix, J-075 et la signature restent distincts. Aucune publication au titre de cette passe.
