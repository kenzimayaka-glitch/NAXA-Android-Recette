# Jobly Public 0.1.10, code 11 — kit privé hors ligne

L’action d’installation est inactive. Elle est réservée au pilote central après attribution du créneau physique. L’archivage ne constitue pas une preuve d’installation sur le Honor.

## Identité

- com.jobly.android, minSdk 24, targetSdk 36, APK de 18 956 858 octets
- SHA-256 du binaire `a60b6d47f6bb1c41525a993cf52cc33e2c299af9acb0255ef6f036e5a012a5c0`
- SHA-256 du certificat historique v2 et v3 `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a`
- [Source du candidat](https://github.com/kenzimayaka-glitch/Jobly/tree/879e3e384cbae695501bd1643afd7021fc49e6d1) · [signature, mise à jour 9 → 10 → 11 et installation neuve](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52259147698)
- [Contrôle éditeur](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52285713442) · [Relecture privée indépendante](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52285475986)

Le [commit du payload vérifié](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/commit/49972e6b35f319dcf9ea1d87c4ce3dab7c71b901) a été relu en CI sur Windows X64. Résultat obtenu sur 37/37 fragments, 18 956 858 octets et les empreintes ci-dessus. SHA-256 de payload/manifest.json `638a92ac6b65e7f7bd150ebf346ab9a6ffc33ef5cd0643e23768cdfe914e3abb`. L'ancien lecteur avançait la référence du bloc des chaînes Android avant la lecture des attributs. La base de ce bloc est désormais fixe dans les deux lecteurs.

## Contrôle seul

Le dossier payload contient 37 fragments binaires de 524 288 octets au maximum. Le fichier manifest.json en donne l’ordre, les longueurs et empreintes. L’action locale du sous-dossier verify ne demande ni réseau, ni appareil, ni privilège. Elle relit chaque fragment et reconstitue le fichier en mémoire. Le contrôle porte sur le manifeste déterministe complet, le SHA-256 global, les certificats v2 et v3 et le manifeste Android binaire. La vérification cryptographique apksigner est celle du contrôle éditeur sur les mêmes octets.

## Installation réservée au pilote

Ce kit reprend le kit d9b94f88 et adapte la sonde du run 52282885619. L’action utilise Node 24 intégré à Actions. Aucun téléchargement de l’APK, PAT, GitHub CLI, fichier personnel ou modification PowerShell. Aucun déclencheur inclus. Le pilote utilise un workflow privé temporaire sur main, push uniquement avec filtre de chemin et parent exact, run_attempt 1, dépôt privé 1514636164, acteur kenzimayaka-glitch, permissions contents read, verrou android-physique sans annulation et labels self-hosted Windows X64 android-physique. Il épingle la révision finale du kit et relit son code avant exécution. Le bloc suivant ne constitue pas un workflow autonome.

```yaml
- uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683
  with:
    ref: REMPLACER_PAR_SHA_COMPLET_DU_KIT
    sparse-checkout: recettes/jobly/0.1.10-11
    path: jobly-kit
    persist-credentials: false
- name: Contrôle local du fichier d’action
  shell: cmd
  run: |
    @echo off
    cd /d "%GITHUB_WORKSPACE%\jobly-kit\recettes\jobly\0.1.10-11" || exit /b 1
    certutil -hashfile honor.cjs SHA256 | findstr /I /C:"f5798be713a04c2df476042e3ebd891f1f7b637b975837e1ce31ffe2e8fb057e" >nul || exit /b 1
- uses: ./jobly-kit/recettes/jobly/0.1.10-11
  env:
    JOBLY_PILOT_SLOT: BND-L21/jobly/11/${{ github.run_id }}
    JOBLY_REVIEWED_SHA256: f5798be713a04c2df476042e3ebd891f1f7b637b975837e1ce31ffe2e8fb057e
    JOBLY_OBSERVE_SECONDS: '0'
```

Un seul Honor BND-L21 Android 8 API 26 éveillé, déverrouillé et réservé, utilisateur 0. Arrêt sur version inconnue, plus récente, signature inattendue ou état ambigu. Aucune désinstallation ni réinitialisation. Vérification de la copie installée, conservation de l’UID en mise à niveau et lancement de Jobly. En cas d’interruption contrôler d’abord l’état installé. Ne jamais injecter à l’aveugle une saisie ou un geste. Aucun compte, envoi ou capture dans le kit.
