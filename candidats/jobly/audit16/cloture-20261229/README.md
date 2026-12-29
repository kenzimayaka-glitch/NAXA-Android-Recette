# Jobly 0.1.15 · candidat privé du 29 décembre 2026

`Jobly | 5c1200a3881994da936faef2a5c9936e86abeeab | 0.1.15 code 16 | M: ouvert | U: ouvert | I: ouvert | P: ouvert | J-072, J-073, J-080, J-021, J-075, J-078 et lignes du dossier | Pilote et titulaires des droits, coordination de mise en service et justificatifs. Équipe Jobly, qualification sur révision intégrée | 52520309186 | S: non admis`

[Source de fabrication](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/5c1200a3881994da936faef2a5c9936e86abeeab/candidats/jobly) · [CI Jobly 52520309186](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52520309186) · [Lecture CM](cameroun.md) · [Prérequis et retrait](bascule.md)

**Qualification ciblée réussie.** 56 assertions de contrat et 47 sur la photo, puis quatre scénarios sur chaque API 35 et 26, soit huit exécutions réussies. Aucun envoi externe. Les preuves historiques restent rattachées à leurs sources propres.

| Contrôle | Résultat |
|---|---|
| Release éphémère | com.jobly.android, 0.1.15, code 16, min 24, cible 36, 121027802 octets |
| SHA-256 non signé | `28a792b8a4cf854af6d459ec18026dcf227dd12b02bdb089ea035c0b159a3644` |
| SHA-256 du manifeste de 48 entrées | `29cf58fb5886ae0533504f9a1d83bc54dd7c268ddd84b36c5381fdcd5d0ce199` |
| Transmission | 36 fichiers contrôlés sur le runner, dont les 25 entrées Android de fabrication. Les autres travaux du manifeste hors périmètre ne sont pas requalifiés. |
| Contrôles de paquet | CRC, lanceur, Internet, absence de signature, de débogage et des marqueurs de banc recherchés, origine Vercel vérifiée. Aucun profil FCM fourni. |
| Retrait | Capsule chiffrée et workflow retirés de la branche courante. Arbre public final identique à l’arbre initial `7c0754aab4860676e63b02641a6923e42da705c6`. |
| Mise en service | Aucun APK livré. La variante non signée vérifiée sur le runner est supprimée après mesure. Aucune attestation de mise à jour du code 16. |

## Périmètre éprouvé

Le candidat introduit la négociation de lecture locale sur Android et le GET de liste isolé. Les changements de production Android depuis b37b330b sont limités à [Desk](../../apps/android/app/src/main/java/com/jobly/android/Desk.kt), [DirectTalent](../../apps/android/app/src/main/java/com/jobly/android/DirectTalent.kt) et [ReviewApplications](../../apps/android/app/src/main/java/com/jobly/android/ReviewApplications.kt). Les 22 autres empreintes de fabrication Android du manifeste restent inchangées. Le code serveur de photo utilisé au banc était déjà présent sur la base Jobly 2fe020b1. Il est différent de la production. Aucun remplacement du visage, du portrait ou du formulaire d’entrée.

| Cas instrumenté | Contrôle ciblé |
|---|---|
| batchLimit | Consentement de quatre offres, un reçu, un dossier existant, un refus QUOTA exprimé dans le corps, quatrième offre non tentée. Trois envois tentés, un seul accusé traité. Les états restent distincts dans la synthèse. |
| unavailableRetry | HTTP 404 pendant la préparation affiche l’indisponibilité. Nouvelle vérification sans envoi, puis seule la confirmation déclenche la tentative, refus 410 affiché comme clôture. Aucun reçu inventé. |
| marketIsolation | Un changement CM vers SN retire la recommandation CM avant la nouvelle réponse. Le clic suivant ouvre la référence SN. Une seule lecture du profil et de l'historique. Le portrait indisponible propose de réessayer. |
| localContract | Réponses du gestionnaire TypeScript de laboratoire injectées dans le client. Liste CM, détail, dates inconnues, retour et consentement. Deux reçus synthétiques distincts et une finalisation externe. Aucune candidature à un tiers. |

Le programme [local-contract.mjs](../../qa/jobly/local-contract.mjs) injecte des services isolés aux gestionnaires. Il refuse notamment une sélection explicite sans capacité, une capacité doublée et une valeur inconnue. Il appelle le GET propriétaire et la fonction de signature photo sur huit scénarios comprenant absence, mauvais propriétaire, bucket public, exception de stockage, fichier absent, dérivé indisponible, paire normale et ancien format. Il vérifie le cache privé, l'absence de chemin de stockage dans la réponse et le nombre d'accès à la doublure. Les contrôles de base sur JOBLY-PROD sont limités à des lectures agrégées et à des vérifications de structure. Aucune écriture de test.

## Traçabilité et limites

[Manifeste](../../manifest.json) · [Rattachement des entrées, exécution et empreintes](preuves.json) · [Tests Android](../../apps/android/app/src/androidTest/java/com/jobly/android/Variants16Test.kt)

Les 157 références distinctes de 117 destinations ont été rapprochées à la ligne et au symbole avec les sources Kotlin. Les 30 fichiers d’ancrage sont identifiés par objet Git. Les lignes incluent des entrées et des cibles partagées. L’inventaire constate la présence du code. Aucun nouveau verdict visuel individuel n’en est déduit.

Sur huit fichiers liés à l’entrée et la session comparés au [code 15 signé](https://github.com/kenzimayaka-glitch/Jobly/blob/26f2e92591826a2c3d8407c45135319cb12ba2a1/docs/qualification/JOBLY-AUTH-015.md), cinq sont identiques. Les différences de EntrySheet et NativeAuthHero concernent la fin du démarrage et l’ancrage du logo. JoblySession ajoute le nombre d’offres du lot, limité à dix. Aucun changement sur ces huit fichiers depuis b37b330b. Le code 15 reste la référence de signature.

L’émulateur utilise le binaire de test isolé, sans permission Internet dans le manifeste de débogage. L'assemblage Release est distinct et contrôlé avant l’ajout des réponses de test dans androidTest. Aucun envoi, inscription, accès à un compte, collecte manuelle, manipulation du Honor, publication, changement de main ou de production. Aucun résultat d’installation commerciale n’est revendiqué.

## Décision M/U/I/P/S

[Règle commune](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/3aabc92e17f161addb741d380876a590e257f0f0/prompts-maitres/refonte-20261228/REGLES_ADMISSION_SIGNATURE_ANDROID_20261229.md) · [CDC](../../../../docs/qualification/JOBLY-CDC-AFRIQUE-54.md) · [Prompt et addenda](../../../../docs/design/JOBLY-PROMPT-MAITRE-IMMERSIVE-360-20261210.md) · [Rapprochement des 117 destinations](registre-117.tsv)

| Porte | Exigence | Preuve et reste à faire | Responsable |
|---|---|---|---|
| M et I | J-072, J-073, J-080 | [Lecture locale et retour arrière](bascule.md). Le sélecteur doit être coordonné avec le Web et les deux GET. Le client 15 n’a aucun choix de pays transitoire. La permission antérieure du seul GET ne couvre pas cette opération. Les droits d’affichage sont à valider avant activation. | Jobly et pilote de publication, propriétaire pour le périmètre de bascule |
| M et I | J-045, J-072, J-073, J-097, J-098 | Les deux migrations SQL, les deux lectures d’historique et les droits d’abonnement ont les mêmes objets Git entre la base et bcae0956. [Banc PostgreSQL indépendant](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52470953883) avec reçu individuel, deux reçus du lot, clôture, rejeu et concurrence. Les contrôles de rôle sur bulk-check, du plafond après consentement sur POST offre et du retrait sur PATCH recruteur sont encore différents en production. Relier la réception et la relecture durable au même candidat en environnement isolé, puis autoriser séparément les écritures concernées. | Jobly et pilote serveur |
| M et I | J-084, J-025 à J-028 | Conception d’accès préservée. Conserver le contrôle du retour OAuth natif, de l’identité et de la portée sur le profil de distribution réel. Aucune session Google réelle présumée. | Jobly et administrateur de l’authentification |
| M et I | J-075 | [Fiche de confidentialité](../cameroun-interface/J-075.md). L’identité de l’exploitant, son adresse, le contact confidentialité et les durées par traitement restent à attester. Les CGU J-076 approuvées sont conservées. | Exploitant |
| U | J-001 à J-117, en particulier J-057, J-107, J-116, J-117 | Les repères statiques ne certifient pas toutes les interactions ou variantes visuelles. Rattacher les preuves de portrait et gestes aux écrans concernés, y compris profils, thèmes, RTL, grands caractères et accessibilité. Le [dossier antérieur](../gel16/README.md) distingue le rendu du portrait et l'essai de parallaxe. Le GET propriétaire et la signature des images en production ne comprennent pas encore le comportement du candidat. | Jobly |
| U et I | J-021 | [Banc privé R2](../../../../recettes/jobly/jia/volume-20261229/m1/KIT.md). Direction approuvée et dessin inchangé. Le manifeste de livraison indique blocked, asset nul, rendererQualified à faux. L’attestation du 8 décembre signale des droits d’usage déclarés sans approbation de diffusion publique. Aucune des 79 combinaisons qualifiée pour la livraison. Rattacher les attestations de diffusion du personnage et de la voix choisie, la revue de l’actif aux empreintes, les gestes et visèmes à la voix réellement jouée dans la fenêtre frontale ±15°. Conserver les contrôles du moteur. | Titulaire des actifs et équipe Jobly |
| I | J-073 et J-072 | [Observation CM](cameroun.md). Deux insertions datées et une erreur source malgré HTTP 200. Aucun accord des trois éditeurs établi. L’objectif de 300 nouvelles offres licites par pays sur 30 jours reste ouvert. Conserver le traitement borné en laboratoire et documenter le droit par usage avant activation. | Responsable de diffusion et Jobly |
| I | J-078 | [Banc FID](../../../../laboratoire/jobly/notifications-fid-v2-20261229/README.md). L’adaptateur séparé ne certifie pas la remise à distance sur la configuration officielle. La variante de qualification n’embarque aucun profil Google Services. Contrôler l’inscription FID, le changement d’identité, la révocation et l’ouverture par l’utilisateur autorisé avec le pilote central. | My NAXA et Jobly |
| P | com.jobly.android | Geler uniquement après intégration des dépendances et du profil de distribution autorisés. L’empreinte du paquet non signé qualifie l’assemblage concerné et ne devient jamais celle d’un APK commercial signé. | Jobly |
| S | Code 16 | Aucune admission tant que M, U, I, P restent ouvertes. [Signature précédente](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52345650207) sur la branche Jobly dédiée qa/jobly-liquid-014-a00b par le workflow ponctuel jobly-publisher-014.yml. Il est absent de main à la lecture. Ne pas déduire de cette preuve historique une disponibilité actuelle. Coordination centrale pour le créneau, puis certificat, intégrité, installation, mise à niveau sans purge et archivage sur l’artefact unique. Aucun test physique engagé. | Pilote central |
