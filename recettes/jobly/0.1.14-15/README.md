# Jobly 0.1.14 (15) · Kit privé inactif

com.jobly.android · API 24 à 36 (cible 36) · 18998546 octets en 37 fragments.

SHA-256 APK `5e154d087355bbb8f96b5922df356278e957d145f48cf11ab3ac9826650a2abd`

Certificat historique SHA-256 `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a`

[Source](https://github.com/kenzimayaka-glitch/Jobly/tree/70da9f4e3c94ba5f26eead9f9cc36a6d0a75923f) · [Signature et mise à niveau 13 → 15](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52345650207).

Contrôle hors ligne avec node check.cjs. Aucune exécution physique du code 15 dans ce mandat. Les réserves indépendantes du mouvement restent inchangées.

Ce kit conserve la reconnaissance des versions signées précédentes, y compris les codes 11, 12 et 13. La mise à niveau prouvée pour le 15 sur émulateur part du code 13. La révision source de compilation est distincte du commit de réservation GitHub bbbbd93b. L’action utilise Node 24 intégré à Actions. Aucun téléchargement de l’APK, PAT, GitHub CLI, fichier personnel ou modification PowerShell. Aucun déclencheur inclus. Le pilote utilise un workflow privé temporaire sur main, push uniquement avec filtre de chemin et parent exact, run_attempt 1, dépôt privé 1514636164, acteur kenzimayaka-glitch, permissions contents read, verrou android-physique sans annulation et labels self-hosted Windows X64 android-physique. Il épingle la révision finale du kit et relit son code avant exécution. Le bloc suivant ne constitue pas un workflow autonome.

```yaml
- uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683
  with:
    ref: REMPLACER_PAR_SHA_COMPLET_DU_KIT
    sparse-checkout: recettes/jobly/0.1.14-15
    path: jobly-kit
    persist-credentials: false
- name: Contrôle local du fichier d’action
  shell: cmd
  run: |
    @echo off
    cd /d "%GITHUB_WORKSPACE%\jobly-kit\recettes\jobly\0.1.14-15" || exit /b 1
    certutil -hashfile honor.cjs SHA256 | findstr /I /C:"bc6dbbbfe90d03fccbd649ef3b803b16454715ccc3156b6d3be7800ec1d1cdc6" >nul || exit /b 1
- uses: ./jobly-kit/recettes/jobly/0.1.14-15
  env:
    JOBLY_PILOT_SLOT: BND-L21/jobly/15/${{ github.run_id }}
    JOBLY_REVIEWED_SHA256: bc6dbbbfe90d03fccbd649ef3b803b16454715ccc3156b6d3be7800ec1d1cdc6
    JOBLY_OBSERVE_SECONDS: '0'
```

Un seul Honor BND-L21 Android 8 API 26 éveillé, déverrouillé et réservé, utilisateur 0. Arrêt sur version inconnue, plus récente, signature inattendue ou état ambigu. Aucune désinstallation ni réinitialisation. Vérification de la copie installée, conservation de l’UID en mise à niveau et lancement de Jobly. En cas d’interruption contrôler d’abord l’état installé. Ne jamais injecter à l’aveugle une saisie ou un geste. Aucun compte, envoi ou capture dans le kit.
