# Vigil by Naxa 0.1.3 (4) — remise privée au pilote central

**Kit inactif.** Aucun démarrage d’installation ou de workflow. L’accès au téléphone reste exclusivement réservé au pilote central et à son créneau.

[Télécharger l’APK privé](https://github.com/kenzimayaka-glitch/NAXA/releases/download/untagged-7b718b50502304442066/Vigil-by-Naxa-0.1.3-4.apk) · [Brouillon GitHub](https://github.com/kenzimayaka-glitch/NAXA/releases/tag/untagged-7b718b50502304442066) · [Production protégée](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52321057394) · [Vérification du kit et relecture GitHub](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52324856136/job/161828600676)

| Élément | Valeur |
|---|---|
| Source Audrey | `7434f200052654d1f6b1befca057e7e1424212fd` |
| Workflow Jobly | `6477569e3ad75ed25942ea85fe6b2a6ebfa181b1` |
| Paquet | cm.naxa.naxasecurity · version 0.1.3 · code 4 · minSdk 26 · cible 35 |
| APK de distribution privée | Vigil-by-Naxa-0.1.3-4.apk · 11 512 657 octets · actif 959228955 |
| SHA-256 APK | `1a3f79c5c5488b2c7986e2cfaf6d53435f3c6c0bde7ae4b5d8fb9c469a2e0781` |
| SHA-256 certificat | `364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c` |
| SHA-256 verify.py | `e5c80fbd2fb506046a18f348f8922b9fb783e0b5370545fb1eac429acc2cf42f` |
| SHA-256 receipt.json | `c9ce72749594a91a3f6cd55b27583a29942c518b51748571acb17d58c0d4df37` |

L’ancien code 3 sert seulement d’origine pour la mise à niveau. Utiliser le code 4 pour cette remise. Contrôler la provenance de l’APK et les empreintes avant utilisation. Lancer hors ligne `python verify.py --self-test` puis `python verify.py "<APK signé privé>" "<dossier build-tools 35.0.0>"`. Exiger `OFFLINE_CHECK_PASSED`. Suspendre toute remise en cas d’écart.

Relever séparément les saccades sur les passages successifs Accueil, Alertes, Accueil, tiroir, Centre des incidents, retour, Gestion, Alertes. Consigner conditions, images, P90 et P95. Distinguer les mesures physiques de celles des émulateurs.

## Recette réservée au pilote

- Seulement au créneau attribué. Contrôler la version et le certificat installés. Sur l’instance synthétique, noter l’UID, la date de première installation et des repères de langue, thème, local et verrouillage sans collecter de secret. Appliquer la mise à jour signée sans désinstallation ni effacement. Contrôler UID, date, données, lancement à froid, relance, rotation et déverrouillage. Conserver le résultat séparé de l’installation vierge sur émulateur.
- Observer, sans capture des fenêtres sécurisées, les touches et les barres système en clair et sombre, le premier Retour qui ferme le clavier et le second qui revient au catalogue. Vérifier le focus, l’édition après refus et le masquage. Réutiliser la matrice des huit champs déjà documentée.
- Lire avec TalkBack les cinq onglets, rubriques, filtres, résultats, positions, erreurs, action de retour à la recherche et dialogues. Vérifier 100 % et 200 %, trois langues, animations réduites, rotation, geste Retour annulé et terminé si disponible. Consigner la prononciation séparément des assertions Compose.
- Utiliser exclusivement des comptes synthétiques autorisés. Changer de site, refuser puis révoquer une liaison et un droit média de recette. Vérifier l’arrêt de lecture et la purge des formulaires. Aucun flux personnel, captation, appareil commandé, notification externe ni paiement. Ne pas lever FLAG_SECURE.
- Renvoyer uniquement identifiants techniques non sensibles, SHA, compteurs, résultat et écarts. Ne jamais archiver identifiants de session, audio, données personnelles ou captures protégées.
