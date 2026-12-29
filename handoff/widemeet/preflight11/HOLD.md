# WideMeet · Précontrôle et mesures 0.1.10 code 11

## 29 décembre 2026 UTC · WideMeet 0.1.10 code 11 · Release non signée · HOLD

**Candidat gelé sur [`0eec0d5f7708018e6dae69442320ff35ea60e093`](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/0eec0d5f7708018e6dae69442320ff35ea60e093)**, branche `qa/widemeet-interactions-22ae4b2d`. Le [précontrôle Jobly 52495696406](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52495696406) a réussi sur les 92 fichiers de production. APK non signé de 58 359 873 octets, SHA-256 `d190a6e05bc1b629a79f85c6bdc49d9f2bc6ee10cf5a9e6f4c5c48bf01e4ad3e`, supprimé après contrôle. Le [banc Android 52496280999](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52496280999) ajoute 5/5 exécutions sur API 35 et 3/3 sur API 26. Les deux bords conservent le Retour sur API 35. Les trois transitions ont été mesurées sur les deux API. Le [contrôle hors ligne 52496888890](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52496888890) vérifie le contrat de notification existant et le calcul de capacité. Aucun changement du code, de l’identité FCM ou de la configuration.

## Provenance et contrôle de la Release

Le [code 11](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/0eec0d5f7708018e6dae69442320ff35ea60e093) est gelé. Les 141 identifiants Git du dossier privé concordent avec l’arbre Audrey. Le compilateur a reçu exclusivement les 92 entrées de production. Les 49 fichiers de tests ont été retirés avant transfert. Le vérificateur et le paramètre HTTPS historique, contrôlé par empreinte, expliquent le total de 94 entrées reçues. Le fichier temporaire de paramétrage a été retiré avant la compilation. Aucun fournisseur métier n’a été appelé. Le banc des mesures est séparé de cette construction.

[Jobly 52495696406](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52495696406/job/162404660949) a exécuté assembleRelease et le vérificateur sur cette révision. Le binaire non signé a été détruit après contrôle. Aucun APK d’installation ou de distribution n’est issu de ce lot.

| Élément contrôlé | Résultat |
|---|---|
| Paquet | cm.naxa.widemeet · 0.1.10 code 11 · minSdk 26 · cible 35 |
| Point d’entrée et architectures | MainActivity · arm64-v8a et armeabi-v7a |
| Taille et SHA-256 du fichier non signé | 58 359 873 octets · `d190a6e05bc1b629a79f85c6bdc49d9f2bc6ee10cf5a9e6f4c5c48bf01e4ad3e` |
| AndroidManifest.xml binaire | `d775c8bc7e8ccab2ad3210339a0132a1e5a1dc68797aee01694bd06113f5d315` |
| Inventaire de 630 entrées ZIP, noms triés et empreintes du contenu | `aa56000796fb56acad59f212c9b6508762ee05e36529fc6d007b71cdba50d318` |
| Inventaire des 2 282 classes compilées de l’application | `b58ee9fbbdfab54ffb90eeef27c2675ae712a1b70b5c8c21b76b630627cab797` |
| Contenu | 4 DEX, 27 067 descripteurs distincts, 12 entrées sous assets. Adresse HTTPS historique présente, aucune substitution par la passerelle locale du banc. |
| Vérifications | zipalign -c 4 réussi. Aucune signature, résultat négatif attendu d’apksigner. Absence des classes de test, marqueurs de laboratoire recherchés, magasins de clés, fichiers de comptes de service et en-têtes de clés privées contrôlés. Sauvegarde et trafic en clair désactivés, application non débogable. |

Les contrôles de contenu portent sur les marqueurs et formats énumérés dans le vérificateur privé. Ce précontrôle ne vaut ni signature, ni vérification d’installation, ni preuve de compatibilité matérielle. L’empreinte du futur APK signé sera différente.

## Notifications et compatibilité avec My NAXA

[Jobly 52496888890](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52496888890/job/162408676860) a contrôlé le module d’envoi de cette révision avec un transport en mémoire et une réponse de refus injectée. Le test interdit le transport réseau par défaut. Il vérifie la forme exacte du message Android associé à une session, le refus du mauvais projet et la demande de retrait d’une inscription invalide. Aucun retrait réel, inscription, envoi ou modification de configuration. Aucune compatibilité effective avec un moteur My NAXA non encore décidé ne peut être déduite de ce test.

* Sur Android, le chemin de production porte seulement `app_id=WIDEMEET` et `notification_id` dans les données. La durée demandée est de 120 secondes. Les objets d’affichage automatiques Android et racine sont absents. La branche webpush demeure indépendante. Un message mixte contournerait le filtrage local en arrière-plan. Le mode de campagne historique ne doit pas être repris pour un envoi associé à une session.
* Le module natif [PushPreferences.kt](../../apps/android/widemeet/src/main/java/cm/naxa/widemeet/PushPreferences.kt) conserve l’objet Git `d58ee437f50d8a27fe01c984a4d69ae7d3bbce56` du code 10. Seule la version change dans Gradle entre les codes 10 et 11. L’expéditeur, l’identité de projet et le canal restent ceux de WideMeet. Un changement d’expéditeur n’est pas accepté automatiquement.
* Avant routage, le futur moteur doit résoudre l’inscription spécifique à WideMeet et vérifier le membre, l’appareil, l’espace, le rôle, le consentement et les droits. Les deux champs du message ne suffisent pas à identifier le bénéficiaire. L’identité du destinataire, les jetons et le contenu des réunions restent hors du message et des journaux. Conserver déduplication par identifiant, refus sans nouvelle tentative d’un destinataire révoqué, expiration et retrait après changement de compte.
* À réception, la permission Android, le canal, l’expéditeur, l’identifiant, la date et le bail local restent contrôlés. L’avis générique est privé et son intention immuable ouvre MainActivity. La navigation et la relecture des droits appartiennent à WideMeet. Préserver cette séparation pour tout pont mutualisé.
* La [réception Firebase historique](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/51910893057) appartient à une version antérieure. L’[ouverture injectée du code 11](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52492381137) atteste le chemin local. Une fois le moteur choisi et explicitement autorisé, il restera à qualifier de bout en bout la planification, la réception en arrière-plan et après reconnexion dans le délai, le rejet au-delà, la déduplication, l’expiration, le verrouillage et le retrait du consentement. Aucun raccordement n’est activé.

## Retour Android et transitions de l’interface

Le [banc Jobly 52496280999](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52496280999/job/162406684638) ajoute huit exécutions sur les composants du SHA gelé. Les neuf exécutions et le démarrage local des [deux lots antérieurs](./QUALIFICATION_CODE11.md) sont conservés sans répétition. Les mesures sont faites sur émulateurs, dans un hôte de test Compose isolé avec des valeurs fictives. Seul cet hôte de test non protégé a servi à la mesure des formes en mémoire. Aucune capture d’écran protégé ni modification de FLAG_SECURE. Ce banc instrumenté est indépendant du fichier Release non signé.

Sur API 35 en navigation gestuelle, l’écran mesure 1 080 px de large. Les marges de la piste sont de 48 px et les zones de gestes du système de 78 px de chaque côté. L’hôte de test monte le véritable PlaybackRateControl RTL avec les espacements de la page et de sa carte. Le décor ne demande aucune exclusion de geste. Deux balayages UiDevice partant à 1 px de la gauche puis à 2 px de la droite et parcourant environ un tiers d’écran donnent deux Retours prédictifs terminés et 82 événements de progression au total. La vitesse reste à 0,75× après chacun. Le glissement intérieur entre les deux points à 12 dp des extrémités de la piste atteint 1,5× sans troisième Retour. Conserver la priorité système. Cette expérience distingue les gestes sans attribuer rétroactivement la cause de l’ancien échec de balayage générique. API 26 ne fournit pas le Retour prédictif.

L’horloge contrôlée de Compose échantillonne les formes sur fond contrasté. Les comptes rendus bruts sont en dixièmes de dp tronqués. Les instants suivants sont les avances demandées à l’horloge de test.

| Motif | Résultat API 26 et 35 |
|---|---|
| M02 · commutateur | Centre horizontal à 33,9 → 39,8 → 45,7 dp puis 39,8 → 33,9 dp. Largeur de 14,8 → 19,0 → 14,8 dp à l’aller. Chaque sens est observé à +144 puis +320 ms supplémentaires. La pastille s’élargit transitoirement et retrouve sa position. |
| M08 · maintien | À 400 puis 820 ms, largeur remplie de 18,6 → 39,6 dp sur 68,1 en API 26 et de 19,0 → 40,3 dp sur 69,3 en API 35. Dans les deux cas le centre se déplace à droite en LTR et à gauche en RTL. À +150 ms après annulation, largeur nulle et aucune ouverture. Le seuil de revue et l’action accessible restent documentés dans le lot précédent. |
| M10 · vitesse | Décalage horizontal entre les centres de deux coupes de la poignée à ±9,5 dp, au repos, après 160 ms de déplacement puis 850 ms après relâchement, de 0 → 3,8 → 0 dp. Ceci mesure l’inclinaison transitoire et le retour au repos. La borne de 25° est une propriété du code, pas un angle mesuré. |

Ces points ne suffisent pas à vérifier toute la trajectoire entre deux échantillons, la cadence d’un téléphone, l’audition TalkBack, la synchronisation avec une piste distante ou le rendu de chaque combinaison de rôle, taille et thème. Les limites par scène et par motif du [rapport source](./QUALIFICATION_CODE11.md) demeurent pour les cas non couverts ici.

## Voix et latence du client

Le même lot sur API 35 mesure avec elapsedRealtimeNanos le chemin readLiveSpeech, l’encodage et la relecture JSON ainsi que les vérifications locales. Dix lectures préalables puis des fenêtres textuelles synthétiques, sans micro, audio, réseau, modèle ni serveur. Les délais de réponse sont injectés. Durées mesurées en millisecondes, temps de traitement du client et attente comprise.

| Scénario | Acceptées | Médiane | p95 | Maximum | Durée du lot |
|---|---:|---:|---:|---:|---:|
| Réponse immédiate | 32/32 | 0,434 | 8,386 | 11,980 | 50,678 |
| Réponse après 80 ms, validité 4 s | 32/32 | 80,732 | 97,469 | 128,963 | 2 669,920 |
| Réponse après 120 ms, validité 50 ms | 0/32 | 120,640 | 120,756 | 122,690 | 3 862,372 |
| Quatre tâches de douze lectures, réponse après 80 ms | 48/48 | 80,857 | 81,337 | 81,909 | 973,508 |

Le retrait d’autorisation programmé à 40 ms pendant une réponse de 165 ms entraîne un refus. Le p95 de 8,386 ms mesure uniquement la lecture immédiate sur ce banc. Les tâches parallèles ne prouvent aucune capacité de serveur. Aucun résultat de bout en bout du dernier phonème à l’affichage ou à la synthèse n’est déduit.

### Dimensionnement sans engagement de frais

Le [banc vocal antérieur](./DELTA_DYNAMIQUE_VOIX_CODE8.md) et [son exécution](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52441991558) restent les références du moteur. Le corpus reste à huit erreurs sur 138 mots. Sur la fenêtre de huit secondes, 3 649 ms séparent la fin de phrase de la clôture. Avec 16 237 ms de traitement local ou 18 622 ms dans la variante retardée, on obtient respectivement 19 886 et 22 271 ms estimées jusqu’à l’écriture. L’inférence Medium n’a pas été relancée.

Le module widemeet-live-captions traite les lignes successivement, par page de 20. Le travailleur live-caption-worker attend 2 000 ms après une passe. Pour N flux réguliers synchronisés sous la taille de page, une fenêtre par flux et un temps de service constant S, le cycle estimé vaut N × S + 2 000 ms hors surcharge supplémentaire. Le [calcul hors ligne](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52496888890) donne pour un seul flux 18 237 ou 20 622 ms par cycle, soit 10 237 ou 12 622 ms de retard supplémentaire par fenêtre de 8 s. Ce calcul optimiste décrit une file théorique. Il ne mesure pas de nouveaux débits. Pour tenir un seul flux sans marge, S doit rester à 6 000 ms au plus, soit un gain nécessaire d’environ 2,71 fois sur le point local.

La seule piste sans dépense nouvelle identifiée consiste à réserver, si disponible, une machine déjà détenue, autorisée et sans facturation supplémentaire, avec les mêmes poids locaux et empreintes. Aucun matériel de ce type n’a été confirmé ou réservé. Ne pas utiliser la CI comme hébergement. Pour évaluer une marge de capacité de 25 %, viser un cycle de 6 s, soit S de 4 000, 2 000 ou 1 000 ms pour un, deux ou quatre flux respectivement. Le fichier privé evidence/52496888890/capacity.py reproduit le calcul. Ces valeurs sont des objectifs de dimensionnement. Sur tout futur banc autorisé, mesurer au moins 32 fenêtres, le p95 du traitement et des cycles, la croissance effective de la file et la latence de fin de phrase jusqu’à restitution. Contrôler qualité, langues, incertitude, consentement, révocation, validité et purge. Même un cycle stable ne supprime pas l’attente de fin de fenêtre. Conserver le repli manuel et indiquer l’indisponibilité du direct tant que celui-ci n’est pas prouvé.

## Décision

Le code 11 reste gelé. Aucun défaut de production démontré dans ces essais ne justifie un changement de source. Le [relais LiveKit permanent](./RELAIS_MEDIA_EXPLOITATION.md), son admission effective après le 503, le traitement vocal permanent et le transport de notification actuel restent à qualifier séparément. La signature protégée, l’installation, la mise à niveau et le créneau physique relèvent d’étapes ultérieures. Aucun changement de main, de production ou de droit. Aucun envoi, appel ou essai Honor. Le code 7 officiel signé est préservé.

[Branche de recette Jobly après retrait du workflow](https://github.com/kenzimayaka-glitch/NAXA/compare/3f3cc4aeea6f6d47bbb8e66b7f100bb67ebd1c83...cdf6ee2769fccbcc18098e1697daf186f88572c2) · zéro fichier de différence.
