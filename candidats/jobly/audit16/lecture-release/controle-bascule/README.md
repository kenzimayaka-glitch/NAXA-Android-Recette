# Jobly · contrôle de bascule du 29 décembre 2026

**Décision de maintien de la production existante.** L’autorisation de publication visait exclusivement le [correctif GET](../lecture.patch) selon le [plan de bascule](../bascule.md). Deux conditions nécessaires ne sont pas vérifiées. Le client installé ne sait pas sortir de l’état « pays à sélectionner » et le droit de présenter les descriptions intégrales des onze offres camerounaises fraîches n’a pas été établi. Le changement n’a donc pas été promu.

## Preuve de la révision

Le domaine jobly-c0651.vercel.app sert toujours le déploiement `dpl_HKpSLy5vZ3Y13tyG5s6r595RMS8K` du projet Jobly, READY sur [bcae0956](https://github.com/kenzimayaka-glitch/Jobly/blob/bcae09566a22b1ff059bb1913c1cae5d20bafc8e/app/api/jobs/route.ts) au second contrôle à 2026-12-29 11:47:35 UTC. La vérification du domaine et de la route a précédé les essais. La requête anonyme de contrôle avec localCountry=CM a renvoyé HTTP 401, conformément à la protection de session. Aucune requête authentifiée sur un compte personnel.

Les fichiers lecture.patch et retrait.patch ainsi que les empreintes avant et après correspondent tous aux valeurs du dossier 3e5dd40f. [Jobly Actions 52513831345](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52513831345) a appliqué le patch dans la copie de travail du commit exact, contrôlé que seul app/api/jobs/route.ts changeait puis vérifié le retour à l’identique par git apply, cmp et git status. [Empreintes, mesures et journal filtré](preuves.json) · [banc de comparaison](compat.mjs). Le workflow temporaire a été retiré.

Le projet Hobby est protégé pour les prévisualisations. La cible générique de prévisualisation partage sa configuration Supabase avec la production. Les configurations de test distinctes sont limitées à d’autres branches. Ce contrôle porte sur les cibles des variables, sans déchiffrement. Aucune prévisualisation connectée n’a été créée sur cette branche. Aucun autre environnement, droit, domaine ou chantier n’a été modifié.

## Comparaison à données identiques

Le banc charge la route de la révision Vercel, sa version corrigée et la fiche GET inchangée, en substituant des profils, la couche de données et les appels annexes. Il ne modifie pas le dépôt de livraison. Les requêtes du code 15 et du Web sont reproduites par leurs paramètres. Aucun rendu de téléphone, requête de collecte ou test réel de compte n’est revendiqué.

| Cas | Observation synthétique |
|---|---|
| Profil CM reconnu | Mêmes identifiants avant et après sur les requêtes de l’APK Jobly code 15 et du Web. |
| Pays absent | Le total de 602, dont 600 annonces étrangères et 2 internes sur ce jeu, devient zéro avec selectionRequired=true. C’est le refus voulu du repli mondial. |
| Choix CM du code 16 | 24 identifiants CM distincts sur deux pages de 20 puis 4. Aucune offre retirée ou échue. Une fiche consultée sans date limite et sans dépôt autorisé. |
| Marché incohérent | Hors session 401, pays invalide ou doublé 400, rôle Recruteur 403, pays contraire au profil 409. |
| Cartes af2 | Identifiants du flux interne préservés, carte Himalayas inchangée, renvoi RemoWork préservé et extrait limité à 300 points de code. Pas de carte partenaire en deuxième page. |

**62 assertions réussies** dont 27 comparaisons, 20 sur le choix et la fiche et 15 sur les cartes. Le succès de la comparaison démontre aussi le risque. Le [client installé](https://github.com/kenzimayaka-glitch/Jobly/blob/70da9f4e3c94ba5f26eead9f9cc36a6d0a75923f/apps/android/app/src/main/java/com/jobly/android/Desk.kt#L109) envoie page, limite et éventuellement la recherche. [Sa liste](https://github.com/kenzimayaka-glitch/Jobly/blob/70da9f4e3c94ba5f26eead9f9cc36a6d0a75923f/apps/android/app/src/main/java/com/jobly/android/JoblyDeskActivity.kt#L344) lit jobs sans traiter selectionRequired. Le [Web actuellement servi](https://github.com/kenzimayaka-glitch/Jobly/blob/bcae09566a22b1ff059bb1913c1cae5d20bafc8e/components/JoblyOfferFeed.tsx#L192) distingue recherche locale, Afrique et pays ciblés, sans prendre en charge le choix local transitoire. Les pays ciblés ont leurs propres droits. Le [client candidat 16](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/b37b330bc6458861cf7101b0aa0ba45dc07ad496/candidats/jobly/apps/android/app/src/main/java/com/jobly/android/Desk.kt#L112) possède cette capacité. Aucun nombre de comptes réels concernés n’a été mesuré.

## Diffusion et suite

La [réponse proposée](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/b37b330bc6458861cf7101b0aa0ba45dc07ad496/candidats/jobly/app/api/jobs/route.ts#L212) inclut le descriptif et les données structurées. Le relevé agrégé à 11 h 47 UTC donne 489 lignes emploi CM, 105 actives, 11 fraîches dont 10 sans échéance et 5 marquées prêtes, zéro publication fraîche datée sur 30 jours. Les 11 se répartissent entre Emplois Cameroun (9), JobInfoCamer (1) et Africarrières (1). Les indicateurs techniques de collecte, le drapeau de candidature et le fait que certaines fiches soient déjà servies ne prouvent pas un droit de rediffusion.

Le [dossier des partenaires](../../renouvellement/partenariats.md) contient des brouillons non envoyés. Les [conditions JobInfoCamer](https://jobinfocamer.com/terms-of-use) consultées ne documentent pas de licence accordée à Jobly pour cette rediffusion. Le contrôle agrégé des noms des trois éditeurs dans PartnerAgreement n’a trouvé aucune correspondance. Ce résultat ne permet pas d’écarter un contrat archivé ailleurs ou sous une autre raison sociale.

Avant promotion, établir pour chaque source les champs et modalités autorisés ou limiter les fiches à ce qui est licitement présentable. Prévoir la prise en charge du choix local par les clients concernés avant de leur imposer cette réponse ou qualifier un autre contrat compatible avec eux. Ne pas rétablir le mélange des marchés. Ces changements éventuels excèdent le patch approuvé. Recontrôler la préimage et la révision active lors de la reprise.

Aucune nouvelle annonce, activation, modification de quota ou de date, migration, candidature, signature ni émission FCM. Aucun retrait de production nécessaire. La cible de 300 nouvelles publications admissibles par marché reste ouverte.
