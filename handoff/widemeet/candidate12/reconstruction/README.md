# WideMeet 0.1.11 · code 12 · reconstruction en attente

Ce dossier complète la référence privée [6863fbae](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/6863fbaefe927b425ec3882c71f03b1fc55b00c9/handoff/widemeet/candidate12). Il ne contient ni clé ni paquet installable. Aucun déclencheur. Ne pas signer ni publier.

## Entrées immuables

- [Source Audrey](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/9a4955274b4382d074eef8bf0f58a3417aca5bad) `9a4955274b4382d074eef8bf0f58a3417aca5bad`. Le code 12 reste figé. Exporter les seuls 92 fichiers de production de [manifest.json](../manifest.json), tous vérifiés en mode 100644. Le reste des 141 fichiers demeure hors du build.
- [Jobly 52508376205](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52508376205), Ubuntu 24.04, Temurin 17, Gradle 8.14.3, SDK Android préinstallé, racine apps/android/widemeet/standalone, tâche :widemeet:assembleRelease. Utiliser les options de la [recette de comparaison](compare_unsigned.py) issues du [workflow historique](https://github.com/kenzimayaka-glitch/NAXA/blob/b942571c6d5dd31052412bd34a4b5378325b0720/.github/workflows/wm-delta-19895421.yml). Ne jamais réutiliser une ancienne enveloppe de transfert.
- L’URL approuvée est une entrée distincte du runner via `ORG_GRADLE_PROJECT_WM_AUTH_FUNCTION_URL`. Empreinte de [provenance](../provenance.json) obligatoire. Aucun affichage de sa valeur. Aucun serveur local. Caches déjà préparés, répertoire de travail privé et isolé, sans personnalisation Gradle ni configuration de signature.
- Application `cm.naxa.widemeet` min 26 cible 35. APK de contrôle non signé de 58 359 933 octets, SHA-256 `ba391bba7f9d8af13cbef320b65ec6e15194177fc0e169d9b702524590e712e7`, détruit après contrôle. [Empreintes de référence](../52508376205/measurements.txt) pour manifeste binaire, 2 291 classes et 630 entrées.

## Contrôles séparés

[Jobly 52511642977](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52511642977) a validé le mode répertoire de `export.py` à partir du transfert isolé. 92 fichiers identiques octet par octet, refus de l’altération, de l’absence et du lien symbolique sur le dernier chemin, sans export partiel. 95 entrées au total, dont trois réservées au contrôle. Les chemins hors liste sont exclus. Le [test](exercise.py) n’altère que sa copie temporaire.

Pour une future vérification autorisée sur la branche Jobly dédiée, monter le dépôt Git Audrey complet et immuable en lecture seule. Depuis ce dossier, la commande `python3 compare_unsigned.py "$AUDREY_LOCAL"` vérifie les empreintes, utilise le mode Git local, assemble avec Gradle hors ligne puis confronte le résultat au [contrôleur du code 12](../52508376205/check.py) et aux empreintes attendues. Sortie temporaire supprimée. Ce mode Git et cette reconstruction complète restent à exécuter. Aucun second build n’a été lancé pour reproduire la même preuve. Un écart, y compris sur les octets du ZIP, maintient la suspension et exige un rapprochement avant signature.

## Admission future

Le pilote central doit réserver un créneau et valider la provenance exacte. Utiliser exclusivement le circuit protégé, uniquement après clôture des réserves et comparaison de l’entrée réelle avant signature. Ne pas signer un autre assemblage sans refaire le contrôle de son contenu. Certificat historique SHA-256 `cbdb4125a4d212c9395358eb0254c3692a7fac415b1e261bd5198d62072bd90c`. Contrôler v2 et v3, zipalign, version, paquet, octets et empreinte du nouveau fichier signé. Exiger l’installation initiale sur API 26 et 35 et la mise à niveau sans effacement depuis le code 7 privé authentifié `7cb46041b28f3253330c99909c2ed81ec12e0922580eafd0b78bd0dcd06c6773`, conservation des préférences et données synthétiques. Aucun accès au téléphone par cette recette.

## Réunion

[Inventaire](inventaire.json) des exécutions indépendantes et de leurs empreintes. Les scripts de banc ne doivent jamais rejoindre la Release. Les handlers et modules proviennent exclusivement des chemins et objets Git listés sur la source exacte. Sessions et horloge de test, RPC et transport en mémoire, aucune clé réelle ni média. Les verdicts ne prouvent ni une admission hébergée, ni une transmission, ni une livraison FCM.

[Jobly 52511177482](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52511177482/job/162457089190) a réussi 20 requêtes de test par passerelle puis 3/3 scénarios sur chaque émulateur API 35 et API 26. Les deux verdicts JSON ont le même contenu, avec wm-verdict-26 n° 18141460706 et wm-verdict-35 n° 18140837752. Les numéros d’exécution et les étapes du job distinguent les émulateurs. Branche Jobly dédiée restaurée à contenu identique au départ `d1a89cdbf386cca9049ee6aac2de2daf120494bd` au commit `7fe41dd9ed77aec251dd596cdb95bdb291332294`.
