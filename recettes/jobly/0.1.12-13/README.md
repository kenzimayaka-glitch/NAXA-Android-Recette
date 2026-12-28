# Jobly Public 0.1.12, code 13 — kit privé hors ligne

L’action d’installation est inactive. Elle est réservée au pilote central après attribution du créneau physique. L’archivage ne constitue pas une preuve d’installation sur le Honor.

## Identité

- com.jobly.android, minSdk 24, targetSdk 36, APK de 18998546 octets
- SHA-256 du binaire `043141b789e5de1c0618105fba20487557d6d9a5fa6545c85af0f6d97e137725`
- SHA-256 du certificat historique v2 et v3 `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a`
- [Source du candidat](https://github.com/kenzimayaka-glitch/Jobly/tree/552e6fb02daf4089add0bc3260edd0c87880129b) · [signature, mise à jour 12 → 13, UID, langue et thème conservés](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52313534658)
- [Contrôle éditeur](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52317541573)

Le [commit du payload vérifié](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/commit/fb85891ee418bd5bd20599e54d783819851597da) a été relu par le connecteur GitHub privé, reconstitué et comparé aux 37 empreintes et au SHA-256 global fournis par la CI Jobly. Les blocs 006 et 036 ont changé, les 35 autres conservent leurs identifiants Git. Aucun essai Windows ou Honor du 13 n’est revendiqué. Résultat obtenu sur 37/37 fragments, 18998546 octets et les empreintes ci-dessus. SHA-256 de payload/manifest.json `75433178362ddc5ccc09732620b4424e3583a60a970d5f0ac7210e62224087ea`.

## Contrôle seul

Le dossier payload contient 37 fragments binaires de 524 288 octets au maximum. Le fichier manifest.json en donne l’ordre, les longueurs et empreintes. L’action locale du sous-dossier verify ne demande ni réseau, ni appareil, ni privilège. Elle relit chaque fragment et reconstitue le fichier en mémoire. Le contrôle porte sur le manifeste déterministe complet, le SHA-256 global, les certificats v2 et v3 et le manifeste Android binaire. La vérification cryptographique apksigner est celle du contrôle éditeur sur les mêmes octets.

## Installation réservée au pilote

Ce kit conserve la reconnaissance des versions signées précédentes, y compris les codes 11 et 12. La mise à niveau prouvée pour le 13 sur émulateur part du code 12. La révision source de compilation est distincte du commit de réservation GitHub 5e589b25. L’action utilise Node 24 intégré à Actions. Aucun téléchargement de l’APK, PAT, GitHub CLI, fichier personnel ou modification PowerShell. Aucun déclencheur inclus. Le pilote utilise un workflow privé temporaire sur main, push uniquement avec filtre de chemin et parent exact, run_attempt 1, dépôt privé 1514636164, acteur kenzimayaka-glitch, permissions contents read, verrou android-physique sans annulation et labels self-hosted Windows X64 android-physique. Il épingle la révision finale du kit et relit son code avant exécution. Le bloc suivant ne constitue pas un workflow autonome.

```yaml
- uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683
  with:
    ref: REMPLACER_PAR_SHA_COMPLET_DU_KIT
    sparse-checkout: recettes/jobly/0.1.12-13
    path: jobly-kit
    persist-credentials: false
- name: Contrôle local du fichier d’action
  shell: cmd
  run: |
    @echo off
    cd /d "%GITHUB_WORKSPACE%\jobly-kit\recettes\jobly\0.1.12-13" || exit /b 1
    certutil -hashfile honor.cjs SHA256 | findstr /I /C:"8938d675b87824910913d8bda5c28d49043727f4b8f8ce9209fb7b2131447387" >nul || exit /b 1
- uses: ./jobly-kit/recettes/jobly/0.1.12-13
  env:
    JOBLY_PILOT_SLOT: BND-L21/jobly/13/${{ github.run_id }}
    JOBLY_REVIEWED_SHA256: 8938d675b87824910913d8bda5c28d49043727f4b8f8ce9209fb7b2131447387
    JOBLY_OBSERVE_SECONDS: '0'
```

Un seul Honor BND-L21 Android 8 API 26 éveillé, déverrouillé et réservé, utilisateur 0. Arrêt sur version inconnue, plus récente, signature inattendue ou état ambigu. Aucune désinstallation ni réinitialisation. Vérification de la copie installée, conservation de l’UID en mise à niveau et lancement de Jobly. En cas d’interruption contrôler d’abord l’état installé. Ne jamais injecter à l’aveugle une saisie ou un geste. Aucun compte, envoi ou capture dans le kit.
