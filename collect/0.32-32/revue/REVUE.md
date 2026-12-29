# Collect 0.32 · Gestes, lecteur d’écran et canal local

**Candidat source de revue, sans APK de distribution.** [16a28676](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/16a28676bf14ac6aa328c5f9a724d20c155e8644) · arbre Android `532c491d92623a288ab6b51068877d4c617cbe3a` · `cm.naxa.collect` · code 32. Branche `qualification/naxa-collect-031-2087ba90`. Base documentaire [2087ba90](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/2087ba90f4bd9ff3f7ef2d63d4588dbbe47cd8f6) et source [f6ed55e4](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/f6ed55e45e44d4845092cb9296234720b30a0f5f). Le code 30, son dossier inactif et ses résultats restent attachés à leurs identifiants.

## Périmètre de preuve

[Correspondance des 181 repères](reperes.tsv) · [Observations par scénario](mesures.tsv) · [Contrat HTTPS](ANNONCES.md) · [Références originales et minutages déjà décodés](../pilotage-029/REFERENCES.md) · [Inventaire d’admission inchangé](../pilotage-030/ADMISSION-CONTRATS.md).

La correspondance rattache neuf repères aux composants ou contrôles concernés. Elle ne transforme pas un contrôle de composant en nouvelle recette de profil. Les 172 autres lignes sont hors du delta. Les 78 recettes internes et 15 acquis V4 ainsi que les observations historiques sur 181 repères, dont les 47 vérifications complémentaires sous session, restent acquis dans leur périmètre. Les six verdicts partiels restent ouverts.

| Jobly | Source vérifiée | Conclusion du job | Retrait de la capsule |
|---|---|---|---|
| [52466875647](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52466875647/job/162308913238) | `9552d7a8081095214663f585a23585dc41311226` | Échec | `12a93314464fe8d0b368f699ce964e23faf79d3d` |
| [52467228257](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52467228257/job/162310067035) | `9552d7a8081095214663f585a23585dc41311226` | Réussi | `4069b606ea904916b3c32c58e142f0ccb536ad27` |
| [52468324843](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52468324843/job/162313646418) | `05a9a016a29b1953035f20d9047b2a21e1782a81` | Échec | `aa21e522ed79fd786c1d1767803b27f32c1864c1` |
| [52470590477](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52470590477/job/162321038639) | `16a28676bf14ac6aa328c5f9a724d20c155e8644` | Échec | `11d15fbba21c501534544b78f050df4df797958e` |
| [52470944859](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52470944859/job/162322198707) | `16a28676bf14ac6aa328c5f9a724d20c155e8644` | Échec | `0a058f558c48153eff01e6749817a1fa1748975d` |
| [52471887526](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52471887526/job/162325290661) | `16a28676bf14ac6aa328c5f9a724d20c155e8644` | Échec | `2c18dc7bbf9a6bd393eac29aa297ea70f98dd7ac` |
| [52473229869](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52473229869/job/162329701221) | `16a28676bf14ac6aa328c5f9a724d20c155e8644` | Réussi | `7cd822b747c1ca287b19b66f6a83b4482dc86185` |
| [52473377025](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52473377025/job/162330166376) | `16a28676bf14ac6aa328c5f9a724d20c155e8644` | Réussi | `54ba898bd02d30286e91a57227890a6085316388` |

Le [premier transfert du pilote](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52469977350) a échoué à la récupération du dépôt depuis le runner, avant tout test. La reprise utilise les trois fichiers identiques du kit vérifié, inclus dans la capsule en deux fragments. La dernière suppression est indiquée dans la colonne de retrait.

La branche dédiée Jobl vérifie l’empreinte de la capsule chiffrée propre à chaque exécution et l’arbre Git complet avant l’ajout des sondes de test et de la configuration locale de débogage. L’image de marque et la photo restent celles du produit. Aucun service hébergé n’est requis par ces parcours. Les identités, permissions, migrations, paramètres officiels et protections ne changent pas. Aucun scénario n’utilise le téléphone partagé.

## Avant et après

### S012 · EV01 · Annonce sur le bouton de thème

La référence DailyFlutterUI, de 7 à 17 s, demande de conserver la fiche et le focus. La [recette précédente](../pilotage-030/TALKBACK-35.md) observait le nouveau libellé au retour du focus. Sur `9552d7a8`, le clic a bien été exercé dans les trois langues, mais la sonde n’a pas retrouvé la confirmation attendue dans les 1 700 ms. L’appel explicite à l’annonce a été retiré. Le composant expose l’état réellement appliqué dans `stateDescription` avec région dynamique polie, sur le même nœud que le libellé de l’action suivante.

Au code 32, le changement demandé sous exploration tactile est aussi confirmé par le composant de message intégré à l’écran. La première sonde conservait la règle Compose et observait le temps du système pendant l’attente. Le job 52470944859 n’a pas établi le motif attendu. L’essai [52473377025](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52473377025) a remplacé cette règle par ActivityScenario et utilisé la vraie horloge de l’activité. Le candidat et les assertions sur le libellé, le focus et la fenêtre d’observation de 1 700 ms sont conservés. Le contrôle part de MainActivity, ouvre l’accès depuis la commande traduite, place le focus d’accessibilité sur le thème et le fait passer du clair au sombre. Le service est Google TalkBack 16.2 compilé depuis `229212fdf5842191d0a93fc95d9ca1423b346866` sur API 35, taille de texte 200 %.

Les trois langues ont réussi. La préférence est sauvegardée, l’état a changé et le focus reste sur le même nœud jusqu’à la vérification du libellé de retour au mode clair. Sans aller-retour de focus, le moteur silencieux a reçu de l’UID TalkBack les motifs « Thème sombre activé », « Dark mode enabled » et « تم تفعيل الوضع الداكن ». Le contrôle porte sur la transmission de ces mots. Il ne certifie pas la prononciation, l’intelligibilité, l’absence de répétition ni le sens de bascule opposé.

### S014, S147, S150 · EV02 et EV09 · Courbe, compteur, arriérés et tournée

Référence Sabir Doctor, passage de 43 à 61 s. Les tracés joignaient des jours sans saisie et les proportions progressaient visuellement à partir de zéro. Le tracé relie désormais uniquement des jours consécutifs enregistrés. Les points changent de rayon et la ligne change d’opacité. Le compteur part de la valeur affichée, avec son montant cible exact disponible dans la sémantique. Le changement de période par glissement horizontal sur le tracé tient compte de l’arabe. Les boutons restent disponibles. Le chargement et l’échec du registre ne montrent aucun ancien total. Le résultat dépend aussi de la session.

Le job 52467228257 a exercé l’entrée `App → open-stats` avec un coffre synthétique. La valeur accessible est passée de 800 à 300 XAF. À 128 ms puis après 430 ms supplémentaires d’horloge Compose, les empreintes des pixels du montant et du graphique diffèrent. Le test vérifie la limite du premier mois, une inversion avant la fin de la transition, le refus d’un glissement court de 32 px et le retour du détail au mois choisi. Le contrôle RTL distinct utilise le composant de statistiques en arabe sombre à 200 %, avec 900 et 300 XAF déclarés. Les deux sens ont réussi. Les données de visite et de registre sont restées intactes.

La sonde de reprise immobilise brièvement la lecture du coffre d’essai. Elle vérifie l’état en cours sans total, puis rend le registre jetable illisible. Après l’échec sans ancien montant ni faux état vide, la restauration du fichier et le bouton Réessayer conduisent au véritable état vide du journal sélectionné. Ce sont des montants déclarés localement. Aucun fonds encaissé ni accès de direction n’en découle.

### S071 et S155 · EV07 · Ventilation du relevé

Le contrôle ChartGeometryTest du job 52468324843 a réussi avant l’échec séparé des scénarios TalkBack. La part de pixels de couleur attendue dans les cadres a été contrôlée pour une couverture complète et un PAR d’essai de 60 %. Les trois barres proviennent de 100, 25 et 50 XAF fictifs. Le test compare le début et la fin du fondu, contrôle les longueurs proportionnelles à 1,2 point de pourcentage près et exige une variation maximale d’un pixel pour les deux barres partielles. Le composant reçoit les lignes synthétiques sans ouvrir de dossier de crédit ni de session client.

### S001 · START-01

**Référence de durée.** Le [pilote final à 1 500 ms](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/279038fa315bfd26a2dac2665db7643388b3985e) remplace uniquement les deux anciens plafonds. Collect intégrait déjà cette durée nominale et maximale, sans temporisation supplémentaire. Le [contrôle Collect](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52473229869) reste rattaché à la révision `16a28676`, avec des mesures distinctes du processus et de l’animation. Aucun rejeu.

[Référence commune finale](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/ADDENDUM_START01.md) · [Prompt Collect](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/applications/NAXA-COLLECT.md) · [NAXA-START01-pilote-279038fa.zip](https://chatgpt.com/api/library/files/libfile_e3f34848ce48819198cd3841d5d4ecbd/download) · SHA-256 de référence `67be40f1fd67a273fabfe492254b9fbc4a4bab35c0060ad903a1f5d44e3ccae6`.

[Addendum de référence](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/24ab538e157a48583f66cb22930c38c74d67630e/docs/apps/kiosko/ADDENDUM_START01.md) · [code pilote](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/fb0df3e9444d60040b1b999cf3c91d03ced23cec/apps/android/kiosko/src/main/java/cm/naxa/kiosko/KioskoFamilyLaunch.kt) · [intégration Collect](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/16a28676bf14ac6aa328c5f9a724d20c155e8644/apps/android/naxa-collect/app/src/main/java/CollectFamilyLaunch.kt) · [empreintes des 60 échantillons](start01.tsv).

Le kit pilote a été contrôlé sous l’empreinte SHA-256 `d6db7e97e261641737fda2fcae227558bbaa8f73bd2014d85620bc4c3e8504b9`. Les 23 rectangles correspondent au registre. Le code pilote et les trois ressources binaires correspondent aux objets Git approuvés. L’atlas, les deux reliefs et la photo de Collect restent des ressources locales. La marque Collect occupe le plan 3 et rejoint le logo mesuré dans la barre d’accueil. Kiosko prend sa place en seconde couronne à largeur réduite pour garder l’encombrement vertical. Les lettres conservent le sens de lecture de chaque marque, y compris sous RTL. Le premier plan peut être retiré au premier geste, à la fin de la lecture locale ou à la pause. La composition reste accessible sans animation lorsque le mouvement est réduit ou que l’exploration tactile est active. Aucune temporisation de session n’a été ajoutée.

Le [premier essai Collect](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52470590477) a réussi sur API 35. Sur API 26, la commande Wi-Fi a été interrompue avant installation. La comparaison exige le même APK. Un deuxième essai (52471887526) s’est arrêté avant installation sur API 26. Android a refusé le broadcast protégé du mode avion. Cette action n’a pas été réessayée. Le banc a ensuite retiré la permission Internet du paquet de débogage et contrôlé son absence dans le manifeste compilé, sans toucher aux paramètres radio ni au manifeste de distribution. Les deux environnements ont été comparés sur ce paquet unique. L’empreinte du paquet **debug** commun est `ba6777168718079eeac29410fc6babb063d59b38c2bb6f2054acfe5f76fd97ce`. Ce paquet n’est pas une livraison.

Les durées ci-dessous correspondent à `TotalTime / WaitTime` en millisecondes fournis par le gestionnaire d’activités pour un démarrage après arrêt du processus, un nouveau lancement au premier plan et une reprise après retour à l’accueil système. Le PID est resté identique après le premier départ. Ces temps incluent ce que mesure Android pour l’activité. Ils ne chronomètrent pas l’animation seule.

| API | Froid | À chaud | Reprise | Échantillons |
|---|---|---|---|---|
| 26 | 1128 / 1133 | 0 / 1 | 78 / 82 | 30 |
| 35 | 3664 / 3677 | 0 / 11 | 46 / 48 | 30 |

Sur activité de démonstration sans données métier, chaque combinaison FR, EN, AR × clair et sombre a fourni cinq images différentes de la scène aux étapes groupe, couronne, focus, photo et arrivée. La sonde vérifie l’alpha, le côté de l’ancrage et la différence jour/nuit. Elle conserve les condensats des PNG créés en mémoire, sans film ni photographie de la fenêtre sécurisée. À l’horloge Compose pilotée, la scène reste active à 1 456 ms demandées depuis la mise en place de la fixture et a disparu après 160 ms supplémentaires. La limite codée est 1 500 ms à partir de la première trame, avec arrondi des avances de test aux trames. Les essais séparés couvrent l’arrêt anticipé, le geste transmis, la pause, le retour sans rejeu et les animations désactivées. Les captures ne mesurent pas les images par seconde d’un appareil physique.

Sur MainActivity, la sonde vérifie FLAG_SECURE, le retour à l’activité et sa recréation sans rejeu puis l’ouverture et la fermeture de la récupération sans soumission. La disponibilité immédiate peut supprimer toute l’animation. Le splash système du manifeste est conservé. Aucune preuve locale ne remplace une qualification de la version commerciale signée.

### S169 et S178 · EV10 · Protocole d’annonce

Le lecteur de réponses utilisé par la distribution est maintenant exercé sur une vraie connexion HTTPS locale. Le job 52467228257 a accepté le document d’essai conforme et refusé huit cas distincts, dont la réponse correctement signée parvenue après plus de trente secondes. Le [contrat détaillé](ANNONCES.md) précise les limites et la vérification du nom d’hôte. Aucun des deux paramètres du service d’annonces hébergé n’est ajouté, modifié ou consulté.

## Provenance et suite

Le transport, les gestes et la reprise du registre ont été exercés sur `9552d7a8`. Les proportions des indicateurs ont été mesurées sur `05a9a016`. Le passage au code 32 modifie notamment l’ouverture, la commande de thème et le conteneur d’accueil. Le calcul et le lecteur HTTPS sont inchangés. Les contrôles inchangés gardent leur SHA d’exécution. Le dossier privé de revue du code 32 ne vaut pas admission. Le précédent dossier de code 30 reste historique.

La revue visuelle complète par combinaison de profil, état, langue et thème, la cadence en conditions réelles et l’écoute humaine ne sont pas établies. P001, P030, P075 et P078 conservent leurs conditions documentaires ou institutionnelles. Les onze dépendances n’ont pas été créées et le lot 044–046 reste non déployé. P095 et P098 demandent encore le canal officiel, l’admission sélective du SHA par le mainteneur, la signature historique et la vérification de mise à niveau. Aucun accord de distribution n’est induit.
