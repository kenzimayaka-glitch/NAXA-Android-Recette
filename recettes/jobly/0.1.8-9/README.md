# Jobly Public 0.1.8 (9) · créneau physique sous contrôle du pilote

**Préparation uniquement. Aucun essai physique Jobly attesté.** Le [run Kiosko 52235967421](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52235967421) confirme le banc Windows et la mise à jour de Kiosko. Il ne prouve aucun résultat pour Jobly.

## Paquet vérifié en amont

[APK Public officiel](https://github.com/kenzimayaka-glitch/Jobly/releases/download/jobly-android-v0.1.8-9/Jobly-0.1.8-9-Public.apk) · [source e2f5db1a](https://github.com/kenzimayaka-glitch/Jobly/tree/e2f5db1a0f791ecd61bf8715e4f1cf0a74cfebd5) · [signature et installation sur émulateur](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52240943076) · [contrôle du téléchargement anonyme](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52242250082)

| Élément | Valeur attendue |
|---|---|
| Fichier | `Jobly-0.1.8-9-Public.apk` · 18 940 474 octets · actif GitHub 956750135 |
| Paquet | `com.jobly.android` · version 0.1.8 · code 9 · minSdk 24 · cible 36 |
| APK SHA-256 | `24e21db3a5d958f0031d95b59c0cdda8639444e56c0ffd80e20b4742d5eceda5` |
| Certificat SHA-256 | `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a` · v2 et v3 |
| Appareil | Un seul BND-L21 sous Android 8, API 26, utilisateur principal |
| Script SHA-256 | `92e9d10202f6efbcb9ba69634225d09e7753057c9c2fe67e0bb25bba55ff3e14` · fichier UTF-8 avec fins de ligne LF |

La version minimale est compatible. L’exécution sur le processeur et la surcouche EMUI du Honor reste à établir. Aucun outil Android supplémentaire à installer. Le téléchargement ne concerne que le binaire signé. Si l’accès au fichier est bloqué sur Windows, le pilote peut avoir préparé le même APK dans `RUNNER_TEMP` sous son nom officiel. Le script en vérifie les octets avant le premier accès au téléphone.

## Remise au pilote Kiosko

Il s’agit d’une action locale **sans workflow déclencheur**. Seul le pilote central peut réserver le banc, examiner le commit privé et lancer un workflow privé après libération du créneau. Aucun lancement sur push. Aucune exécution en parallèle ni en file d’attente pendant le créneau d’une autre application.

1. Le pilote épingle le commit privé complet reçu et vérifie la revue du script et du descripteur. Il fait respecter l’exclusivité globale et le verrou GitHub `android-physique`, sans annuler une autre exécution. Le contrôle de variables du script n’accorde pas l’accès au banc.
2. Uniquement après attribution, utiliser un lancement manuel depuis `main` du dépôt privé, premier essai, permissions `contents: read`, `[self-hosted, Windows, X64, android-physique]`. Utiliser le moteur Node 24 fourni par le runner et le chemin ADB déjà configuré pour Kiosko. Aucun téléchargement de dépendance. Aucun changement de stratégie Windows ni de réglage du téléphone.
3. Le pilote confirme un écran déverrouillé, disponible, exempt de session personnelle Jobly et de travail non enregistré. Laisser le téléphone hors du banc en cas de doute. Ne jamais contourner le verrouillage. Les comptes et les données de démonstration doivent déjà être autorisés.
4. Le fragment ci-dessous appartient exclusivement au workflow manuel du pilote **après son contrôle d’accès**. Remplacer la référence par le SHA complet revu, jamais par une branche. La fenêtre d’observation facultative accepte 0, 60, 120 ou 180 secondes. Ne renseigner aucune identité, donnée de compte ou valeur d’authentification.

```yaml
- uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683
  with:
    ref: SHA_PRIVE_REVU_PAR_LE_PILOTE
    path: jobly-private
    persist-credentials: false
    fetch-depth: 1
    submodules: false
    lfs: false
    sparse-checkout: recettes/jobly/0.1.8-9
- uses: ./jobly-private/recettes/jobly/0.1.8-9
  env:
    JOBLY_PILOT_SLOT: BND-L21/jobly/9/${{ github.run_id }}
    JOBLY_REVIEWED_SHA256: 92e9d10202f6efbcb9ba69634225d09e7753057c9c2fe67e0bb25bba55ff3e14
    JOBLY_SCREEN_READY: unlocked-and-reserved
    JOBLY_OBSERVE_SECONDS: '120'
```

## Contrôles automatiques prévus

- Le script vérifie le contexte privé, le créneau, sa propre empreinte, l’APK complet et les certificats embarqués. La preuve de signature cryptographique vient de la chaîne officielle et Android contrôlera à nouveau l’installation.
- Il refuse plusieurs appareils, un état non autorisé, un autre modèle, une autre API ou un utilisateur secondaire. Aucun identifiant du téléphone n’est publié. Échec fermé si le gestionnaire de paquets ne permet pas de distinguer une absence d’une erreur.
- Première installation confirmée par absence du paquet uniquement. Pour une mise à jour, il récupère seulement le fichier APK installé de Jobly, contrôle son empreinte officielle Public 7 ou 8, son nom, sa version et son certificat puis utilise `install -r --user 0`. Même code 9 identique, pas de réinstallation. Version inconnue, variante Marchand, signature différente, paquet fractionné ou régression de version, arrêt.
- Vérification après opération du paquet, de l’UID en cas de mise à niveau, des octets installés, de l’absence des permissions SMS et de l’état de la localisation Jobly. Aucune permission accordée ni révoquée. Aucune désinstallation, purge, capture, extraction de contenu d’écran ou saisie automatisée.
- Ouverture de `com.jobly.android/.JoblyDeskActivity`, mesure de lancement si fournie, présence du processus aux deux relevés et statistiques des trames Jobly disponibles, sans remise à zéro. Valeurs descriptives seulement. Un processus encore présent ne démontre pas à lui seul la reprise, la fluidité ou l’absence d’erreur. Seul le répertoire temporaire créé par le script est nettoyé.
- Si l’installation est interrompue, le pilote vérifie l’état atteint avant toute nouvelle décision. Aucun nouvel essai automatique. Ne pas rétrograder ni effacer l’application.

## Observation accompagnée sur le Honor

| Contrôle physique | Ce que le pilote observe, sous réserve des autorisations disponibles |
|---|---|
| Saisie et ergonomie | Sur J-084, contrôler le clavier réel et la visibilité des actions, ouvrir puis fermer J-075/J-076, revenir sans valider de consentement. Essayer le bouton Retour matériel, le défilement et le changement d’orientation seulement si déjà actif. Vérifier la zone de navigation EMUI. |
| Candidat | Avec un compte synthétique déjà autorisé et sans déclencher de code, lire une offre de démonstration, revenir à la liste et ouvrir le profil. Vérifier cinq onglets et maintien du contexte après passage manuel en arrière-plan puis retour à Jobly. Aucune candidature, aucun envoi Gmail, aucune publication. |
| Recruteur | Sur une session de démonstration distincte déjà disponible, lire une offre et ses données synthétiques, tester le défilement et la reprise du tableau de bord. Ne pas afficher de fiche réelle, changer un statut, affecter, publier ou contacter. En l’absence de session validée, laisser ce contrôle en attente. |
| Réseau et périphériques | Observer le chargement sur la connexion existante et la reprise après un changement naturel de connectivité. Aucune bascule Wi-Fi, données ou mode avion. Observer le refus de localisation déjà en place sans solliciter de coordonnées. Limiter les essais aux périphériques déjà disponibles sans ouvrir galerie, documents, caméra, microphone ou autre application. |
| J-078 et Android 8 | Vérifier dans Jobly le libellé d’opt-in et l’état des alertes du compte synthétique sans modifier le choix. API 26 n’affiche pas la demande POST_NOTIFICATIONS des API 33+. Le canal, l’opt-in actif et la livraison bilatérale à 90 % ne sont pas prouvés par la permission du manifeste. Ne pas activer de livraison, envoyer de message, ni ouvrir le panneau contenant les notifications privées. |
| Accessibilité et fluidité | Avec les réglages déjà actifs, observer lisibilité, focus, cibles, contraste, retour et animations. Si TalkBack ou la réduction des animations sont déjà actifs, vérifier le parcours avec eux sans modifier leur configuration. Noter les blocages observés au défilement et rapprocher des trames mesurées. Aucun contournement de FLAG_SECURE. |

Après le créneau seulement, consigner l’URL du run, le commit revu, le mode d’installation, les contrôles mesurés, la reprise observée, les incidents et les points non exécutés dans la continuité Jobly. Ne jamais consigner numéro de série, UID, identifiant de compte, contenu privé, secret ni capture.
