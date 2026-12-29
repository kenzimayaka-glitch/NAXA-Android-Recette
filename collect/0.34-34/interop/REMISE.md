# Procédure de remise Collect 0.34 · Inactive

[Avis d’admission à examiner](admission-034.json) · [Contrat My NAXA](README.md) · [Manifestes et preuves de revue](../revue/README.md).

## Éléments rapprochés en lecture seule

| Contrôle | Résultat |
| --- | --- |
| Révision Android | `08f718f4d85093141798f268440ba2ef03475b91`, arbre `dc6759aca8499be87c2fdd2dbb26441904c750ed` |
| Archive des sources de revue | SHA-256 `dfeeced79ee3424a9bac4d5200ac8c3becda5c7c0f1fc059e5b2cd3dd19620dd`. Ne pas substituer cette empreinte à celle du lot officiel. |
| Métadonnées Gradle et AAPT archivées | Variante release, un APK SINGLE sans filtre, cm.naxa.collect 0.34, code 34, minimum 26, cible 36 |
| Entrée | MainActivity exportée avec MAIN et LAUNCHER. Fournisseur cm.naxa.collect.updates non exporté. Sauvegarde et trafic en clair désactivés. Aucun indicateur debuggable ou testOnly actif. |
| Profil de revue | FIRST_JOIN vrai, dix champs vides dans la construction Jobly 52483605086. Le manifeste seul ne prouve pas l’absence de profil. |
| Manifeste Android binaire | SHA-256 `8b74a3f6a3d4685568576be3d473e49a5301ebe85369be46c093ca1b3a307f5d` |
| Fichier de revue | 10712301 octets, SHA-256 `39846b89288a18e63407d29981eaa14615ddd1c59438f877f8e57d013e32eea7`, non signé, inapte à l’installation et à la diffusion |

Le manifeste déclare notamment INTERNET, POST_NOTIFICATIONS et REQUEST_INSTALL_PACKAGES. Les déclarations de notification et d’installation ne valent pas consentement. Aucune permission Android ne constitue une habilitation métier. Ne pas demander d’autorisation d’installation avant consentement. Le rapprochement documentaire utilise les fichiers déjà archivés, sans nouveau build.

## Delta à admettre par le mainteneur

Les pointeurs suivants concernent les fichiers à la révision du candidat. Vérifier à nouveau les blobs et la provenance réellement en vigueur au créneau réservé. S’il y a divergence, effectuer une nouvelle revue. Aucun changement n’a été apporté au circuit protégé.

1. Dans le workflow de référence `.github/workflows/audrey-six-qualification.yml`, définir la provenance **pour Collect seul**. L’ancienne référence 2825ba4223083b64132edc445f8254c8ab53622e ne valide pas le code 34. Conserver les contrôles de l’environnement, de l’événement, du dépôt, de la branche, du chemin et du run autorisé. Ne pas remplacer SOURCE pour les autres applications.
2. Vérifier le commit et le sous-arbre Android, les six images par empreinte et la version Gradle. Dans la proposition spécifique à Collect, aligner la ligne 2 de sources.tsv sur `dc6759aca8499be87c2fdd2dbb26441904c750ed` pour apps/android/naxa-collect. La valeur du fichier au candidat correspond encore au code 25. Comparer les blobs avant toute intégration.
3. Dans release.sh, le chemin historique des lignes 17 à 64 injecte une organisation et interroge un projet. Il est incompatible avec la première adhésion. Faire approuver un chemin Collect isolé imposant les six entrées ORG et PILOT vides, FIRST_JOIN vrai et les quatre paramètres publics préalablement approuvés. Contrôler le nom, l’origine et l’empreinte des clés hors bande. Refuser toute origine ou clé invalide, manquante ou inattendue. Ne pas interroger un projet institutionnel de substitution.
4. Aligner les lignes 76 et 89 pour cm.naxa.collect, 34, 36 et 0.34. Aux lignes 99 à 102, l’assertion DEX historique exige le projet et la clé d’organisation. Pour Collect seul, imposer la correspondance exacte du profil de première adhésion, vérifier l’absence de paramètres ORG et PILOT, de fixtures et de clés privées et confirmer la présence des deux origines et des deux vérificateurs admis dans le binaire. Conserver les autres contrôles. Le gabarit de profil du code 29 n’est pas admissible en l’état.
5. Générer dans Jobly une nouvelle empreinte du lot complet et une empreinte du profil public approuvé. Obtenir l’admission explicite du run sur ces deux empreintes et ce commit. Aucun champ nul ne doit être interprété comme une approbation. Vérifier l’APK non signé, puis la chaîne de signature existante uniquement pendant le créneau attribué. Exiger un seul signataire historique et apksigner v2 ou v3 valide. Relever l’empreinte du fichier après signature et après archivage privé. Comparer au registre de remise indépendant.

## Installation neuve et mise à niveau à exécuter après signature

**Dernier témoin privé documenté** · [0.21, code 21, signature](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/51819060736/job/160203062293) · [installation](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/51819060736/job/160203167341) · [registre des empreintes](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/08f718f4d85093141798f268440ba2ef03475b91/docs/qualification-six/PREUVES.md).

La recherche par métadonnées a retrouvé `NAXA-Collect-0.21-21-Audrey.apk`, 9133416 octets, dans les fichiers privés du propriétaire. Identifiant consigné dans le JSON de remise. Aucun octet de l’ancien paquet n’a été revalidé pendant ce rapprochement. Ne pas reprendre le paquet de revue 0.33 comme témoin.

- SHA-256 du fichier 0.21 attendu · `acc4a27959933fd9bc43b30fe38fb602c3b5f82597af86c27ae12c7f47307c2b`
- SHA-256 du certificat unique attendu sur les deux versions · `edd24d6f2d638d471cfee2d303810985ee42581c2c7996307940a766850a1f9b`

Utiliser exclusivement les émulateurs jetables Jobly API 26 et 35, réseau métier bloqué et données synthétiques. Vérifier l’identité des deux APK, la version, le certificat et les empreintes avant d’ouvrir l’un ou l’autre. Si le registre désigne entre-temps un paquet officiel plus récent, suspendre le choix de la base et faire valider le nouveau témoin. Ne jamais utiliser le téléphone partagé.

| Scénario | Contrôle et condition d’arrêt |
| --- | --- |
| Installation neuve sur émulateur vide | Installer le futur APK signé, ouvrir par le lanceur, vérifier le code 34, la fenêtre protégée, l’adhésion et l’absence de tout droit. Refuser tout accès invité au métier ou toute organisation préremplie. |
| Préparation sur un second émulateur | Installer la 0.21 vérifiée. Enregistrer UID, première date d’installation, préférences réellement disponibles et repères synthétiques observables sans activer une organisation. Aucun compte ou projet réel. |
| Mise à niveau sur ce même émulateur | Utiliser install -r, sans désinstallation, effacement, mode test ni baisse de version. Vérifier maintien de l’UID et de la première installation, version 34, signature et préférences. Contrôler qu’aucun ancien état ne vaut permission. |
| Conservation | Vérifier après arrêt et redémarrage. Ne pas déduire de l’UID seul la conservation des dossiers. Si des données sont masquées faute d’affectation légitime, mentionner précisément ce qui reste non observable. Ne pas exposer les anciens brouillons dans une autre organisation. |
| Canal | Sur origine privée approuvée uniquement, prouver que le retrait coupe aussi le téléchargement, que le dernier paquet disponible ne se réinstalle pas et que la reprise ne change ni version ni empreinte. Une mise à niveau Android directe ne prouve pas la disponibilité du canal. |
| Échec | Interrompre la diffusion et préserver l’installation et les données. Aucun retour par désinstallation. Préparer un correctif de code supérieur si nécessaire. |

La preuve finale doit identifier les numéros Jobly, les deux APK par empreinte et certificat, l’API, le résultat de chaque scénario et les limites observées. Aucun de ces essais signés n’est acquis pour le code 34.
