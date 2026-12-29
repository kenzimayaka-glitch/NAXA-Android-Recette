# WideMeet · Recettes indépendantes du code 8

**Inactif**. Ces fichiers sont conservés hors de tout projet compilé et hors du kit de signature. Source [31914faba44863117e65a1ef355cda0599f542b8](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/31914faba44863117e65a1ef355cda0599f542b8). Le kit [bd18f2c8d793b2a2ef78206b5fbaca874e322e44](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/bd18f2c8d793b2a2ef78206b5fbaca874e322e44/handoff/widemeet/candidate8) reste inchangé.

| Fichier | SHA-256 du contenu UTF-8 |
|---|---|
| latence/timing.mjs | `fbe690bb0d34f5c2466a1ab61dbb39445a8ccdb0f480173263b37d16c20b4f14` |
| cadence/timing.mjs | `0513b232a28b54803c328f43a2cc8ebfc1879bde8820fae59481d8a7060d1314` |
| compose/InteractionDeltaTest.kt | `fd5479acb3e7f5c7e4842111fd8f95cca086e635c61b5b72a024da4777c8b358` |
| diagnostic/timing.mjs | `3d3d021548231d9576c36d6d7ba69ed1fe22c4fd6349c49c2f201bbeded0a25d` |
| prechargement/timing.mjs | `d319d03feba5239213e8eb3a2c08a027628b346002b86e1e0107f820d5a0513a` |

Uniquement sur un banc jetable Jobly Ubuntu 24.04 à quatre processeurs logiques, sans compte, sans accès à une salle, sans microphone. Les quatre fichiers timing.mjs ont été fournis séparément et uniquement en mémoire de travail du banc au chemin scripts/widemeet/host/lab/timing.mjs. Ils nécessitent les dix fichiers vocaux du candidat, eSpeak NG, FFmpeg, Python avec les dépendances figées du dépôt, Node et le modèle Medium vérifié du même banc. La phrase de mesure est fictive. Le point de sortie est la requête d’écriture interne lorsque le traitement est admis. Le résultat ne représente pas un envoi.

- Latence avec états de politique et perte d’accusé. [Run 52441991558](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52441991558).
- Cadence, tranches de 20 ms et démarrage du modèle. [Run 52442515476](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52442515476).
- Android. Une seule classe ajoutée aux tests de la révision dans apps/android/widemeet/src/androidTest/java/cm/naxa/widemeet. L’APK Debug force une adresse de boucle locale, données de laboratoire, radios désactivées sur l’API 35, animations activées, matériel d’émulateur vérifié. Aucun identifiant de production et aucune capture. [Run 52442270915](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52442270915).

Les workflows et les clés éphémères de transport ne sont pas réutilisables. Aucune action sur main. Aucune signature. Aucun ADB physique.

- [Diagnostic de démarrage](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52442831628) et [sonde avec chargement anticipé](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52443237878). Les deux sondes sont invoquées avec les arguments primary puis alternate sous Node, une exécution distincte pour chaque phrase. Chaque assertion de langue reste obligatoire. Le critère global a échoué sur les deux bancs. Les contrôles de performance et de fidélité restent distincts.
- [API 26 x86_64](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52443307618), même classe et même manifeste. Les adaptations du profil de l’émulateur sont extérieures aux sources et aux assertions. Les radios du profil API 26 ne sont pas déclarées coupées. L’application du banc est configurée pour le bouclage local et les interactions utilisent des réponses synthétiques.

