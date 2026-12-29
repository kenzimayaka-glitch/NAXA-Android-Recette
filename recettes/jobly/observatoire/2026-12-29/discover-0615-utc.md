# Jobly — comparaison des deux passages naturels du 29/12/2026 (UTC)

Lecture agrégée de JOBLY-PROD à 2026-12-29T06:42:22.316326+00:00, sans mutation ni déclenchement de collecte. Fenêtre 06:15–06:25 UTC intégralement passée. Référence 00:15 : [relevé initial](discover-0015-utc.md), observé à 00:22:38 UTC (fenêtre initiale partielle).

- Cron job 1 / run 407, 2026-12-29T06:15:00.254951+00:00 → 2026-12-29T06:15:00.364846+00:00, succeeded (dispatch de découverte uniquement). La collecte quotidienne n'est pas observée dans cette fenêtre ; aucun quota de collecte consommé n'est démontré.
- pg_net : un groupe agrégé d'une réponse ; **code HTTP et catégorie non restitués** en raison d'une collision d'alias dans l'agrégat. Pas de nouvelle lecture supplémentaire, ni affirmation HTTP 546 pour 06:15. Le relevé initial avait une réponse 546 / WORKER_RESOURCE_LIMIT, attribuable seulement par corrélation temporelle.
- Zéro création, mise à jour d'existant, ligne inactive touchée, normalisation, capture/traitement harvest, pipeline ou DiscoveryRun. Aucune fermeture démontrée. Stock inchangé : 1 429 actifs stockés, 380 avec date de publication source sur les 30 derniers jours, aucune publication pendant la fenêtre. Cameroun : 105 actifs stockés, 0 publication 30 j, zéro nouvelle ligne.
- 39 identités distinctes (hash de contenu, sinon clé source+externalId, sinon identifiant interne) satisfont le proxy actif + publication source dans les 30 jours + pas d'échéance passée + applicationReady, somme par pays et UNKNOWN. Ce proxy ne certifie ni droits de diffusion, ni première publication, ni visibilité effective et ne doit pas servir à déclarer 39 offres éligibles commerciales. Aucune offre fraîche traçable au passage 06:15 : aucun test Talent ni compte requis.
- Comparaison : deux passages observés sans création ni normalisation. L'objectif 300 offres nouvelles distinctes mensuelles/pays (priorité CM) n'est pas atteint. Conserver la piste du correctif de segmentation du budget worker déjà préparé, pas de lancement ni déploiement dans ce mandat.

| Pays | Créées | Modifiées | Inactives touchées | Normalisées | Stock actif | Publiées 30j | Proxy distinct prêt 30j | Proxy distinct prêt fenêtre |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| AO | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| BF | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| BI | 0 | 0 | 0 | 0 | 2 | 0 | 0 | 0 |
| BJ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| BW | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| CD | 0 | 0 | 0 | 0 | 109 | 0 | 0 | 0 |
| CF | 0 | 0 | 0 | 0 | 39 | 0 | 0 | 0 |
| CG | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| CI | 0 | 0 | 0 | 0 | 34 | 0 | 0 | 0 |
| CM | 0 | 0 | 0 | 0 | 105 | 0 | 0 | 0 |
| CV | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| DJ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| DZ | 0 | 0 | 0 | 0 | 6 | 0 | 0 | 0 |
| EG | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| ER | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| ET | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GA | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GH | 0 | 0 | 0 | 0 | 31 | 0 | 0 | 0 |
| GM | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GN | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GQ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GW | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| KE | 0 | 0 | 0 | 0 | 129 | 0 | 0 | 0 |
| KM | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| LR | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| LS | 0 | 0 | 0 | 0 | 20 | 0 | 0 | 0 |
| LY | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| MA | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| MG | 0 | 0 | 0 | 0 | 31 | 0 | 0 | 0 |
| ML | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| MR | 0 | 0 | 0 | 0 | 17 | 17 | 3 | 0 |
| MU | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| MW | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| MZ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| NA | 0 | 0 | 0 | 0 | 2 | 0 | 0 | 0 |
| NE | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| NG | 0 | 0 | 0 | 0 | 79 | 4 | 4 | 0 |
| RW | 0 | 0 | 0 | 0 | 45 | 0 | 0 | 0 |
| SC | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SD | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SL | 0 | 0 | 0 | 0 | 12 | 0 | 0 | 0 |
| SN | 0 | 0 | 0 | 0 | 449 | 185 | 8 | 0 |
| SO | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SS | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| ST | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SZ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| TD | 0 | 0 | 0 | 0 | 6 | 0 | 0 | 0 |
| TG | 0 | 0 | 0 | 0 | 116 | 109 | 0 | 0 |
| TN | 0 | 0 | 0 | 0 | 2 | 0 | 0 | 0 |
| TZ | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| UG | 0 | 0 | 0 | 0 | 70 | 0 | 0 | 0 |
| UNKNOWN | 0 | 0 | 0 | 0 | 14 | 13 | 13 | 0 |
| ZA | 0 | 0 | 0 | 0 | 101 | 52 | 11 | 0 |
| ZM | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| ZW | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |

Aucune URL de source, contenu d'offre, valeur secrète, adresse ou donnée personnelle archivée. Les chiffres ne distinguent pas une fermeture historique sans audit de transition.