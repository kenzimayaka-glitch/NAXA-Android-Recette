# Jobly Public 0.1.10 (11) · créneau physique sous contrôle du pilote

**Préparation uniquement. Aucun essai physique Jobly attesté.** Le [run Kiosko 52235967421](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52235967421) confirme le banc Windows et la mise à jour de Kiosko. Il ne prouve aucun résultat pour Jobly.

## Paquet vérifié en amont

[Archive privée de l’éditeur](https://github.com/kenzimayaka-glitch/Jobly/releases/tag/untagged-82567aef7f277b6bcb91) · [source Android](https://github.com/kenzimayaka-glitch/Jobly/tree/879e3e384cbae695501bd1643afd7021fc49e6d1) · [préqualification](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52257396935) · [signature et installation sur émulateur](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52259147698)

| Élément | Valeur attendue |
|---|---|
| Fichier | `Jobly-0.1.10-11-Public.apk` · 18956858 octets · actif GitHub 957289439 |
| Paquet | `com.jobly.android` · version 0.1.10 · code 11 · minSdk 24 · cible 36 |
| APK SHA-256 | `a60b6d47f6bb1c41525a993cf52cc33e2c299af9acb0255ef6f036e5a012a5c0` |
| Certificat SHA-256 | `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a` · v2 et v3 |
| Appareil | Un seul BND-L21 sous Android 8, API 26, utilisateur principal |
| Script SHA-256 | `117cfe0e576692a22e18c61b7d7a37d72a3f1f419e68098305c87ae88b3553a1` · fichier UTF-8 avec fins de ligne LF |

La version minimale est compatible. L’exécution sur le processeur et la surcouche EMUI du Honor reste à établir. Aucun outil Android supplémentaire à installer. Le pilote habilité récupère l’actif privé 957289439 du dépôt Jobly par le lien ci-dessus ou via l’API GitHub authentifiée `GET /repos/kenzimayaka-glitch/Jobly/releases/assets/957289439` avec `Accept: application/octet-stream`. L’archive est réservée aux personnes disposant déjà de l’accès aux brouillons. Préparer uniquement le fichier `Jobly-0.1.10-11-Public.apk` dans `RUNNER_TEMP` du job réservé, hors dépôt et sans confier de jeton au script. Le script contrôle les octets avant tout accès au téléphone et s’arrête si la copie est absente, liée ou différente. Le pilote retire la copie préparée après essai. Aucun repli sur une version publique.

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
    sparse-checkout: recettes/jobly/0.1.10-11
- uses: ./jobly-private/recettes/jobly/0.1.10-11
  env:
    JOBLY_PILOT_SLOT: BND-L21/jobly/11/${{ github.run_id }}
    JOBLY_REVIEWED_SHA256: 117cfe0e576692a22e18c61b7d7a37d72a3f1f419e68098305c87ae88b3553a1
    JOBLY_SCREEN_READY: unlocked-and-reserved
    JOBLY_OBSERVE_SECONDS: '120'
```

## Contrôles automatiques prévus

- Le script vérifie le contexte privé, le créneau, sa propre empreinte, l’APK complet et les certificats embarqués. La preuve de signature cryptographique vient de la chaîne officielle et Android contrôlera à nouveau l’installation.
- Il refuse plusieurs appareils, un état non autorisé, un autre modèle, une autre API ou un utilisateur secondaire. Aucun identifiant du téléphone n’est publié. Échec fermé si le gestionnaire de paquets ne permet pas de distinguer une absence d’une erreur.
- Première installation confirmée par absence du paquet uniquement. Pour une mise à jour, il récupère seulement le fichier APK installé de Jobly, contrôle son empreinte officielle Public 7, 8, 9 ou 10, son nom, sa version et son certificat puis utilise `install -r --user 0`. Même code 11 identique, pas de réinstallation. Version inconnue, variante Marchand, signature différente, paquet fractionné ou régression de version, arrêt.
- Vérification après opération du paquet, de l’UID en cas de mise à niveau, des octets installés, de l’absence des permissions SMS et de l’état de la localisation Jobly. Aucune permission accordée ni révoquée. Aucune désinstallation, purge, capture, extraction de contenu d’écran ou saisie automatisée.
- Ouverture de `com.jobly.android/.JoblyDeskActivity`, mesure de lancement si fournie, présence du processus aux deux relevés et statistiques des trames Jobly disponibles, sans remise à zéro. Valeurs descriptives seulement. Un processus encore présent ne démontre pas à lui seul la reprise, la fluidité ou l’absence d’erreur. Seul le répertoire temporaire créé par le script est nettoyé.
- Si l’installation est interrompue, le pilote vérifie l’état atteint avant toute nouvelle décision. Aucun nouvel essai automatique. Ne pas rétrograder ni effacer l’application.

## Observation accompagnée sur le Honor

| Contrôle physique | Ce que le pilote observe, sous réserve des autorisations disponibles |
|---|---|
| Saisie et ergonomie | Sur J-084, contrôler le clavier réel et la visibilité des actions, ouvrir puis fermer J-075/J-076, revenir sans valider de consentement. Essayer le bouton Retour matériel, le défilement et le changement d’orientation seulement si déjà actif. Vérifier la zone de navigation EMUI. |
| Masquage et préférences | Sans soumettre de formulaire, avec saisie fictive exclusivement, vérifier le bouton de visibilité, le remasquage après arrière-plan et la séparation du texte et des icônes à la taille déjà active. Vérifier l’affichage des barres EMUI, le logo et le libellé des boutons de langue et de thème. Aucune lecture des mots de passe, OTP ou informations personnelles. |
| Candidat | Avec un compte synthétique déjà autorisé et sans déclencher de code, lire une offre de démonstration, revenir à la liste et ouvrir le profil. Vérifier cinq onglets et maintien du contexte après passage manuel en arrière-plan puis retour à Jobly. Aucune candidature, aucun envoi Gmail, aucune publication. |
| Recruteur | Sur une session de démonstration distincte déjà disponible, lire une offre et ses données synthétiques, tester le défilement et la reprise du tableau de bord. Ne pas afficher de fiche réelle, changer un statut, affecter, publier ou contacter. En l’absence de session validée, laisser ce contrôle en attente. |
| Échéances J-042, J-051 et J-061 | Sans toucher à l’heure du téléphone, sur données synthétiques autorisées, observer le recalage après connexion, le refus sans repère, puis l’état d’une échéance courte connue avant et après une veille naturelle. Comparer à l’heure de référence serveur. Ne pas déclencher de réservation, de réponse ou d’inscription. Noter séparément les cas non disponibles. |
| J-062 et J-096 | Sur une session autorisée, vérifier les limites de dates proposées à la reprise sans publier ni valider de report. |
| Réseau et périphériques | Observer le chargement sur la connexion existante et la reprise après un changement naturel de connectivité. Aucune bascule Wi-Fi, données ou mode avion. Observer le refus de localisation déjà en place sans solliciter de coordonnées. Limiter les essais aux périphériques déjà disponibles sans ouvrir galerie, documents, caméra, microphone ou autre application. |
| J-078 et Android 8 | Vérifier dans Jobly le libellé d’opt-in et l’état des alertes du compte synthétique sans modifier le choix. API 26 n’affiche pas la demande POST_NOTIFICATIONS des API 33+. Le canal, l’opt-in actif et la livraison bilatérale à 90 % ne sont pas prouvés par la permission du manifeste. Ne pas activer de livraison, envoyer de message, ni ouvrir le panneau contenant les notifications privées. |
| Accessibilité et fluidité | Avec les réglages déjà actifs, observer lisibilité, focus, cibles, contraste, retour et animations. Si TalkBack ou la réduction des animations sont déjà actifs, vérifier le parcours avec eux sans modifier leur configuration. Noter les blocages observés au défilement et rapprocher des trames mesurées. Aucun contournement de FLAG_SECURE. |

Après le créneau seulement, consigner l’URL du run, le commit revu, le mode d’installation, les contrôles mesurés, la reprise observée, les incidents et les points non exécutés dans la continuité Jobly. Ne jamais consigner numéro de série, UID, identifiant de compte, contenu privé, secret ni capture.
