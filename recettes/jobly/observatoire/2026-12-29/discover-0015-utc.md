# Jobly — observation naturelle du 29/12/2026 à 00h15 UTC

Lecture seule, JOBLY-PROD, aucun appel fournisseur ou mutation. Horloge du serveur au relevé : 2026-12-29T00:22:38.437137+00:00. Fenêtre demandée 00:15–00:25 UTC ; relevé effectué avant sa borne de fin, donc résultats limités aux données visibles à cet instant. Le passage naturel est identifiable par cron job 1, run 406 (00:15:00.282909 → 00:15:00.410729 UTC, succeeded). Sur la fenêtre observée, une seule réponse pg_net : HTTP 546, code WORKER_RESOURCE_LIMIT, sans timeout. Le succès cron indique la programmation de la requête, pas une collecte réussie. Aucun lien de requête individuel n'est disponible : la coïncidence temporelle est une indication, non une attribution certaine.

Aucune nouvelle ligne Job, modification de ligne existante, normalisation, mise à jour inactive, création/traitement de capture, création/modification de pipeline ni exécution DiscoveryRun observée. Aucune transition actif→inactif démontrée ; zéro ligne inactive touchée. La collecte quotidienne n'a pas été déclenchée. Le stock actif n'est ni une preuve de publication, ni de visibilité dans l'application. 1 429 actifs stockés, 380 avec date de publication source sur 30 jours, 0 premières publications observées sur la fenêtre. Cameroun : 105 actifs stockés, 0 publication source des 30 derniers jours et 0 nouvelle ligne/normalisation. Aucun pays avec nouveau flux certifié sur la fenêtre. Objectif 300 offres nouvelles mensuelles par pays non atteint pour CM ; ne pas présenter stock ou collecte remote comme nouvelles offres locales.

| Pays | Créées | Modifiées existantes | Inactives touchées | Normalisées | Créées+normalisées | Actives stock | Actives publiées 30j | Actives publiées fenêtre |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| AO | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| BI | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| BJ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| BW | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| CD | 0 | 0 | 0 | 0 | 0 | 109 | 0 | 0 |
| CF | 0 | 0 | 0 | 0 | 0 | 39 | 0 | 0 |
| CG | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| CI | 0 | 0 | 0 | 0 | 0 | 34 | 0 | 0 |
| CM | 0 | 0 | 0 | 0 | 0 | 105 | 0 | 0 |
| CV | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| DJ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| DZ | 0 | 0 | 0 | 0 | 0 | 6 | 0 | 0 |
| EG | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| ER | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| ET | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GA | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GH | 0 | 0 | 0 | 0 | 0 | 31 | 0 | 0 |
| GM | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GN | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GQ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| GW | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| KE | 0 | 0 | 0 | 0 | 0 | 129 | 0 | 0 |
| KM | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| LR | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| LS | 0 | 0 | 0 | 0 | 0 | 20 | 0 | 0 |
| LY | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| MA | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| MG | 0 | 0 | 0 | 0 | 0 | 31 | 0 | 0 |
| ML | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| MR | 0 | 0 | 0 | 0 | 0 | 17 | 17 | 0 |
| MU | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| MW | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| MZ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| NA | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| NE | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| NG | 0 | 0 | 0 | 0 | 0 | 79 | 4 | 0 |
| RW | 0 | 0 | 0 | 0 | 0 | 45 | 0 | 0 |
| SC | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SD | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SL | 0 | 0 | 0 | 0 | 0 | 12 | 0 | 0 |
| SN | 0 | 0 | 0 | 0 | 0 | 449 | 185 | 0 |
| SO | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SS | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| ST | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| SZ | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| TD | 0 | 0 | 0 | 0 | 0 | 6 | 0 | 0 |
| TG | 0 | 0 | 0 | 0 | 0 | 116 | 109 | 0 |
| TN | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| TZ | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| UG | 0 | 0 | 0 | 0 | 0 | 70 | 0 | 0 |
| UNKNOWN | 0 | 0 | 0 | 0 | 0 | 14 | 13 | 0 |
| ZA | 0 | 0 | 0 | 0 | 0 | 101 | 52 | 0 |
| ZM | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| ZW | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |

Queue, pipeline et harvest : aucune ligne de création/traitement/mise à jour dans la fenêtre mesurée. Ne pas attribuer des modifications ambiguës à discover-jobs. Correctif à traiter hors mesure : réduire le budget de travail par invocation et vérifier les limites du worker, sans déclencher de collecte sur ce mandat de lecture seule. Aucun journal, URL de source, contenu d'offres, secret ni identifiant utilisateur collecté.
