# Jobly · Diagnostic des refus et de la visibilité Talent au Cameroun

Audit en lecture seule de [Jobly 2fe020b1](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b), incluant le delta 8dcae2b9. Expérience privée sans configuration active. Aucun fournisseur, service, cron, client réel ou base de production sollicité. Ce document ne constate aucun déploiement.

## Ce que les deux passages établissent

Le [relevé privé à 06:42 UTC](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/28f6b774a6f34e7358bbe4d58fb6fdd8d1aec270/recettes/jobly/observatoire/2026-12-29/discover-0615-utc.md) distingue l’envoi du cron de l’achèvement du worker. Le 546 à 00:15 est corrélé dans le temps, la première fenêtre est partielle et le statut HTTP à 06:15 demeure inconnu. Deux passages sans création, normalisation, capture ou DiscoveryRun observé. On ignore combien de documents ont atteint les filtres. La sélection du Talent intervient après l’écriture. Elle ne peut expliquer à elle seule l’absence d’écritures. Ne pas transformer un compteur manquant en zéro rejet.

1 429 actifs stockés dont 380 datés source sur 30 jours, au Cameroun 105 dont **0** daté source sur 30 jours. Ces 105 ne sont pas un décompte de fiches visibles. Le proxy continental de 39 exigeant applicationReady n’est ni le stock accessible ni le flux dédupliqué. Aucun gain réel attribuable à une relaxation n’est mesurable. Sur ce stock CM, aucune des 300 premières publications datées visées n’est démontrée. Le flux historique de toutes les entrées, fermetures comprises, exige un journal distinct.

Le registre `docs/qualification/JOBLY-CM-DROITS-20261229.tsv` liste 55 couples CM. Les 55 refusent l’écriture Job, dont 4 usages ouverts sous conditions. FNE est techniquement actif et sans concession établie. Un flux de présentation, une clé, un statut actif, un accès public ou robots ne valent pas licence d’ingestion. Les essais ci-dessous n’utilisent que des objets synthétiques hors réseau, un registre de droits et les seules dates de sept entrées historiques déjà versionnées, toutes échues, hors CM. Aucune de ces sept entrées ne rejoint la simulation CM.

## Matrice des décisions observées dans le code

Les chemins des fonctions partent de `supabase/functions/`. Les numéros de ligne correspondent au commit audité. Conserver des compteurs distincts par filière, pays et source. Une tentative de source, une URL et une réquisition ne partagent pas de dénominateur.

| Étape et fichier | Filtre ou décision effective | Conclusion |
|---|---|---|
| Découverte, discover-jobs/source-engine.ts 73–104, index.ts 189–223 et discovery-window.ts 10–53 | Active, activée, définition valide, pays, URL disponible, HTTPS, sans rendu, hors quatre clés suspendues, créneau RPC valide. Deux sources par invocation au maximum, 36 s globales et 15 s par source avec réserves, six éléments CM ou quatre ailleurs par tranche. | Séparer indisponibilité de fenêtre, source hors périmètre, temps et réponse HTTP des refus de contenu. Le plan technique ne remplace pas le contrôle des droits. |
| Acquisition, discovery-window.ts 57–157 | API/RSS jusqu’à 4 096 lignes, URL sûre, canonique et distincte, curseur et huit identités récentes. HTML de même origine, robots, statut 200, 404/410 en détail ignorés, 429 en pause, réponse bornée à 640/384 ko, 512 liens, profondeur 15. Reprise au détail non terminé. | Distinguer pages non lues, erreurs et doublons, ne pas imputer le reliquat de pagination au filtre. |
| Parse, cm-public.ts 13–22 et 59–81, exhaustive-crawler.ts 132–142, discovery-window.ts 144–147 | Intitulé, texte non vide ≤32 000, type admis, puis titre ≥4 dans le handler. FNE impose forme de l’URL, publication, validité ou limite de candidature la plus proche, lieu et ≥120 caractères. Date camerounaise UTC+1. Le parseur peut rendre AUTRE pour un texte court et null aussi bien pour une date illisible que pour son absence. | L’exception expérimentale exige une preuve indépendante. Les libellés français du parseur peuvent manquer une autre langue, ce qui diffère d’un refus de langue Talent. |
| Déduplication et datation, discover-jobs/index.ts 229–305 et publication-decision.ts 13–32 | Clé source et hash URL, collision URL ou employeur ambigu à revoir. Refus d’inactif, pays en conflit ou sans preuve, date invalide, publication modifiée, échéance prolongée. Identique normalisé touché seulement. Qualité moindre ne remplace pas les données normalisées meilleures. | Une actualisation ou une seconde URL de la même réquisition ne vaut pas une création. Pas de réactivation ni de report de date. |
| Classification, discover-jobs/index.ts 107–133, 247, 275 | Appel d’offres, concours, formation, recrutement insuffisant écartés. Rôle, employeur, signal de candidature et seuil 180 dans la branche de recrutement générique. Le rejet universel sous 180 à la ligne 132 est dans un commentaire contenant des caractères littéraux antislash-n. | Ne pas « baisser 180 » globalement. Un titre court ou ambigu reste à vérifier. Stage et consultance ne comptent pas dans le KPI emploi. |
| Capture distincte, discover-jobs/exhaustive-crawler.ts fin, shadow-crawl.ts 28–58, 105–136 | Sources qualifiées ou explicitement en observation, périmètre pays. Échues, appels d’offres, événements, formations, AUTRE rejetés. Vérification de fraîcheur supplémentaire. Sans contact, la fiche peut être consultable. | Une qualification technique en observation ne crée aucun droit d’écriture. |
| Ingestion, job-harvest-ingest/harvest-core.ts 19–84, 133–155 et recapture.mjs 25–59 | 500 entrées maximum, identité, titre, URL HTTP(S) sans identifiants, pays supporté, dates, fraîcheur, déduplication source + URL. Inchangé, occupé ou revue séparés. Modification admissible sous condition de concurrence et ancienneté conservée. | Aucune réouverture automatique des quarantaines, des échecs ou des expirations. |
| Traitement, job-harvest-process/harvest-core.ts 159–252, 396–442, 498–578 | Maximum 40 par lot, 20 sources, cinq reprises PROCESSING de plus de 20 minutes, trois essais. Contenu obligatoire dont ≥60 caractères, rejet des pages génériques, pays résolu et type supporté. Le lieu fort corrige le pays de boucle. Source + ID externe puis source + URL. | MAX_PROCESS_ATTEMPTS est un épuisement technique, jamais une preuve de mauvais profil. La mise à jour harvest construit isActive vrai sans relire l’ancien état dans cette sélection. Revue obligatoire avant toute reprise d’un inactif. |
| Normalisation et fraîcheur, job-offer-ai-normalize/index.ts 123–128, _shared/job-freshness.ts 28–58 | Le seuil IA de 40 caractères et l’URL concernent la normalisation. Date source + deux mois calendaires ou estimation +30 jours selon filière. Instant limite inclus, futur et dépassement rejetés. | Ne pas compter les estimations dans le flux mensuel. Ni IA ni salaire requis pour la lecture. |
| Liste, app/api/jobs/route.ts 29–47, 59–114, 135–225 | Authentification, quotas, droit multi-pays. Local par pays avant pagination par 500, Afrique hors pays local, pays ciblés selon droits. Si pays local absent, repli global limité à 600. Découverte active EMPLOI ou type nul. RecruiterJob publié, prêt, créé depuis ≤62 jours. Filtres explicites contrat, ville, distant, titre ou entreprise. | Pas de salaire, langue ou contrat obligatoires par défaut. Le profil ordonne les résultats. matchingCount ≥50 est un sous-compteur. La fraîcheur commande la présence avant pagination. La carte distante attribuée reste séparée. |
| Fiche et canal, app/api/jobs/[id]/route.ts 33–95, 144–162 | Fiche découverte inactive ou future indisponible. Hors fraîcheur sans échéance, 404. Archive explicite expirée avec action désactivée. Recruteur publié et frais. Contrat de soumission interne strict. | SOURCE_ONLY ne prouve aucune soumission. PR #192, module _shared/application-readiness.ts inchangé par rapport à 1c0b17fee39bc570873e05427564f9963e2f551a. Le handler découverte stocke sa disponibilité via e-mail, la liste la recalcule via contact ou présence de lien, la fiche reprend le booléen stocké. Vérifier la destination indépendamment avant action. Aucun assouplissement de cette règle. |

## Expérience réversible et oracles

Depuis la racine Jobly exacte ci-dessus, Node 22.18+ ou 24, sans npm ni compte. Copier uniquement les deux modules côte à côte dans le répertoire privé de recette et lancer dans la CI Jobly isolée.

```sh
node --experimental-strip-types --test /chemin/entonnoir/offer-funnel.test.mjs
```

La suite coupe fetch avant le chargement des modules et ne fournit que les réponses HTML statiques dérivées du gabarit de scripts/jobly-discovery-window.test.mjs. Elle exécute réellement discoverSlice sur six fiches témoins, le parseur, publicationDecision, les règles communes de fraîcheur, titres génériques, canaux et recapture. Le reste est une projection de laboratoire, sans exécution de l’API, de Postgres ou d’Android. L’admission des cas synthétiques suppose des justificatifs simulés explicites. Ces indicateurs ne doivent jamais être alimentés par des déclarations libres d’une source. Aucun octroi de licence et aucune publication.

Témoin par défaut. Deux commutateurs indépendants, désactivés en omettant le troisième argument de funnel. **short** teste 60 à 119 caractères si emploi confirmé, rôle précis, employeur et mission vérifiés. **undatedClose** exige en plus la preuve que l’échéance n’est réellement pas indiquée et que le poste reste ouvert. Une date invalide ou une extraction incertaine demeure bloquante. Conserver date de première publication réelle, localisation et pays explicites, refus générique, échéances, authentification, droits et déduplication dans les deux bras. La date de dépôt FNE ne prouve pas à elle seule une date publique de première diffusion. La simulation fournit séparément firstIssue. Le témoin et le candidat ont ces mêmes protections supplémentaires, ils ne reproduisent pas tout le serveur.

| Cas synthétiques attendus sur 38, premier motif terminal unique | Témoin | Deux options |
|---|---:|---:|
| Après acquisition | 35 | 35 |
| Après parse et preuve | 20 | 23 |
| Après déduplication URL et réquisition | 18 | 21 |
| Stock admissible fictif avant requête Talent | 10 | 13 |
| Dont premières publications sur les 30 jours glissants, borne de départ exclue | 7 | 10 |
| Dont locales / distantes explicitement CM sur 30 jours | 6 / 1 | 9 / 1 |
| Visibles pour la requête | 8 | 11 |
| Dont SOURCE_ONLY / DIRECT | 7 / 1 | 10 / 1 |
| Dont score ≥50 | 1 | 1 |
| Soumissions natives | 0 | 0 |

Ces valeurs sont des assertions attendues, à confronter au reçu CI CM_SYNTHETIC_ONLY, jamais des volumes mesurés en production. Les six cas HTML, sous-ensemble de seuils indépendant, doivent passer de 1 à 3 avec la seule longueur, à 2 avec la seule absence d’échéance, à 4 avec les deux. Les données sont délibérément concentrées sur les frontières. Aucune extrapolation à 300 offres par pays ni à 16 200 sur le continent. Dédupliquer chaque réquisition par pays et séparément sur le continent avant tout bilan réel.

## Recommandation

Conserver les paramètres live. Obtenir d’abord des compteurs corrélés de fin de worker, de droits et de lecture par source, sans texte ni identifiant individuel. Puis comparer les deux hypothèses sur un corpus CM autorisé et revu, sans les activer. N’envisager l’ouverture qu’avec zéro erreur de droit, zéro date douteuse, zéro doublon et examen des faux positifs par le propriétaire. Le gain hypothétique de trois fiches synthétiques ne fournit aucun nouveau canal de candidature. Le retour au témoin est testé sur le même corpus. Aucun réglage à restaurer.
