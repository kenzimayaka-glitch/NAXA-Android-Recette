# NAXA Edu 0.7.0 (20) · Honor BND-L21 · API 26

**Préparation seule. Aucun feu vert de lancement ni résultat physique.** Ce paquet privé ne contient aucun workflow. Ne pas fusionner cette branche dans main. Le pilote Kiosko conserve la priorité, l’examen du script, le verrou unique du téléphone et le déclenchement manuel. Ne jamais transmettre de secret, d’identifiant de téléphone ou de compte à ce paquet.

## Identité et intégrité

[Source Audrey](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/477ef1d82041821fe493adc0b9a55fe695be4fc0) · [Inventaire privé](manifest.json) · [Vérification des deux signatures](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52282541073/job/161686106495) · [Modèle opérationnel Kiosko](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52235967421)

- cm.naxa.campus237 · version 0.7.0 · code 20 · minSdk 26 · targetSdk 35 · ARMv7 et ARM64 présents. Manifeste vérifié par aapt, schéma v2 et certificat vérifiés par apksigner.
- APK de 51753558 octets · SHA-256 `ffefa2a6be277370ae8d46657a4b495379ed4ca7b42f0580cbeb2788143ea93f`
- Certificat SHA-256 `d3b48bd40262a915c23bd0a2e98df481a1b048000bdb16fae4a733602221dded`
- [Script PowerShell](Edu20.ps1) en LF · SHA-256 `2b7ae98a37150b8abd3e97ee552fba4772fe2a0fe50050d29e7c75f8d968dade`
- [Inventaire des 72 fragments, empreintes et permissions](manifest.json). L’APK correspond exactement aux octets déjà signés. Il ne faut ni le reconstruire à partir des sources, ni le signer de nouveau.

## Contrat pour le pilote central

1. Examiner ce commit puis extraire **son SHA intégral** dans un dossier temporaire dédié, sans sous-modules, sans identifiants persistants, en lecture seule sur le dépôt. Ne récupérer aucun code exécutable d’une branche flottante. Conserver le verrou partagé du pilote et le runner privé Windows X64 avec les labels self-hosted et android-physique. Aucune planification, aucun déclenchement sur push ou PR.
2. Vérifier le SHA-256 du script avant tout appel. Le mode par défaut Check assemble le fichier en temporaire et vérifie sa taille et son empreinte, puis l’efface sans interroger ADB. Le script est fourni pour examen. PowerShell et ADB n’ont pas été exécutés durant la préparation.
3. Exclusivement après attribution du créneau, dans le workflow privé du pilote sur main, événement workflow_dispatch, première tentative, le pilote peut fournir la variable d’étape non secrète EDU_PILOT_SLOT sous la forme edu20: suivie de l’identifiant de ce run. Cette vérification ne remplace ni l’autorisation, ni le verrou du pilote. Commande réservée à cette étape depuis le dossier extrait, sans changement de politique Windows.

```powershell
powershell.exe -NoProfile -NonInteractive -File .\Edu20.ps1 -Mode InstallAndObserve
```

4. Arrêter si un prérequis manque. ADB déjà présent sous le profil Windows, un seul périphérique autorisé, modèle exact, API 26, ABI ARM, utilisateur principal. Ne pas déverrouiller le téléphone par script. Vérifier que l’opérateur a libéré l’écran avant le démarrage.
5. En cas d’absence confirmée, installation initiale. Pour une mise à niveau, seuls les octets exacts du code 19 préalablement vérifié avec le même certificat sont admis pour `adb install -r`. Un code 20 identique est conservé. Toute autre empreinte, installation fractionnée, erreur ou ambiguïté bloque l’opération. Vérifier l’état atteint avant toute reprise. Ne jamais désinstaller, effacer, rétrograder, forcer l’arrêt, accorder une permission ou modifier un réglage. Comparer la copie du seul APK installé et sa version avec la livraison. Supprimer uniquement le dossier temporaire d’extraction dédié après intervention.
6. Conserver les lignes EDU20, le numéro du run et son SHA. Les durées de lancement, le processus identique lors de la deuxième ouverture et les compteurs graphiques cumulés ont une portée limitée. Une valeur indisponible n’est pas un succès. Aucun résultat automatique ne confirme à lui seul la lisibilité ni les parcours ci-dessous.

## Observations physiques réservées au créneau

Ne consigner que le statut, la version, les durées et un motif générique. Ne pas utiliser de capture, de copie de hiérarchie, de journal système, de coordonnées aveugles, de sélecteur de fichiers personnels, ni lire d’autres applications. Respecter FLAG_SECURE. Ne modifier ni réseau, ni langue du système, ni autorisations. Si un contenu personnel apparaît, interrompre le parcours.

| Point à observer | Action sur le Honor dans NAXA Edu uniquement | Preuve attendue |
| --- | --- | --- |
| Affichage et toucher | Depuis l’accueil, ouvrir la visite d’école fictive intégrée, faire défiler jusqu’aux devoirs et au prêt. Ne pas ouvrir les actions financières. | Texte lisible à la taille courante, commandes accessibles au pouce, pas de chevauchement avec la barre de navigation EMUI. |
| Réactivité réelle | Dans la visite fictive, cocher puis décocher le devoir et réserver puis libérer l’unique livre fictif. | Compteur 0/1 → 1/1 → 0/1, disponibilité restituée, aucune action en double. Relever les saccades observées séparément du rendu initial. |
| Clavier et reprise | Dans la vérification locale de manuel, saisir 9780306406157 puis 9780306406158. Refermer le clavier. Si l’opérateur autorise une interruption naturelle, rouvrir uniquement Edu. | Dernière commande non masquée, distinction valide/invalide, reprise sans écran figé ni affichage privé. Ne pas conclure à une synchronisation sur cette base. |
| Lecture assistée | Si un lecteur est déjà actif, parcourir la visite et revenir. Sinon, noter non exécuté. | Ordre, libellés, état coché et retour audibles. Aucun changement de paramètre ou d’outil. |
| Réseau et droits | Utiliser uniquement une session synthétique explicitement provisionnée dans un environnement isolé compatible avec le binaire. Aucune saisie automatisée. À défaut, se limiter à l’écran d’entrée sans envoi et noter non exécuté. | Distinguer permission INTERNET, réseau réel et service authentifié. Si une liaison synthétique est disponible, vérifier le refus du dossier tiers et la fermeture de session au passage en arrière-plan. |
| Notifications | Sur API 26, vérifier le canal seulement si un compte de laboratoire autorisé et un émetteur synthétique sont disponibles. Observer le comportement initial, le consentement explicite puis le retrait dans Edu. | Aucune alerte nominative. Contrôler l’annulation à la sortie. Ne pas simuler une permission Android 13 ni attribuer un push à une alerte locale. Ne pas consulter le volet des autres notifications. |
| Périphériques | Écran et audio du lecteur déjà actif uniquement. Le manifeste ne demande ni caméra ni microphone. | Ne pas ouvrir de capteurs ni de galerie personnelle. La visioconférence native de production reste non prouvée. |

Le service hébergé était en attente de raccordement. Ne pas créer une école ou un compte dans la production, ni remplacer les origines intégrées à l’APK. Pas de paiement, SMS ou contact réel. Toute preuve dépendante d’un accès absent reste non exécutée.

Après réception des résultats du pilote, rapprocher le SHA du binaire, le run Windows et les observations physiques avec la [continuité](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/main/docs/apps/campus237/CONTINUITE_CAMPUS237.md). Les décomptes du code 20 figurent dans la continuité. Ne pas confondre préparation et exécution.


## Clavier et navigation

Dans le seul scénario synthétique validé par le pilote, vérifier la visibilité des touches, le focus et le contraste en thème clair et sombre. Ne pas lire le presse-papiers personnel. Utiliser uniquement des valeurs de test préparées par l’opérateur. Un premier Retour doit fermer le clavier et laisser les champs intacts. Un second Retour doit quitter le formulaire. Ne transmettre aucune donnée de saisie. Le test Jobly 52269891451 couvre les émulateurs API 26 et 34. Le résultat sur le Honor reste inconnu.

## Décalage horaire du Honor

Ne pas modifier l’heure du téléphone. Le code 20 utilise la date de chaque réponse HTTPS scolaire, une borne de trajet et le temps monotone depuis le démarrage. À la reprise, contrôler la fermeture des vues et des avis expirés. Si une session de laboratoire est disponible, contrôler la connexion et le renouvellement sans journaliser de données de compte. Aucune opération sur le téléphone avant le créneau accordé par le pilote Kiosko. Contrôler le menu, la préférence de langue et le thème après reprise. Pour les alertes privées, autorisation explicite en laboratoire uniquement. Observer le délai, le retrait à la déconnexion et la confidentialité sur écran verrouillé, sans conserver de contenu ni modifier les réglages du téléphone.


## Complément de qualification pour le code 20

Uniquement si les profils de laboratoire sont déjà disponibles, observer le changement de cycle, le retrait après révocation, puis la suppression des informations de période en cas de divergence. Vérifier le masquage des champs de récupération. Ne jamais demander, capturer ni journaliser de facteur, ni changer un compte réel. Un service absent dans le portail reste non évalué sur téléphone.
