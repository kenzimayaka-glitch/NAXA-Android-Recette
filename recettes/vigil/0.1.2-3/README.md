# Vigil by Naxa 0.1.2 (3) — réservé au pilote central

**Inactif.** Ce répertoire n’ouvre aucune connexion et ne déclenche aucune installation. Il ne contient ni APK, ni données d’accès, ni workflow. Il attend une remise authentifiée depuis le circuit officiel Jobly. La version 0.1.1 (2) ne doit jamais être remise comme cette version.

Source Audrey `4860e2fad71e8beee112f91a4d8fa34ba2b255cb` · paquet `cm.naxa.naxasecurity` · Android 8 (26) à cible 35.

## Avant le créneau

1. Conserver `receipt.json` verrouillé tant que le pilote n’a pas validé la provenance de la remise, la tâche d’installation, la signature avec le certificat historique et le SHA-256 du fichier privé téléchargé. Aucune empreinte de Release non signée ne peut remplacer ce contrôle.
2. Seulement à partir de la preuve du job Jobly protégé sur main, renseigner dans un nouveau commit privé contrôlé les valeurs exactes de `joblyRun`, `bytes`, `sha256` et l’état `signed-verified`. Conserver la source, les versions et le certificat. Un reçu local ne prouve pas la provenance à lui seul.
3. Dans ce dossier, lancer `python verify.py --self-test` puis `python verify.py "<APK signé privé>" "<dossier build-tools 35.0.0>"` sur une machine de confiance équipée de Java. Vérifier l’intégrité de l’outil avant usage. Exiger `OFFLINE_CHECK_PASSED`. Toute erreur suspend la remise. Le script n’installe rien.
4. [Qualification isolée](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52301663530/job/161749807741) du vérificateur et du reçu fermé. Cas positif synthétique et dix rejets. Aucune preuve d’installation.

| Objet | SHA-256 avant signature |
|---|---|
| verify.py | `130688cf3b0eda1004e02f9ef587114821b4afce1e07a646abcc7888e8569289` |
| receipt.json | `a11eabbb833f51bfc8618c5ae38c381c3423e75660310a25027f48b98283d785` |

## Recette réservée au pilote

- Seulement au créneau attribué. Contrôler la version et le certificat installés. Sur l’instance synthétique, noter l’UID, la date de première installation et des repères de langue, thème, local et verrouillage sans collecter de secret. Appliquer la mise à jour signée sans désinstallation ni effacement. Contrôler UID, date, données, lancement à froid, relance, rotation et déverrouillage. Conserver le résultat séparé de l’installation vierge sur émulateur.
- Observer, sans capture des fenêtres sécurisées, les touches et les barres système en clair et sombre, le premier Retour qui ferme le clavier et le second qui revient au catalogue. Vérifier le focus, l’édition après refus et le masquage. Réutiliser la matrice des huit champs déjà documentée.
- Lire avec TalkBack les cinq onglets, rubriques, filtres, résultats, positions, erreurs, action de retour à la recherche et dialogues. Vérifier 100 % et 200 %, trois langues, animations réduites, rotation, geste Retour annulé et terminé si disponible. Consigner la prononciation séparément des assertions Compose.
- Utiliser exclusivement des comptes synthétiques autorisés. Changer de site, refuser puis révoquer une liaison et un droit média de recette. Vérifier l’arrêt de lecture et la purge des formulaires. Aucun flux personnel, captation, appareil commandé, notification externe ni paiement. Ne pas lever FLAG_SECURE.
- Renvoyer uniquement identifiants techniques non sensibles, SHA, compteurs, résultat et écarts. Ne jamais archiver identifiants de session, audio, données personnelles ou captures protégées.
