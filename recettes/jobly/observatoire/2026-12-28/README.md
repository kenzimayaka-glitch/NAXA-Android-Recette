# Jobly • suivi privé, décembre 2026

Lecture agrégée JOBLY-PROD du 28 décembre, vers 18 h 53 UTC. Aucune donnée individuelle. [Tableau par pays](./suivi.tsv) et [requête](./snapshot.sql). Le tableau ne prouve ni le résultat reçu par une session ni une autorisation de republication.

* 54 pays activés. Stock visible géolocalisé au pays selon les champs du catalogue et la règle temporelle, 749 dans 24 pays, dont 50 marquées applicationReady. 13 autres sans pays. 30 marchés sans stock. Le marqueur de candidature ne conditionne pas la lecture d’une offre encore valide.
* CM compte 12 présentes, dont 5 marquées prêtes, dernière date de publication visible et dernière capture liée au 4 novembre. Aucun ajout en décembre. Le planificateur par défaut ne contient aucune clé CM.
* Le mois en cours donne 508 captures liées aux annonces EMPLOI ou sans type des pays actifs dont 483 en quarantaine. Ne pas additionner avec les lignes Job. Sur les sept jours du contrôle, 276 captures, dont 270 bloquées à trois essais, liées à 270 jobs en READY, 257 encore actifs. Une recapture peut rouvrir un travail sans réinitialiser son compteur. Ce mécanisme reproduit sur banc ne prouve pas la cause individuelle. Ne pas republier ces lignes en masse.
* 368 créations du mois, 352 annonces visibles datées du mois, 336 satisfaisant simultanément les contrôles de création, date, normalisation et traçabilité de premier niveau, 321 après rapprochement prudent. MR 16, NG 4, SN 150, TG 106, ZA 45. Aucun lieu explicite exploitable sous le filtre. Zéro offre certifiée pour le seuil, donc 16 200 à justifier. Cela ne signifie pas que le site n’a publié aucune offre. Aucune déduction sur l’admissibilité depuis le seul pays du flux.
* cap et quarantine portent sur les captures reliées par jobId. added compte les créations. stock et applicable indiquent des lignes présentes et leur indicateur applicatif. dated exige une publication du mois sur un enregistrement visible. candidates ajoute la création dans le mois, titre, URL et normalisation. with_location vérifie un champ lieu non vide avant rapprochement. dedup écarte toute collision par URL sans paramètres, clé société/titre/lieu ou empreinte. Cette estimation peut sous-compter des identifiants portés en query string. distinct_located reprend le lieu après rapprochement. Aucune de ces colonnes ne constitue une preuve de publication, de provenance ou de droit. last_capture est le dernier rattachement connu, last_publication la dernière date source visible. L’alerte sur les dates civiles ne remplace pas les signaux source par source.
* Périmètre incomplet pour les rejets avant rattachement, les autres canaux et les événements de publication historiques. Historiser séparément publication, retrait, contrôle du lien, droit et lieu avant homologation. Aucune modification de production ou du téléphone.

## Réconciliation des 248 sources

[Clé par clé](./sources.tsv) • [lecture agrégée](./sources.sql) du 28 décembre à 19 h 16 UTC, fenêtre glissante de sept jours. Les 50 clés ayant au moins une ligne historique de capture se retrouvent dans les 248 fiches. Les neuf avec activité récente sont toutes dans les vingt programmées. Les onze autres du lot n’ont aucune capture récente. Cet indicateur ne mesure pas les connexions HTTP ni le contenu des autres filières.

Les 270 quarantaines portent le marqueur MAX_PROCESS_ATTEMPTS. Le motif est recherché dans le diagnostic complet, jamais exporté. Le rapprochement avec les emplois READY écarte une mise en file aveugle. 135 des 276 captures ont une date absente ou marquée estimée. Zéro lieu de travail renseigné dans la colonne de capture. Les chiffres de la colonne total sont historiques, les colonnes seven et suffixées 7 couvrent les sept jours. Les dernières dates sont celles des champs discoveredAt et processedAt dans leur état actuel, potentiellement réécrits par les anciens collecteurs.

| Source | Captures | Plafond | Traitées | Datation incertaine |
|---|---:|---:|---:|---:|
| anpetogo | 118 | 117 | 1 | 7 |
| senjob_sn | 115 | 115 | 0 | 115 |
| beta_mauritania | 24 | 22 | 2 | 0 |
| onem_app_cd | 5 | 5 | 0 | 5 |
| nelex_ng | 4 | 1 | 3 | 0 |
| anpe_ne | 3 | 3 | 0 | 1 |
| lmis_sl | 3 | 3 | 0 | 3 |
| south_africa_gov_jobs | 3 | 3 | 0 | 3 |
| zimbabwe_psc_erecruitment | 1 | 1 | 0 | 1 |

Les 11 alertes d’absence portent sur ajira_portal, anpe_bf, anpe_bj, botswana_mof_recruitment, essa_sa, hrjobs_liberia, iefp_cv, inep_mozambique, kenya_psc_jobs, oppz_zambia_jobs, sica_anpe_bj. Vérifier la disponibilité et les droits avant toute nouvelle collecte. Le compteur 300 reste indépendant de ce tableau.
