# Où sont passées les offres du Cameroun ?

**Le stock de plus de 200 est documenté.** La perte de visibilité vient surtout du non-renouvellement et de l’âge des annonces. Aucune suppression d’ID n’a été constatée dans les cohortes sauvegardées que nous avons rapprochées. La base ne permet pas de garantir l’exhaustivité de toutes les écritures passées.

Relevé JOBLY-PROD du 29 décembre 2026, repère de fraîcheur à 10 h 11 min 10 s UTC. Requêtes agrégées de lecture seule, sans données de compte. La date de calcul est fixe. Les tables ont été lues successivement, sans gel de production. [Résultats agrégés](historique-agrege.json) · [Requêtes de contrôle](historique-lecture.sql) · [Registre et capacité](sources-CM.md).

## Preuves historiques

| Périmètre | Constat | Limite |
|---|---|---|
| Sauvegarde jobs_backup_20260929 | 28 enregistrements emploi dont 4 actifs alors. Les 28 ID existent encore et sont maintenant classés CM. Aucun n’est frais | Table partielle sans countryCode |
| [Audit du 3 octobre conservé dans le rapport de novembre](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/docs/africa-audit.md) | CM 272 actifs, 194 sans date source, 78 visibles reconstitués, 169 prêts selon le drapeau d’alors | 26 échéances dépassées dans le stock. La règle d’affichage historique diffère de celle d’aujourd’hui |
| Actualisation du 2 novembre dans le même document | 5 100 lignes actives dans le monde, 207 prêtes. Les trois sources opérationnelles n’avaient déjà pas d’horodatage de succès | 207 n’est pas un décompte de candidatures ou d’offres visibles CM |
| Sauvegarde JobP1QualityCorrectionsBackup du 5 novembre | 307 instantanés CM de type EMPLOI avec isActive vrai, 307 ID et 307 URL distinctes à l’époque. 307 ID conservés, 264 inactifs et 43 actifs à présent, zéro frais sur ces 307 | Plusieurs instants entre 13 h 45 et 16 h 53 UTC. Les lignes touchées par cette intervention ne constituent pas un recensement complet |
| Neuf sauvegardes de correction P1 | Aucun ID manquant sur les neuf jointures à Job, y compris la table SourceGone | Cohortes qui se recoupent. Ne pas additionner les tables |
| Relevé du jour | 105 actifs CM et 11 frais, soit 167 actifs et 67 visibles de moins que les compteurs du 3 octobre | Comparaison de stocks, règles et contenu différents. Aucune conclusion sur l’écran d’un utilisateur particulier |

Sur les 307, les motifs historiques exclusifs sont 156 dates estimées trop anciennes, 80 échéances dépassées, 10 cumulant les deux, 9 pages sans emploi, 1 URL canonique en double et 51 contacts de candidature récupérés. Les 43 restés actifs appartiennent au dernier groupe. Tous ont dépassé leur fenêtre. Ces motifs n’expliquent pas à eux seuls chaque changement de statut ultérieur.

## Entonnoir actuel

| Étape | Ensemble | CM |
|---|---:|---:|
| Job, emploi ou type nul | 7 427 | 489 |
| URL sources distinctes après retrait des espaces de bord | 7 383 | 465 |
| Inactives | 5 998 | 384 |
| Actives | 1 429 | 105 |
| Échéance passée parmi les actives, testée en premier | 33 | 0 |
| Publication source hors de deux mois calendaires après cette exclusion | 230 | 80 |
| Date estimée hors de 30 jours | 429 | 14 |
| Actives fraîches avant droits, filtres et pagination | 737 | 11 |
| Fraîches avec contenu normalisé non nul | 737 | 11 |
| Fraîches marquées applicationReady | 56 | 5 |
| Fraîches avec publication source sur 30 jours | 366 | 0 |
| Fraîches avec création en base sur 30 jours | 365 | 0 |

Les 7 481 lignes tous types comprennent 54 autres opportunités. 724 lignes fraîches ont un pays sur 18 codes distincts, 13 n’en ont pas. La table RecruiterJob ne contenait aucun poste publié et prêt créé depuis 62 jours. Un élément distant du pilote CM a l’état READY, séparé du stock Job. Il n’est crédité ni comme recrutement local ni comme nouvelle offre sans preuve autonome.

Les 489 ID CM ont autant de clés techniques (source + référence externe, sinon URL, sinon ID). 24 URL apparaissent deux fois, dont cinq associées à une ligne encore fraîche. Les 11 fraîches ont 11 URL et 11 groupements titre, entreprise et lieu distincts. Aucune n’a d’empreinte de contenu exploitable et seulement six ont un ID d’entreprise. L’unicité métier intersites reste donc à vérifier. Les 11 sont marquées non distantes, dix sans échéance connue et une avec échéance future. Les six sans drapeau de candidature restent visibles selon la règle source seule. Rouvrir le contrôle d’authenticité et de licence avant toute rediffusion. Ne jamais considérer le drapeau comme preuve d’un envoi possible.

## Distinguer collecte, présentation et personnalisation

1. Le registre de code contient treize lignes explicites actives limitées au CM, dont les quatre portails historiques. Les trois entrées JobSource sont actives et READY (FNE, RSS, ONU), sans mise en file, exécution ou succès horodaté. DiscoveryRun est vide. Ni ces champs ni un statut de registre ne prouvent une désactivation volontaire, une licence ou une collecte réussie.
2. La planification découverte active à la minute 15 toutes les six heures a 28 exécutions en sept jours. Le dernier statut cron réussi à 06 h 15 ne valide pas le travail HTTP. Les [preuves de 00 h 15](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/465f8787c1c7ee0aa3fa95fc4183d1b23e44f8b1/recettes/jobly/observatoire/2026-12-29/discover-0015-utc.md) et [06 h 15](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/28f6b774a6f34e7358bbe4d58fb6fdd8d1aec270/recettes/jobly/observatoire/2026-12-29/discover-0615-utc.md) indiquent zéro création. HTTP 546 au premier passage, statut HTTP inconnu au second.
3. En parallèle, 287 captures toutes provenances sur sept jours, dont 270 en quarantaine MAX_PROCESS_ATTEMPTS et 17 traitées. 162 lignes du pipeline READY mises à jour ne sont pas 162 nouvelles offres. Aucune capture sur 30 jours parmi les clés historiques CM ou libellées Cameroun/CM testées, certaines ayant une portée multinationale. Aucune ligne CM créée depuis le 5 novembre. Dernière date source CM conservée parmi les fraîches le 4 novembre. Les historiques de dernière observation ne renouvellent pas la première publication.
4. Le [processeur GitHub](https://github.com/kenzimayaka-glitch/Jobly/blob/177878a2c83ba30cb69a0fc07260a0f2e6ba6ebb/.github/workflows/africa-harvest-processor.yml) traite des captures déjà en attente. La lecture directe de la fiche de workflow a été refusée par le connecteur GitHub (HTTP 400, endpoint non autorisé). La consultation par commit identifie deux exécutions planifiées réussies [52445099406](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52445099406) et [52390549243](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52390549243), dont cinq partitions réussies dans la première. Les partitions 02 et 05 comprennent les principales clés CM. Aucun débit d’acquisition ne s’en déduit.
5. [Route étudiée](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/app/api/jobs/route.ts) et [fraîcheur](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/supabase/functions/_shared/job-freshness.ts). La requête locale avec pays CM résolu lit ce marché par pages de 500 avant classement. Afrique exclut le marché local, la sélection de pays est soumise aux droits. Sans pays local reconnu, le repli lit les 600 actifs les plus récemment créés tous types. Leur date la plus ancienne est le 5 novembre à 12 h 20 min 30 s UTC, 48 s après la dernière création CM. Ce repli contient exactement zéro CM. Le score de 50 % sert au compteur de correspondances. Contrat, lieu, mot-clé et télétravail peuvent réduire les résultats. Aucun profil n’a été lu et la révision déployée n’est pas certifiée par cette analyse.

## Correction et restauration sous contrôle

- **Zéro réactivation immédiate.** Sur les 384 inactives, 122 à échéance dépassée, 252 trop anciennes sur date estimée, 9 trop anciennes sur date source. L’unique autre ligne est signalée NON_INDIVIDUAL_LISTING_PAGE dans QualityEvidenceBackup malgré un statut de qualité courant ok. Conserver son exclusion. Ne restaurer un ID que sur preuve d’une erreur de désactivation, source individuelle autorisée, employeur, lieu, date d’origine, ouverture et absence de doublon confirmés. Laisser les candidatures et historiques en place. Aucun candidat actuel ne remplit ces conditions.
- Pour distinguer écran vide et offre inaccessible, tester séparément sur banc un pays absent, CM déclaré, Afrique et ciblage autorisé. En l’absence de pays, proposer de le préciser sans en inventer un. Conserver le périmètre autorisé. Vérifier dans la version réellement déployée la présence de la pagination locale avant d’attribuer un incident à ce repli.
- Corriger en priorité le renouvellement. Garder le découpage borné 8dcae2b9 isolé. Avant toute activation, comparer versions de registre, migrations et checkpoints, valider le périmètre source par source, puis avec accord distinct vérifier sur un seul lot CM autorisé les compteurs de lecture, extraction, rejet, écriture nette et visibilité liste/fiche. Désactiver uniquement le lot à la première anomalie, restaurer le pointeur précédent et reprendre au dernier curseur validé. Ne pas modifier le cron, les historiques ou les dates. Maintenir les seuils expérimentaux en laboratoire.
- Traces à conserver dans la [base Jobly](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b) sous supabase/functions/discover-jobs (source-registry, index, discovery-window), job-harvest-ingest, job-harvest-process, scripts/jobly-harvest-plan.mjs, jobly-harvest-cycle.mjs et les migrations 20260928233000, 20260929035500, 20260929192739, 20260930173500, 20261229021500. Leur présence dans Git ne vaut pas application en production.
