# WideMeet 0.1.3 code 4 — Remise au mainteneur

**HOLD. Aucun déclenchement automatique et aucun accès au téléphone.** Dossier de préparation. Le candidat n'a pas été signé dans ce lot. Conserver le verrou physique du pilote central.

## Action du mainteneur habilité

À l’ouverture de la fenêtre autorisée de signature, examiner le [workflow Jobly](https://github.com/kenzimayaka-glitch/NAXA/blob/2c696a5d98f6175f495241795ca9593de587cee0/.github/workflows/audrey-famille-widemeet-prod4.yml) et le programme local ci-dessous. Ne pas fusionner le workflow seul. La branche `qa/widemeet-production-233f7694` doit partir de `2c696a5d98f6175f495241795ca9593de587cee0`. La configuration commune est inchangée. Contrôle statique [Jobly 52316723794](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52316723794/job/161800759131). SHA-256 du YAML `8177e1a2b6e56ba2879b382c27dee7143f2c5f99a70503a19471b79d3daf92bb`.

Sur le poste de remise privé Linux habilité, hors CI, avec Python 3.11+, cryptography, git, gh déjà authentifié pour Jobly, OpenSSL 3 et apksigner disponibles. Utiliser le répertoire complet candidate4 et un dossier de sortie privé existant en mode 700. La copie locale du dépôt Audrey doit contenir le commit `233f7694a4c05e25c769c5584727e50a3ba9ca67`. Le script vérifie les objets Git de cette révision, même si la copie de travail est sur une autre branche.

```sh
python3 prepare_delivery.py /chemin/vers/FAMILLE-NAXA /dossier/prive
```

SHA-256 du script `b7f64524d92eb359a445d83f86ec41df350e3716e188eee1323473aaf5f5ee26`. La saisie PREPARER 4 dépose les seules clés publiques de transport temporaires sur la branche de revue. Aucune clé de signature n’est créée. Laisser le processus ouvert, car les clés privées éphémères demeurent en mémoire. Après relecture des deux fichiers, utiliser [la comparaison Jobly](https://github.com/kenzimayaka-glitch/NAXA/compare/main...qa/widemeet-production-233f7694) pour la revue et la fusion autorisées. Vérifier le changement strictement limité au workflow code 4 et à .github/widemeet/transfer-4.json. Écarter les marqueurs de saut de CI du message de fusion. Le déclencheur est exclusivement push sur main modifiant le workflow propre à WideMeet. Les approbations existantes de production restent requises lorsqu’elles sont demandées.

Reporter uniquement le numéro du nouveau run dans le terminal. Le programme contrôle le dépôt, le chemin, l’événement, le SHA de main, les empreintes du workflow et des objets, et le premier essai du run. Il récupère la clé publique du job build, envoie une capsule confidentielle temporaire sur la branche de transport et retire ce fichier dès récupération. En cas d’interruption, contrôler le fichier wm-release-<run>.capsule sur la branche de transfert et n’en retirer que le blob du run concerné. Ne pas réutiliser une paire éphémère. Les copies de la clé de distribution Android historique restent dans le circuit protégé.

## Ce qui doit encore être prouvé

Les 119 entrées sont celles de sources.json. La copie intégrée Jobly fournit 45 fichiers inchangés, le transport fournit 74 textes et l’adresse HTTPS vérifiée. SHA-256 de la provenance canonique `c3f3e2d58c5df1348c5ca4de02314deadef82440f882159bb5a1861fec3d6814`. Le circuit vérifie le DEX, la configuration et les tests avant signature. Le même run doit réussir build, sign et install. Le contrôle de mise à jour intervient sur un émulateur jetable hors réseau après l’essai distinct d’installation vierge. Il exige la même signature, l’installation du code 3, la mise à jour -r vers le code 4, le maintien du premier horodatage d’installation, de l’inode des données et de l’autorisation de notification de test, puis un processus stable. Il ne vérifie pas le contenu d’un compte utilisateur. Aucune commande de ce dossier ne vise le Honor.

Le programme ne fusionne pas la branche, n’approuve pas le déploiement et ne publie aucun APK. Il ne remet le résultat privé qu’après les trois succès, déchiffrement local, signature vérifiée et relecture de l’empreinte. Avant toute publication, contrôler indépendamment package, taille, version, certificat et SHA du fichier, les résultats des parcours et les conditions de commercialisation du produit. Actualiser preparation.json par une nouvelle révision du kit quand ces preuves sont disponibles. Ne pas utiliser les valeurs du code 3 pour le fichier candidat.
