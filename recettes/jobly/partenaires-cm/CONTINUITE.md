# Continuité Jobly · 29 décembre 2026 · Liens partenaires CM

**Résultat — 16 scénarios synthétiques réussis sur JVM. Activation non autorisée par cette preuve.** Le module ne contient aucun client de flux, écran, accès production ou tâche planifiée. Aucun nombre d’offres réelles n’a été observé. [Règles et plan de validation](README.md).

- [Source privée des deux fichiers Kotlin](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/6f08fe0a6a0c653d379c9d1c3697798bf59933cd/recettes/jobly/partenaires-cm/) à la révision `6f08fe0a6a0c653d379c9d1c3697798bf59933cd`.
- [Exécution Jobly Actions 52435645006](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52435645006/job/162205909263), le 29 décembre de 02 h 46 min 14 s à 02 h 46 min 41 s UTC. Ubuntu 24.04 hébergé, kotlinc-jvm 2.4.21, JRE 17.0.21.1+2, cible JVM 1.8. Le [workflow temporaire](https://github.com/kenzimayaka-glitch/Jobly/blob/9b38883ff56ed37c0c2e5cbff0c5ce205eee0fca/.github/workflows/jobly-display-envelope.yml) a vérifié les deux empreintes avant compilation, exécuté la JVM dans un espace réseau isolé sans privilèges, vérifié 16 succès et `JOBLY_PARTNERS_TESTS=16`, puis supprimé le dossier de travail.
- Empreinte SHA-256 de `PartnerDisplay.kt` — `b516e1bb5feb64ce61e532574a5477920eddf0d7fc759096aaeb8f1a8efaab3d`.
- Empreinte SHA-256 de `PartnerDisplayTest.kt` — `cdbc677d89413535e0e4ece44941bbb0315f50ecff789a67647dc0d87ef8cfb1`.

| Contrôles du banc | Nombre |
| --- | ---: |
| Liste des sources, capacités interdites et refus des permissions invalides | 2 |
| Pays et emploi distant, attribution et lien exact, refus des champs et contacts, limite 300/301, contrôle des URL | 5 |
| Expiration fournisseur, délais de mémoire, rendu WWR, retrait et rejeu, session et droits | 5 |
| Déduplication, taille et échéance du contrat, recul de l’horloge, réveil automatique | 4 |

Les données simulent des entrées déjà réduites à la liste de champs autorisés. Les contrôles ne prouvent ni conformité de données réelles, ni droit contractuel individuel, ni attribution visible sur appareil, ni stock, ni nouvelles offres mensuelles. Le test d’expiration emploie une horloge injectée et un réveil réel du planificateur JVM.

## Traçabilité des reprises et du retrait

La [première tentative privée](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52435047276) a échoué sans étape exécutée. Cause non établie. Le [premier contrôle chiffré](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52435459814) s’est arrêté à la compilation du générateur synthétique ligne 18. Le branchement utilise maintenant les constantes d’énumération explicites. Le banc refuse aussi le mélange d’un code CM et d’une zone mondiale ou d’une exclusion textuelle.

Sur le canal Jobly autorisé, seuls des fichiers chiffrés à usage unique ont transité par la branche publique. X25519 éphémère, HKDF-SHA256 et AES-256-GCM avec liaison au numéro d’exécution. Les capsules ont été retirées après récupération. L’historique Git conserve du chiffré. Les clés privées temporaires ne sont pas archivées. L’artefact de négociation ne contient que la clé publique. [Retrait final du workflow](https://github.com/kenzimayaka-glitch/Jobly/commit/97eb409b6b87954640f77a0783b5c0368323f618) et vérification de l’arbre identique à celui de `2fe020b1` — `7c0754aab4860676e63b02641a6923e42da705c6`. Le workflow privé temporaire a également été retiré.

Aucun changement du worker 546, de son registre ou du cron. Aucun import, compte, crédit, paiement, déploiement, accès au téléphone ou signature d’APK. Le candidat Android, l’authentification et J’IA restent inchangés.
