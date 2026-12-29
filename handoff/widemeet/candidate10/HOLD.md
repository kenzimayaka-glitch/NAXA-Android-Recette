# WideMeet 0.1.9 · Qualification ciblée du code 10

**HOLD · Aucune distribution.** [Candidat 22ae4b2d](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/22ae4b2d56df623647657f45f5a7777a1bf7b652) sur `qa/widemeet-scenes-8cccb4f5`. Le changement du code produit justifie une nouvelle version. Les deux itérations de laboratoire du code 10 n’ont jamais été signées. La révision de travail `96d3f4554e0c3d70ab9a5c16a9db8f27013e0942` est écartée. Seule `22ae4b2d56df623647657f45f5a7777a1bf7b652` est à conserver pour la suite.

## Provenance et périmètre

Point de départ [8cccb4f5](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/8cccb4f52665819ac759ce6c678207857ee6dc87) et documentation `d36515a1dcc3e53fc40d4c1a8a33268e3fa6d3e4`. Sept fichiers modifiés en cumul, dont le numéro Gradle et six fichiers Compose. L’ultime correction après la première itération du code 10 ne touche que RoomPanel.kt. La comparaison des 141 entrées Git du dossier avec le dépôt Audrey n’a relevé aucune divergence. Les tests supplémentaires ont été transférés séparément pour le laboratoire et conservés dans le dossier de preuves privé. Le kit 9 `b865993e7bace9883ea5c152b30c23d391328105` et le code 7 signé restent inchangés.

* Connexion et aide. La déformation du segment animé se limite à son libellé. La route d’aide à la traduction est conservée pendant une connexion annulée.
* Collaborateurs. Les brouillons de discussion restent en mémoire par destinataire, appareil, espace, membre et rôle. Après renouvellement, aucune restitution avant la relecture autorisée. Envoi engagé et abandon retirent le brouillon du cache. Le courrier ne mémorise qu’une sélection associée à l’identifiant, à la version et à l’empreinte du corps.
* Accès et données. L’ouverture d’une notification exige un accès encore valide et la même catégorie après relecture. Le bilan est isolé par session, période et actualisation. La perte du rôle retire le sondage. Le Retour validé invalide le ticket local de demande d’admission.
* Durée de validité. La réponse d’un salon ouvert à admission obligatoire et accordée doit porter des bornes serveur cohérentes. Le client déduit toute la durée de la requête mesurée par elapsedRealtime avant d’accepter cette réponse. Ce contrôle concerne la lecture, la commande et la relecture, sans prolongation du bail ni modification des décisions du serveur. La temporisation du premier essai Compose ne constitue pas une mesure du réseau.

## Contrôles Jobly

Chaque résultat s’applique à la révision de sa ligne. Une réussite sur la révision antérieure est conservée seulement pour le périmètre inchangé. Les nombres des différents bancs ne s’additionnent pas en scénarios distincts. Les exécutions instrumentées utilisent des composants de test et des services synthétiques. Les contrôles du paquet Release sont statiques.

| Preuve | Source | Résultat |
|---|---|---|
| [Jobly 52477317198](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52477317198/job/162343128893) | 8cccb4f5 | Compilation interrompue, aucune assertion exécutée. |
| [Jobly 52478063886](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52478063886/job/162345568544) | 8cccb4f5 | 11/20 sur API 35. Neuf échecs examinés, dont deux interactions du pilote à corriger. |
| [Jobly 52480023514](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52480023514/job/162352006161) | 96d3f455 | 21/21 sur API 35 après corrections, dont les neuf cas réexaminés. |
| [Jobly 52481803572](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52481803572/job/162357962821) | 96d3f455 | 2/2 sur API 35. API 26 interrompue avant installation sur la commande Wi-Fi de l’émulateur, code 137. Aucun test API 26 comptabilisé. |
| [Jobly 52482374630](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52482374630/job/162359890644) | 96d3f455 | 3/4 sur API 35. L’interface a affiché un accord de salon périmé dans le scénario à temporisation Compose. |
| [Jobly 52481955257](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52481955257/job/162358494090) | 96d3f455 | Précontrôle réussi sur la première itération, sortie non signée écartée après le constat d’admission. |
| [Jobly 52483801728](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52483801728/job/162364670519) | 22ae4b2d | Dépendances Gradle limitées par HTTP 429, aucune exécution. |
| [Jobly 52483998613](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52483998613/job/162365329205) | 22ae4b2d | Release non signée vérifiée sur le correctif d’expiration. |
| [Jobly 52485001863](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52485001863/job/162368666578) | 22ae4b2d | API 35 · 6/6. API 26 · 6/7. La valeur de retour du pilote à la première touche Retour de la FAQ a interrompu le test avant le contrôle de fermeture du clavier. |
| [Jobly 52486642012](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52486642012/job/162374244909) | 22ae4b2d | API 26 · 1/1, les deux touches Retour de la FAQ injectées directement par l’instrumentation, avec vérification du clavier, du texte et de la destination. |

Sur le SHA final `22ae4b2d56df623647657f45f5a7777a1bf7b652`, [Jobly 52485001863](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52485001863) établit 6/6 sur API 35 et 6/7 sur API 26. [Jobly 52486642012](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52486642012) établit le dernier cas API 26 avec les deux touches Retour injectées directement. Le premier lot conserve son statut d’échec. Les contrôles ciblés totalisent 13 résultats positifs par couple scénario et API sur ce SHA, dont un scénario commun aux deux API. Les 21 contrôles de la première itération du code 10 et les variantes complémentaires restent attribués à `96d3f455`. Le test de réouverture du courrier emploie une action directe dans le dialogue. L’échec initial de pilotage du dialogue ne démontrait pas, à lui seul, une perte du curseur.

## Portée des 18 scènes

Les numéros, EV et références visuelles reprennent le [tableau du code 9](./QUALIFICATION_CODE9.md). Les essais de composants emploient le véritable code Compose avec données et réponses de laboratoire. Une assertion de sémantique ne vaut ni mesure de cadence, ni écoute humaine, ni validation visuelle complète.

| Scène | Résultat circonscrit | Limite |
|---|---|---|
| 0 · EV01 · M03 | Sur l’entrée protégée, interruption de l’assistance à mi-course avec clavier, contrôle des bornes du logo et du bandeau, Retour et texte conservé. Le refus synthétique et l’édition sont établis sur 9. Sur 10, le texte du segment s’anime dans une cible fixe d’au moins 48 dp. | Le refus et la bascule sont deux séquences distinctes. |
| 1 · EV03 · M07 | Gestionnaire, modification de la date et de l’invité, récapitulatif, accusé perdu et seconde demande explicite au contenu identique. | Le serveur de production n’a reçu aucune écriture. |
| 2 · EV05 · M09 | Aucun nouvel essai de transport. | La piste reçue et le témoin Android n’ont pas été mesurés ensemble après interruption. |
| 3 · EV06 · M05 | Retour aux contacts et restauration limitée au destinataire autorisé, changement de membre, attente après renouvellement, refus de relecture puis nouvel essai vide. Le texte ne sort pas de la composition. | Pas de persistance après perte du processus. Le focus de retour au déclencheur reste à vérifier. |
| 4 · EV06 · M01 | Sur 9, action de favori bloquée pendant l’attente, refus puis relecture. Composant inchangé. | Pas d’écriture autorisée ni de publication. Retour au même décalage non mesuré. |
| 5 · EV08 | Passage de 2/10 à 8/10, niveau intermédiaire puis nouvelle série à zéro, valeur absente sans pourcentage. Valeur sémantique vérifiée. | Pas de certification de rendu matériel. |
| 6 · EV07 | Aucune nouvelle preuve sur le chemin vers le texte source. | La langue de l’aide, le retour et le focus ne sont pas validés dans une même séquence. |
| 7 · EV06 | Sur 9, changement d’espace pendant la vérification du fichier, réponse tardive, tâche annulée, ancien contact et nom du fichier retirés, aucune écriture ni confirmation. Composant inchangé. | Pas de transfert externe ni de jauge de volume déterminé. |
| 8 · EV06 | Réouverture d’un brouillon, destinataire et pièce jointe, sélection à l’index 4 pour la même version et remise à zéro sur corps modifié. Demande identique après perte d’accusé et relance explicite. En rotation paysage puis portrait, conservation du texte, de la sélection, du destinataire et du fichier. | Aucun envoi externe ni preuve de déduplication en production. |
| 9 · EV09 | Changement de contrainte de mot de passe en cours d’accusé, contenu retiré, aucune navigation. Substitution de catégorie sous un même identifiant refusée. | Boîte native uniquement. Lancement à froid depuis une notification, verrouillage système et FCM externe restent distincts. |
| 10 · EV10 | FAQ saisie, premier Retour ferme le clavier et conserve le terme, second Retour revient à l’accueil. Sur API 26 et 35, la rotation dans les deux sens conserve l’activité, la requête et le focus. | Pas de preuve d’audition humaine. |
| 11 · EV07 | Visiteur, aide à la traduction, connexion puis annulation vers la rubrique d’origine et retour à l’accueil. | Aucune session ou autorisation créée. |
| 12 · EV02 · M04 | Progression prédictive à 0,56 puis annulation, retour validé, filtre et requête conservés avec une lecture unique. Effacement, retour à la liste, panne distincte d’un résultat vide. | La position au pixel sur une longue liste reste non mesurée. |
| 13 · EV08 | Une ancienne réponse à 30 jours ne remplace plus le périmètre à 7 jours. Changement d’espace avec refus du second bilan et réponse tardive du premier sans réaffichage. | Les assertions portent sur le bilan consolidé et ses libellés. La vue agenda des statistiques est distincte. |
| 14 · EV03 | Après refus de lecture, création bloquée, relecture, sélection d’un autre pass synthétique, verrouillage pendant l’envoi puis état non confirmé. | Aucune réservation réelle. |
| 15 · EV09 · M06 | Erreur puis attente sans faux zéro et compteur confirmé. Le filtre non lu est conservé, le compteur passe de 1/1 à inconnu pendant l’erreur et à 0/1 après confirmation. | Pas de mesure du décalage d’une liste longue. |
| 16 · EV08 | Enquête autorisée chargée, perte du rôle de gestionnaire puis liste relue vide et retrait du résultat. | Ni vote ni clôture administrative du scrutin. |
| 17 · EV04 | Retour pendant la commande, réponse et interrogation tardives sans réouverture, rejet d’un autre identifiant de salon. Sur 22ae4b2d, un délai mesuré d’au moins 850 ms excède les 250 ms restantes. Aucun contrôle d’admission ne s’ouvre. Un accord valide est accepté puis les commandes disparaissent à la relecture expirée. | Annulation locale. Aucune annulation distante ni réception réseau réelle revendiquée. |

Les limites M02, M08, M10 et les motifs D01–D18 non couverts du rapport précédent restent inchangés. Le scénario 5 précise le comportement de la jauge. Les réponses de création, d’admission et de notification étendent les observations d’état sans certifier les animations complètes.

## Paquet et conditions de sortie

Release **non signée** de 58 343 493 octets, SHA-256 `0a0df20681e1b772db6f98fb5b7458f137393e3cb312f69969eb9c5093293d43`. Paquet `cm.naxa.widemeet`, minSdk 26, cible 35, ARM 32 et 64 bits. Point d’entrée MainActivity et adresse HTTPS historique contrôlés dans le paquet. Pas de passerelle de boucle locale, de tests ou de signature dans la Release. L’archive des 2 237 classes compilées a pour empreinte d’inventaire `9cb561d01bb773589d8089ff3b4b803993216df05b893b781e4a040e2ed2fcae`. Sortie retirée du banc. Aucune installation de ce fichier non signé.

Les captures de référence, les mesures à froid du code 9, START-01 à 1 500 ms maximum, le lecteur silencieux et les recettes LiveKit précédentes restent associés à leurs preuves d’origine. Aucun nouveau modèle ni nouvelle mesure du corpus vocal. Les 8 erreurs sur 138 mots ne qualifient pas la voix en direct. La validation de son débit exige un banc plus performant autorisé.

La sortie commerciale reste suspendue aux limites d’interaction du tableau, aux raccordements permanents LiveKit et voix, à la livraison FCM externe et à l’admission du circuit de signature historique. Après attribution exclusive seulement, contrôler provenance, certificat, v2/v3, alignement, installation et mise à niveau depuis le code 7 conservant données et préférences. L’évaluation physique reste sous pilotage central. Aucun accès Honor, changement de production, appel réel, notification externe ou intervention sur main.

[Comparaison de la branche de recette restaurée](https://github.com/kenzimayaka-glitch/NAXA/compare/6ec86db1c7df0d225a9a8fad4888109ebdd47724...0bb52733e6e89b809a72db8d026629520d067244) · zéro fichier différent après retrait des capsules et du workflow temporaire.
