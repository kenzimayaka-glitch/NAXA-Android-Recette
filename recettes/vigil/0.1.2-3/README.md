# Vigil by Naxa 0.1.2 (3) — remise privée au pilote central

**Kit inactif.** Le reçu est lié au fichier Android signé. Ce dépôt ne démarre aucune installation. Les conditions d’attribution du téléphone et les droits existants sont inchangés.

[APK officiel privé](https://github.com/kenzimayaka-glitch/NAXA/releases/download/untagged-b8ee1f28b0fedca98707/Vigil-by-Naxa-0.1.2-3.apk) · [Brouillon GitHub](https://github.com/kenzimayaka-glitch/NAXA/releases/tag/untagged-b8ee1f28b0fedca98707) · [Production Jobly](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52303679574) · [Archivage et relecture](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52307299732) · [Contrôle hors ligne sur le binaire signé](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52307724615/job/161770241340)

| Objet | Valeur |
|---|---|
| Source Audrey | `4860e2fad71e8beee112f91a4d8fa34ba2b255cb` |
| Commit de signature | `870e965c619a06c5c65f9b29f36d9f65c45c1f09` |
| Paquet | `cm.naxa.naxasecurity` · 0.1.2 (3), minSdk 26, cible 35 |
| Distribution privée | `Vigil-by-Naxa-0.1.2-3.apk` · 11 512 657 octets · actif GitHub 958724833 |
| SHA-256 APK | `9ab7552b5bff3abb1948e37564fbfd7ed34ebcfd29c89c1f33a6a6d549910022` |
| SHA-256 certificat historique | `364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c` |
| SHA-256 verify.py | `130688cf3b0eda1004e02f9ef587114821b4afce1e07a646abcc7888e8569289` |
| SHA-256 receipt.json | `898befbd3ed6a84d9b9ab38969f420353efca388dc709c572be533cc08cbb2a9` |

Seul le code 3 ci-dessus correspond à cette remise. Le code 2 sert à l’essai de mise à niveau. Conserver la visibilité privée et vérifier la provenance dans les résultats des jobs épinglés avant de déposer l’APK auprès du pilote.

Télécharger le fichier avec le compte GitHub habilité. Dans ce répertoire, sur un poste de confiance équipé de Java et du SDK, exécuter `python verify.py --self-test` puis `python verify.py "<APK signé privé>" "<dossier build-tools 35.0.0>"`. Exiger `OFFLINE_CHECK_PASSED` sur le fichier obtenu. Le reçu et le script n’ouvrent aucune connexion. Suspendre la remise en cas d’erreur.

## Recette réservée au pilote

- Seulement au créneau attribué. Contrôler la version et le certificat installés. Sur l’instance synthétique, noter l’UID, la date de première installation et des repères de langue, thème, local et verrouillage sans collecter de secret. Appliquer la mise à jour signée sans désinstallation ni effacement. Contrôler UID, date, données, lancement à froid, relance, rotation et déverrouillage. Conserver le résultat séparé de l’installation vierge sur émulateur.
- Observer, sans capture des fenêtres sécurisées, les touches et les barres système en clair et sombre, le premier Retour qui ferme le clavier et le second qui revient au catalogue. Vérifier le focus, l’édition après refus et le masquage. Réutiliser la matrice des huit champs déjà documentée.
- Lire avec TalkBack les cinq onglets, rubriques, filtres, résultats, positions, erreurs, action de retour à la recherche et dialogues. Vérifier 100 % et 200 %, trois langues, animations réduites, rotation, geste Retour annulé et terminé si disponible. Consigner la prononciation séparément des assertions Compose.
- Utiliser exclusivement des comptes synthétiques autorisés. Changer de site, refuser puis révoquer une liaison et un droit média de recette. Vérifier l’arrêt de lecture et la purge des formulaires. Aucun flux personnel, captation, appareil commandé, notification externe ni paiement. Ne pas lever FLAG_SECURE.
- Renvoyer uniquement identifiants techniques non sensibles, SHA, compteurs, résultat et écarts. Ne jamais archiver identifiants de session, audio, données personnelles ou captures protégées.
