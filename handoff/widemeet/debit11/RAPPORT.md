# WideMeet 0.1.10 · Profil de débit du traitement vocal

[Source gelée du code 11](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/0eec0d5f7708018e6dae69442320ff35ea60e093) · [Banc Jobly](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52498896389/job/162415450026) · [Précontrôle conservé](./PREFLIGHT_CODE11.md)

## Ce que le banc compare

Les cinq fichiers de production du moteur ont été vérifiés par identifiant Git. Le [traitement de fenêtre](../../packages/media-core/widemeet-live-captions.mjs) exécute ses vrais contrôles de chemin, la lecture du curseur, FFmpeg, les contrôles d’autorisation, la validation de la fenêtre et l’écriture par adaptateur. Le service de droits et le stockage répondent en mémoire. Le module de reconnaissance est remplacé explicitement sur ce banc par une attente suivie d’une fenêtre sans texte marquée incertaine. Un essai retire l’autorisation pendant le traitement et vérifie le refus d’écriture, la fermeture et le refus au passage suivant. Aucun envoi, microphone, modèle téléchargé, session LiveKit, serveur de données ou API métier.

La [boucle de production](../../scripts/widemeet/live-caption-worker.mjs) attend deux secondes après le traitement de la page. Le banc reproduit la règle d’attente dans deux ordonnancements distincts. La variante testée en privé, après publication réussie uniquement, calcule une pause en millisecondes égale à `min(2000, max(0, 8000 − durée du travail))`. Une passe vide ou en erreur conserve les deux secondes. Seul le cas d’un flux de fenêtres complètes de huit secondes est cadencé ici. Le prototype n’est pas activé dans le produit.

## Encodage et extraction sur CPU

Le runner Jobly expose quatre processeurs logiques, FFmpeg 6.1.1 et aucun répertoire Medium complet à l’emplacement configuré. Le banc génère par calcul un signal mono intermittent de fréquence variable à 48 kHz et l’encode avec libopus à 32 kbit/s par trames de 20 ms. Les deux fichiers sont entièrement constitués avant la lecture. Pour chaque position, le banc alterne l’ordre des deux lectures et compare les octets du PCM mono 16 kHz signé 16 bits après décodage. La procédure courante place la recherche temporelle après l’entrée. La variante la place avant l’entrée. Le temps CPU cumule le temps utilisateur et système des sous-processus. Le temps écoulé est monotone. L’encodage inclut la génération du signal, sans limitation à la vitesse réelle.

| Durée | Octets Ogg | Encodage total en ms | CPU en ms | Temps moyen imputé par fenêtre en ms | PCM identiques |
|---|---:|---:|---:|---:|---:|
| 5 s × 32 | 921735 | 1118,667 | 2022,368 | 34,958 | 8/32 |
| 8 s × 32 | 1505544 | 1716,926 | 3223,122 | 53,654 | 8/32 |

Durées d’extraction en millisecondes, médiane / p95 / maximum. La gigue de lecture désigne la différence absolue entre deux durées consécutives. Les deux groupes de huit correspondent au début et à la fin du même fichier. Les mesures incluent le démarrage du sous-processus.

| Fenêtre et méthode | Temps écoulé | CPU | Gigue | Médianes des huit premières → huit dernières |
|---|---:|---:|---:|---:|
| 5 s · actuel | 464,745 / 765,259 / 815,600 | 429,914 / 745,804 / 779,285 | 0,243 / 50,241 / 50,341 | 164,216 → 715,108 |
| 5 s · recherche anticipée | 114,101 / 114,471 / 164,322 | 70,756 / 73,174 / 77,854 | 0,111 / 50,230 / 50,253 | 114,074 → 114,188 |
| 8 s · actuel | 665,107 / 1216,024 / 1216,156 | 644,128 / 1195,980 / 1208,024 | 50,030 / 50,378 / 50,433 | 239,325 → 1090,817 |
| 8 s · recherche anticipée | 114,036 / 114,308 / 114,426 | 88,056 / 90,590 / 90,972 | 0,070 / 0,402 / 0,439 | 114,064 → 114,028 |

**Écarter la recherche anticipée.** Pour 8 s, la lecture courante passe de 239,325 à 1 090,817 ms de médiane entre les deux extrémités du fichier. Son coût augmente avec la position car le décodage repart du début. Déplacer la recherche avant l’entrée ramène la médiane globale à 114,036 ms, mais le PCM est différent sur 24 des 32 positions, à chacune des deux tailles de fenêtre. Une différence ne prouve pas une dégradation audible. Elle empêche cependant de garantir la fidélité à l’entrée du moteur. Aucun changement de commande FFmpeg dans le candidat. Ne pas déduire de ces fichiers fermés la durée d’une lecture sur un fichier actif incomplet.

## Comparaison en temps réel du rythme de traitement

Deux boucles parallèles sur le même hôte traitent chacune les 32 fenêtres du même fichier de 256 secondes, à raison d’une fenêtre disponible toutes les huit secondes. Une horloge monotone impose les instants de disponibilité. Le fichier est déjà complet, sans délai de tampon Egress. Les délais injectés sont identiques, de 6 200 à 6 450 ms, avec un motif de huit valeurs répété quatre fois. Cette plage choisie à la frontière du budget de 6 000 ms permet d’isoler la pause fixe. Elle ne représente aucune mesure du modèle. Les valeurs suivantes sont des médianes / p95 / maxima en ms, sauf pour la profondeur de file.

| Mesure | Pause fixe | Pause ajustée |
|---|---:|---:|
| Extraction et contrôles jusqu’à l’adaptateur | 641 / 1170 / 1199 | 664 / 1206 / 1283 |
| Durée observée de l’attente injectée | 6277 / 6451 / 6451 | 6276 / 6450 / 6451 |
| Écart absolu au délai demandé | 1 / 2 / 3 | 1 / 2 / 2 |
| Temps de travail total | 6930 / 7546 / 7622 | 6932 / 7523 / 7660 |
| Attente de début du traitement après disponibilité | 9892 / 27968 / 29516 | 19 / 35 / 37 |
| Fenêtres entières supplémentaires déjà disponibles, en unités | 1 / 2 / 3 | 0 / 0 / 0 |
| Disponibilité de la fenêtre → fin de traitement | 16745 / 35514 / 36942 | 6945 / 7555 / 7695 |

Les deux boucles confirment chacune 32 fenêtres consécutives jusqu’à 256 000 ms. La boucle fixe atteint trois fenêtres entières supplémentaires en attente. La dernière attend 29 516 ms et son traitement s’achève 36 942 ms après disponibilité. Avec la pause ajustée, aucune fenêtre entière supplémentaire en attente, la dernière attend 37 ms et se termine après 7 468 ms. La moyenne des attentes augmente de 22 793 ms entre les huit premières et les huit dernières avec la règle fixe, contre 27 ms avec la variante. Ce petit décalage résiduel interdit de conclure à une dérive strictement nulle sur une session longue. L’essai mesure le rythme de travail avec un adaptateur textuel vide. Il ne produit aucune traduction ni mesure de fidélité vocale.

## Rejeu arithmétique séparé

Pour chaque ligne, une durée de service est maintenue constante sur 32 arrivées espacées de 8 000 ms. Le temps d’attente avant la 32e fenêtre est calculé par récurrence, sans relancer l’inférence. Il exclut la durée de traitement de cette fenêtre. Les deux dernières colonnes sont des projections en ms, distinctes des chronométrages ci-dessus.

| Entrée du calcul | Service en ms | Pause fixe | Pause ajustée |
|---|---:|---:|---:|
| Historique local | 16237 | 317347 | 255347 |
| Historique avec retard injecté | 18622 | 391282 | 329282 |
| Reconnaissance seule, point le plus court | 9541 | 109771 | 47771 |
| Témoin artificiel | 6300 | 9300 | 0 |

La différence de 62 000 ms sur les deux premières lignes correspond aux 31 pauses évitées. Le retard continue d’augmenter dans les deux cas. La variante ne résout donc pas le manque de débit. Une réévaluation sur fichiers en cours d’écriture doit également exclure toute hausse excessive des demandes, toute accélération sur refus et tout traitement prématuré d’une fenêtre partielle.

## Limite du moteur sur le matériel connu

Les [chronométrages avec le véritable moteur](./DELTA_DYNAMIQUE_VOIX_CODE8.md) restent les seules mesures d’inférence. Les cinq objets Git du traitement n’ont pas changé entre [le code 8](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/31914faba44863117e65a1ef355cda0599f542b8) et le code 11. Les mesures d’origine ne sont pas de nouvelles exécutions sur le candidat.

* Au [premier banc](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52441991558), la lecture et les contrôles prennent 151 ms, le lancement du processus et la reconnaissance 13 909 ms, la traduction et sa vérification 2 173 ms, l’écriture 4 ms. Le premier calcul représente environ 86 % des 16 237 ms. S’ajoutent 3 649 ms de fin de fenêtre estimées. L’attente injectée de 280 ms par échange provoquait une hausse globale de 2 385 ms, dont 1 960 ms programmées. Ces deux observations ne constituent pas une distribution statistique.
* Au [banc préchargé](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52443237878), le chargement hors import prenait 2 211 et 2 221 ms. La reconnaissance seule prenait encore 9 541 et 9 794 ms pour huit secondes. Le premier texte a échoué au contrôle de langue de ce banc. Même la seconde mesure, sans la traduction ni l’écriture, dépasse la durée disponible. Le débit ne peut donc pas être rétabli par la seule suppression du chargement. Les temps de ces étapes sont des temps écoulés. Sans modèle local, aucune mesure supplémentaire de temps CPU interne, d’encodage des caractéristiques du modèle, de consommation mémoire ou de dispersion d’inférence ne peut être déduite.
* L’attente après une fin de phrase, l’encodage Opus, la lecture du fichier et l’attente entre passages sont quatre composantes distinctes. Avancer la découpe de 8 à 5 s ne garantit pas que le fichier actif soit déjà lisible et impose de traiter davantage de fenêtres. La reconnaissance sur 5 s et le taux d’erreur d’une découpe modifiée sont inconnus. Aucun mot du corpus de 138 n’a été retraité. Les huit erreurs historiques ne valident pas de nouvelle variante.

## Décision et repli sans coût supplémentaire

**Ne pas promouvoir le prototype.** La boucle actuelle laisse 6 000 ms par service pour une fenêtre de huit secondes, soit une accélération nécessaire d’environ 2,71 fois par rapport aux 16 237 ms observées. Même si toute l’attente entre passages disparaissait, le budget maximal serait de 8 000 ms et il faudrait encore accélérer le traitement d’environ 2,03 fois. Le calcul est optimiste, à un flux, sans relance ni pagination. Ni le gain sur une charge artificielle ni l’utilisation de fenêtres plus courtes ne démontrent le direct avec Medium.

Sur Android 8 et versions ultérieures, conserver les parcours existants, sans téléchargement, abonnement supplémentaire ni élargissement de droits. La lecture du code indique les chemins suivants.

1. Dans [la salle](../../apps/android/widemeet/src/main/java/cm/naxa/widemeet/NativeMediaPanel.kt#L226-L235), laisser les sous-titres désactivés si le service ne peut pas répondre. Un texte original peut être lu uniquement si le service le fournit avec l’autorisation requise et une durée valide. [L’affichage](../../apps/android/widemeet/src/main/java/cm/naxa/widemeet/MeetingCaptionLine.kt#L45-L79) signale le repli, les passages incertains et l’indisponibilité. Il quitte la lecture lors de l’arrêt de l’activité. [La politique de lecture](../../apps/android/widemeet/src/main/java/cm/naxa/widemeet/LiveSpeechPolicy.kt) interdit la synthèse d’une traduction incertaine ou de repli. L’original ne remplace pas un moteur absent.
2. Pour le gestionnaire déjà habilité disposant du module Premium, [le compte rendu](../../apps/android/widemeet/src/main/java/cm/naxa/widemeet/MinutesPanel.kt#L52-L69) permet la saisie manuelle. Dans [la préparation de transcription](../../apps/android/widemeet/src/main/java/cm/naxa/widemeet/TranscriptionPanel.kt), choisir « Saisir des notes manuellement » puis « Insérer mes notes dans le brouillon ». Si un brouillon est déjà rempli, le remplacement demande confirmation. Cette option ne requiert aucune inférence, aucune nouvelle capture et ne publie rien automatiquement. Elle ne garantit pas un sous-titrage en direct pour les autres participants. Les autorisations de réunion et les conditions de publication restent inchangées.

**Critère de réouverture.** Utiliser exclusivement une ressource non facturée déjà autorisée et disposant localement des quatre fichiers épinglés par [le vérificateur](../../scripts/widemeet/live-caption-model.mjs). Aucune machine de ce type n’a été confirmée. Tester le même flux synthétique en temps réel avec et sans correction sur 32 fenêtres contiguës au minimum, puis avec variations de charge. Exiger des curseurs confirmés sans saut, perte ou doublon, zéro fenêtre complète en attente à la fin et aucune dérive croissante de la file. Mesurer séparément le temps CPU et le temps écoulé d’import, de chargement, de détection, d’encodage acoustique, de reconnaissance, de traduction, de relecture du consentement et d’écriture. Vérifier le p95 d’un cycle de travail avec attente imposée, hors attente de nouveaux octets, sous 8 s et viser 6 s avec marge. Mesurer aussi la fin de phrase jusqu’à l’affichage et à la restitution. Ce seuil de débit ne vaut pas acceptation de la latence perçue.

Vérifier ensuite au plus huit erreurs sur les mêmes 138 mots sans régression de langue, de fidélité ou d’incertitude, la reprise sur fichier partiel, le retrait avant traduction et avant publication, l’accusé perdu, les refus, la rotation équitable des salles, la confidentialité, la reprise réseau et les annonces accessibles. Aucun changement du client, de l’identité de notification ou des fournisseurs. La coordination My NAXA reste préalable à toute extension du [contrat de notification](./PREFLIGHT_CODE11.md).

[Comparaison après retrait du banc Jobly](https://github.com/kenzimayaka-glitch/NAXA/compare/cdf6ee2769fccbcc18098e1697daf186f88572c2...c8cda3b897ac27240a98069bdc8a891c73c0e560) · zéro fichier modifié.
