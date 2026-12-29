# Jobly · preuve de disponibilité au Cameroun

Relevé du 29 décembre 2026 en UTC. [Agrégats, horodatages et requêtes de lecture](observations.json) · [conditions documentées](../sources-CM.md) · [matrice locale des usages](../cameroun-interface/droits.tsv). Aucun compte, CV, appel fournisseur, réactivation ou import. Ne pas convertir en engagements commerciaux les chiffres d’un stock.

## Ce qui est présent

À 11 h 12 min 32 s UTC, 489 lignes historiques emploi CM, 105 actives, 11 fraîches, 5 marquées prêtes à la candidature. Zéro création CM et zéro publication originale CM fraîche sur les 30 derniers jours. Les 600 entrées actives les plus récemment créées au niveau mondial ne comprennent toujours aucune CM. Les 737 offres fraîches tous marchés restent un stock avant contrôles de présentation et filtres, sans preuve d’une session personnelle.

| Source de l’offre CM | Fraîches | Sans échéance | Marquées prêtes | Admission à une nouvelle collecte |
|---|---:|---:|---:|---|
| Emplois Cameroun | 9 | 9 | 5 | Accord manquant |
| JobInfoCamer | 1 | 1 | 0 | Accord manquant |
| Africarrières | 1 | 0 | 0 | Accord manquant |
| FNE, MinaJobs et autres | 0 | 0 | 0 | Aucune autorisation nouvelle retenue |

Les onze ont une date source connue. Dix seraient exclues par une exigence systématique de date limite. Cette exigence n’explique pas le défaut du repli mondial. Le correctif affiche l’absence de date sans attribuer une ouverture au seul motif que la date est absente. Le champ de dernière vérification exige sa propre preuve. Le drapeau technique n’établit ni le droit d’affichage, ni un envoi interne, ni la validité d’un dossier. Aucun RecruiterJob CM publié, prêt et dans la fenêtre contrôlée. Le [diagnostic des 307 ID](../gel16/historique-CM.md) est conservé sans réactivation.

## Offres partenaires et droits

À 11 h 19 min 17 s UTC, une carte Himalayas en cache répond aux contrôles de présentation CM, lien, échéance et validité, jusqu’au 29 décembre à 20 h 03 min 10 s UTC au plus tard, sous réserve d’un retrait antérieur. Zéro entrée éligible CM observée dans les caches RemoWork CM et ALL au contrôle de 11 h 18 min 58 s. Ces compteurs ne constituent pas une preuve d’affichage à un utilisateur. Les réponses partenaires restent hors Job, score, quota, candidature interne et indicateur mensuel.

- [Himalayas](https://himalayas.app/terms) permet une présentation dans sa propre application avec attribution visible et lien conservé, sous ses conditions de cache et de retrait. La carte en cache concerne le télétravail explicitement accessible au marché. Ne pas la présenter comme un emploi local.
- [RemoWork](https://remowork.life/job-feeds) autorise un extrait attribué et le renvoi d’origine, dans la limite documentée de 300 caractères. Le correctif borne la réponse de lecture. Aucun transfert ou nouveau flux. Les règles de suppression et d’expiration subsistent.
- [Jobicy](https://jobicy.com/jobs-rss-feed) permet l’agrégation commerciale encadrée. [Échantillon antérieur](../suite/compteurs-jobicy.json) de 18 clés distinctes, aucune preuve de localisation ou d’ouverture explicite CM. Pas de nouvelle requête.
- [Remote OK](https://www.remoteok.com/faq) et [We Work Remotely](https://weworkremotely.com/remote-job-rss-feed) restent des pistes de présentation attribuée avec lien. Ni ingestion durable, ni volume CM démontré dans cette passe.
- Aucune autorisation d’import et de rediffusion complète des trois sources locales ci-dessus ne ressort du registre. La présence en base ne constitue pas une licence. Le [dossier des quatre partenaires](../renouvellement/partenariats.md) reste non envoyé. Aucun élargissement de droits IA, de publication, de réexposition API ou de transmission de documents.

## Diagnostic du 546

Le cron de découverte a quatre exécutions réussies sur les dernières 24 h, dernière à 06 h 15 min 00,254951 s UTC. Il a terminé la remise à la file à 06 h 15 min 00,364846 s. Une seule exécution cron et une seule réponse HTTP figurent dans la fenêtre contrôlée de −1 à +2 s. Cette réponse porte **546 WORKER_RESOURCE_LIMIT**, horodatée à 06 h 15 min 00,372278 s dans pg_net. La corrélation temporelle est forte. Sans identifiant de requête partagé, elle ne constitue pas une attribution absolument certaine. L’horodatage de la ligne ne mesure pas la durée réseau. Au [premier passage](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/465f8787c1c7ee0aa3fa95fc4183d1b23e44f8b1/recettes/jobly/observatoire/2026-12-29/discover-0015-utc.md) le 546 était déjà établi. Zéro JobHarvestCapture et zéro DiscoveryRun depuis minuit à la lecture. Cette absence ne permet pas de conclure à une absence de requêtes.

La version déployée de discover-jobs est **36**. Son point d’entrée est différent du candidat de fenêtrage. Elle sélectionne par défaut 4 sources, plafond 6, appelle le parcours exhaustif si la réponse structurée manque et constitue les listes avant traitement. Le parcours peut conserver plusieurs pages HTML, utiliser 12 lectures de détails en concurrence hors FNE, et prévoir jusqu’à 180 s de budget par source. Une nouvelle lecture d’enrichissement reste possible pour certaines entrées HTML. Ce sont des facteurs de charge établis dans le code, pas une mesure du pic mémoire ou du CPU. La RPC de réservation jobly_discovery_take(text,text[],integer,boolean) est absente du schéma au contrôle. **Ne pas déployer les fonctions de fenêtrage seules.**

Au futur pilote autorisé, journaliser des compteurs sans contenu par étape, durée, octets, pages, nombre de détails simultanés, mémoire avant et après traitement, refus, point de reprise et identifiant de corrélation. Séparer les motifs du 546 des anciens MAX_PROCESS_ATTEMPTS. Aucune preuve de panne unique ou de rétablissement. Conserver le [protocole borné](../renouvellement/pilote.md) et les horaires actuels tant que les autorisations et la compatibilité SQL ne sont pas validées.
