# Jobly Public 0.1.11, code 12 — kit privé hors ligne

L’action d’installation est inactive. Elle est réservée au pilote central après attribution du créneau physique. L’archivage ne constitue pas une preuve d’installation sur le Honor.

## Identité

- com.jobly.android, minSdk 24, targetSdk 36, APK de 18998546 octets
- SHA-256 du binaire `97a7329700499338f9508231ca5c8be19f3e6b279a1b8a0bc22ac444d5128fe9`
- SHA-256 du certificat historique v2 et v3 `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a`
- [Source du candidat](https://github.com/kenzimayaka-glitch/Jobly/tree/a9a762f1632069cfa0fc78c9261811376d08a8f1) · [signature, mise à jour 11 → 12, UID et préférence de langue conservés](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52303249617)
- [Contrôle éditeur](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52304231522) · [Relecture privée indépendante](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52304137513)

Le [commit du payload vérifié](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/commit/c3b78acf292cb829e82a9003d5070a0fa03b6873) a été relu en CI sur Windows X64. Résultat obtenu sur 37/37 fragments, 18998546 octets et les empreintes ci-dessus. SHA-256 de payload/manifest.json `ecd216a7f08b62d4834a2e7309432865a3cef4ca4f1172d9efcc0ec0f4008e28`.

## Contrôle seul

Le dossier payload contient 37 fragments binaires de 524 288 octets au maximum. Le fichier manifest.json en donne l’ordre, les longueurs et empreintes. L’action locale du sous-dossier verify ne demande ni réseau, ni appareil, ni privilège. Elle relit chaque fragment et reconstitue le fichier en mémoire. Le contrôle porte sur le manifeste déterministe complet, le SHA-256 global, les certificats v2 et v3 et le manifeste Android binaire. La vérification cryptographique apksigner est celle du contrôle éditeur sur les mêmes octets.

## Installation réservée au pilote

Ce kit reprend la révision privée 62eca244 du code 11 installé en recette 52289080247. La révision source de compilation est distincte du commit de réservation GitHub 511d1544. L’action utilise Node 24 intégré à Actions. Aucun téléchargement de l’APK, PAT, GitHub CLI, fichier personnel ou modification PowerShell. Aucun déclencheur inclus. Le pilote utilise un workflow privé temporaire sur main, push uniquement avec filtre de chemin et parent exact, run_attempt 1, dépôt privé 1514636164, acteur kenzimayaka-glitch, permissions contents read, verrou android-physique sans annulation et labels self-hosted Windows X64 android-physique. Il épingle la révision finale du kit et relit son code avant exécution. Le bloc suivant ne constitue pas un workflow autonome.

```yaml
- uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683
  with:
    ref: REMPLACER_PAR_SHA_COMPLET_DU_KIT
    sparse-checkout: recettes/jobly/0.1.11-12
    path: jobly-kit
    persist-credentials: false
- name: Contrôle local du fichier d’action
  shell: cmd
  run: |
    @echo off
    cd /d "%GITHUB_WORKSPACE%\jobly-kit\recettes\jobly\0.1.11-12" || exit /b 1
    certutil -hashfile honor.cjs SHA256 | findstr /I /C:"faf7a73c3131ed6c5093f4c8408fd5aac69c9ab52be0db02a82a46105ac417ef" >nul || exit /b 1
- uses: ./jobly-kit/recettes/jobly/0.1.11-12
  env:
    JOBLY_PILOT_SLOT: BND-L21/jobly/12/${{ github.run_id }}
    JOBLY_REVIEWED_SHA256: faf7a73c3131ed6c5093f4c8408fd5aac69c9ab52be0db02a82a46105ac417ef
    JOBLY_OBSERVE_SECONDS: '0'
```

Un seul Honor BND-L21 Android 8 API 26 éveillé, déverrouillé et réservé, utilisateur 0. Arrêt sur version inconnue, plus récente, signature inattendue ou état ambigu. Aucune désinstallation ni réinitialisation. Vérification de la copie installée, conservation de l’UID en mise à niveau et lancement de Jobly. En cas d’interruption contrôler d’abord l’état installé. Ne jamais injecter à l’aveugle une saisie ou un geste. Aucun compte, envoi ou capture dans le kit.
