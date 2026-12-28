# WideMeet 0.1.4 code 5 — Remise au mainteneur

**HOLD. Aucun déclenchement automatique et aucun accès au téléphone.** Dossier de préparation. Le candidat n'a pas été signé dans ce lot. Conserver le verrou physique du pilote central.

## Action du mainteneur habilité

Après attribution explicite du créneau par le pilote central et vérification de la comparaison avec main, examiner le [workflow Jobly](https://github.com/kenzimayaka-glitch/NAXA/blob/200a1482ed632258508aaa8b9bdb27179b951c00/.github/workflows/audrey-famille-widemeet-prod5.yml) et le programme local ci-dessous. Ne pas fusionner le workflow seul. La branche `qa/widemeet-production-fb46dfa9` doit partir de `200a1482ed632258508aaa8b9bdb27179b951c00`. La configuration commune est inchangée. Contrôle statique [Jobly 52392631369](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52392631369/job/162060783544). SHA-256 du YAML `650e27694f4cc86092202abbd457f3b3fd3547ee5e448017cc3a2d266b45fa6b`.

Sur le poste de remise privé Linux habilité, hors CI, avec Python 3.11+, cryptography, git, gh déjà authentifié pour Jobly, OpenSSL 3 et apksigner disponibles. Utiliser le répertoire complet candidate5 et un dossier de sortie privé existant en mode 700. La copie locale du dépôt Audrey doit contenir le commit `fb46dfa9ba07e009a90e485ac7edccdefa01b2fd`. Le script vérifie les objets Git de cette révision, même si la copie de travail est sur une autre branche.

```sh
python3 prepare_delivery.py /chemin/vers/FAMILLE-NAXA /dossier/prive
```

SHA-256 du script `8dd190eb793b4c07ada4f4d75191fe5a1fd6b42fe5efb7db1d9549ec7539d7ac`. La saisie PREPARER 5 dépose les seules clés publiques de transport temporaires sur la branche de revue. Aucune clé de signature n’est créée. Laisser le processus ouvert, car les clés privées éphémères demeurent en mémoire. Après relecture des deux fichiers, utiliser [la comparaison Jobly](https://github.com/kenzimayaka-glitch/NAXA/compare/main...qa/widemeet-production-fb46dfa9) pour la revue et la fusion autorisées. Vérifier le changement strictement limité au workflow code 5 et à .github/widemeet/transfer-5.json. Écarter les marqueurs de saut de CI du message de fusion. Le déclencheur est exclusivement push sur main modifiant le workflow propre à WideMeet. Les approbations existantes de production restent requises lorsqu’elles sont demandées.

Reporter uniquement le numéro du nouveau run dans le terminal. Le programme contrôle le dépôt, le chemin, l’événement, le SHA de main, les empreintes du workflow et des objets, et le premier essai du run. Il récupère la clé publique du job build, envoie une capsule confidentielle temporaire sur la branche de transport et retire ce fichier dès récupération. En cas d’interruption, contrôler le fichier wm-release-<run>.capsule sur la branche de transfert et n’en retirer que le blob du run concerné. Ne pas réutiliser une paire éphémère. Les copies de la clé de distribution Android historique restent dans le circuit protégé.

## Ce qui doit encore être prouvé

Les 122 entrées sont celles de sources.json. La copie intégrée Jobly fournit 44 fichiers inchangés, le transport fournit 78 textes et l’adresse HTTPS vérifiée. SHA-256 de la provenance canonique `800b46a66bd0224de52b51a33616144735164ceebc186e13043c29c39c252071`. Le circuit vérifie le DEX, la configuration et les tests avant signature. Le même run doit réussir build, sign et install. Le contrôle de mise à jour intervient sur un émulateur jetable hors réseau après l’essai distinct d’installation vierge. Il exige la même signature, l’installation du code 3, la mise à jour -r vers le code 5, le maintien du premier horodatage d’installation, de l’inode des données et de l’autorisation de notification de test, puis un processus stable. Il ne vérifie pas le contenu d’un compte utilisateur. Aucune commande de ce dossier ne vise le Honor.

Le programme ne fusionne pas la branche, n’approuve pas le déploiement et ne publie aucun APK. Il ne remet le résultat privé qu’après les trois succès, déchiffrement local, signature vérifiée et relecture de l’empreinte. Avant toute publication, contrôler indépendamment package, taille, version, certificat et SHA du fichier, les résultats des parcours et les conditions de commercialisation du produit. Actualiser preparation.json par une nouvelle révision du kit quand ces preuves sont disponibles. Ne pas utiliser les valeurs du code 3 pour le fichier candidat.
