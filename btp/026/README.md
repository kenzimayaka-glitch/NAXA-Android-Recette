# NAXA BTP 0.26 · dossier de recette Honor BND-L21

**Préparation uniquement.** Le créneau et le verrou physique restent sous le contrôle exclusif du pilote central. Aucune exécution ni réservation ne découle de ce dossier. Aucun workflow fourni.

## Binaire à utiliser

| Élément | Valeur |
|---|---|
| Version | cm.naxa.btp · 0.26 · code 26 · activité cm.naxa.btp.MainActivity |
| APK BTP | [NAXA-BTP-0.26.apk](https://github.com/kenzimayaka-glitch/NAXA/releases/download/naxa-btp-0.26-26/NAXA-BTP-0.26.apk) |
| Octets | 9 887 136 |
| SHA-256 de l’APK | `05aa774770e5dbdfc5c288991bc0a3848a231b3e125b83b2817c8ade60ccf129` |
| SHA-256 du certificat DER | `a56c862edd5ef41f7bfc5c47fc07e254072a932959fbef29c1f6d19c7605cf7d` |
| Compatibilité | minSdk 26, targetSdk 36. Cible physique prévue Honor BND-L21 sous Android 8.0, API 26 |
| Révision Android | [aae50a601ad4b7466c94eee92a5035cbf3073daf](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/aae50a601ad4b7466c94eee92a5035cbf3073daf) |
| Signature et installation | [Jobly 52263646288](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52263646288) |
| Continuité | [Audrey 1bffb25d](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/1bffb25d2431e3f702905e444afb9a737f30ac9d/docs/apps/naxa-btp/CONTINUITE_NAXA_BTP.md) |
| Publication et relecture publique | [Jobly 52265246442](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52265246442) |

Le premier run Jobly a réussi la signature et l’installation. Seule la publication y a été refusée (HTTP 403). Le second run a publié et relu l’APK. Les signatures v1, v2 et v3 ont été vérifiées avec le certificat historique. Ces résultats ne constituent pas une preuve sur le Honor. Le [dossier précédent](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/95ceb3009f689b4d75328d29f26d24d333a7c9b6/btp/025) reste inchangé.

## Remise au pilote central

Le seul code à exécuter après accord est `btp/026/Honor-Btp026.ps1`. Son SHA-256 sur les octets ASCII avec fins de ligne LF est `02884f83dc00ab667631beca557bc1b118e09ddfd2eec2ead6075374cf56e894`. Aucun exécutable provenant d’un dépôt public n’est récupéré par le script, hormis l’APK BTP lui-même, dont l’adresse et les empreintes sont fixes. Ne jamais charger le code d’une branche flottante. Le pilote sélectionne le SHA immuable de ce lot privé et vérifie le fichier avant toute exécution.

- Conserver le workflow central sur `main` du seul dépôt privé `kenzimayaka-glitch/NAXA-Android-Recette`. Exécution manuelle `workflow_dispatch` uniquement sur `[self-hosted, Windows, X64, android-physique]`. Exclusivité du pilote, groupe de concurrence `android-physique`, sans annulation en cours. Limite recommandée 12 minutes, lecture seule des contenus, pas de secret applicatif. Le groupe de concurrence seul ne confère aucun droit de lancement.
- Le pilote doit avoir confirmé le téléphone dédié, l’absence de données réelles BTP et l’absence de session client ouverte. Une ouverture sur un compte réel risquerait de reprendre une file existante. En cas de doute, différer. Si Windows PowerShell 5.1, les bibliothèques .NET ou ADB déjà présents ne sont pas utilisables, s’arrêter. Ne modifier ni politique d’exécution, ni pilotes, ni configuration du téléphone.
- Dans son job déjà verrouillé, le pilote peut récupérer cette révision privée par SHA avec le mécanisme de checkout approuvé, sans persistance d’identifiants. Ne charger que le dossier BTP. Le script requiert `BTP_APPROVED_SHA256` égal à l’empreinte du script relu, puis `BTP_PHYSICAL_SLOT` fourni par le pilote sous la forme `cm.naxa.btp/26/<identifiant du run>/<mode>`. Ces marqueurs de contexte ne remplacent pas l’autorisation centrale. Aucun créneau n’est émis ici.
- Commandes de l’étape privée, après les contrôles du pilote, depuis la racine de la révision exacte. La ligne d’installation s’utilise une fois. Le mode d’observation requiert son propre créneau accordé. Ne jamais indiquer la valeur d’un compte ni un code de connexion dans le job.

```powershell
$path = Join-Path $PWD 'btp\026\Honor-Btp026.ps1'
if ((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -ne '02884f83dc00ab667631beca557bc1b118e09ddfd2eec2ead6075374cf56e894') { throw 'BTP26 SCRIPT_HASH' }
& $path -Mode InstallAndLaunch
```

Pour une observation après installation, le pilote remplace uniquement le mode par `Observe` après le même contrôle d’intégrité et l’autorisation correspondante. Le script n’installe rien dans ce mode. Exécuter depuis le processeur Windows PowerShell prévu par le pilote. Ne pas forcer le contournement d’une restriction d’exécution.

## Contrôles automatiques une fois le créneau accordé

1. Lecture HTTPS de l’APK fixé, validation de taille, condensat, signature CMS et certificat unique. Aucun code de construction ou de signature, aucune dépendance ajoutée. Si le téléchargement, la politique Windows ou la vérification échoue, arrêt avant ADB.
2. Un seul appareil dans la liste, en état disponible, série conservée uniquement en mémoire. Nouvelle vérification de la cible avant installation et relecture. Modèle exact BND-L21, Android 8.0, API 26. Toute autre cible ou connexion multiple arrête le script.
3. Seul `cm.naxa.btp` est concerné. Double contrôle de l’absence avant installation initiale. Pour la version 24, exiger exactement 9 706 856 octets et SHA-256 `1bd90ff3b0972e43517a09f1f939edcbcdd01bd8d7632fc67ccb2a8c336304f1`. Pour la version 25, exiger exactement 9 805 160 octets et SHA-256 `9f2b1d2c39660a828cc77dfbe5691c1f96c30626ae05b3ee218f2aa73629c3ee`. Vérifier le même certificat et contrôler à nouveau la version, le chemin et l’UID juste avant `install -r`. Vérifier la version 26 sans réinstallation si elle est déjà présente. Arrêt sur toute autre version, variante, identité ou empreinte. Aucune désinstallation, rétrogradation, suppression de données, attribution de permission ni injection d’entrée.
4. Version, identité, UID conservé en mise à niveau, relecture intégrale du seul APK installé et contrôle du certificat. Lancement explicite de MainActivity, délai système si disponible et stabilité du processus pendant 10 secondes. Aucun arrêt forcé. Aucun journal brut, image d’écran, arbre d’accessibilité, presse-papiers, liste de notifications ou inventaire d’autres applications.
5. En mode observation, relire l’APK installé puis mesurer pendant 90 secondes les compteurs de rendu propres à BTP et contrôler la présence du même processus toutes les 10 secondes. Le pilote manipule uniquement l’application. Conserver les deux différences numériques de cadres rendus et saccadés. Les mesures sont indicatives. Un compteur indisponible, aucune image ou un redémarrage est un résultat à investiguer, jamais un succès de fluidité.
6. Nettoyage limité aux trois fichiers temporaires APK du répertoire unique de cette exécution sur Windows. Si le job est interrompu, vérifier l’état d’installation avant toute reprise. Aucun nouvel essai automatique.

## Gestes du pilote et preuves physiques complémentaires

Le pilote renseigne pour chaque ligne le run, l’état observé et le résultat parmi réussi, échec, non exécuté ou non applicable. Ne saisir que des références de test, sans identité, numéro, donnée de compte ou capture. Les tests automatiques ne prouvent pas ces lignes.

| Référence | Parcours à effectuer sur le Honor | Preuve attendue et limite |
|---|---|---|
| H01 | Dans l’essai local, ouvrir Dossiers métier puis P016. Utiliser le clavier à l’écran pour les décimales, les touches de retour et le défilement. Exemple fictif PL-QA, révision 2, 6 × 4, nombre 3, vides 2. | Champ visible au-dessus du clavier, action accessible et valeur nette 70 m². Consigner les occultations ou doubles appuis. Annuler sans enregistrer. |
| H02 | Enchaîner sur 90 s de manipulation les cinq onglets, la fiche, le retour Android 8 et le retour au registre. Utiliser les touches ou gestes déjà configurés. | Délai observé, blocage éventuel, compteurs du mode Observe et intégrité du brouillon après reprise. Le retour prédictif moderne ne s’applique pas à l’API 26. |
| H03 | Si deux sessions de recette sont fournies par le pilote, ouvrir uniquement le site synthétique autorisé. Relire une fiche de test déjà partagée. Mettre BTP en arrière-plan puis revenir, sans ouvrir d’application tierce. | Écran protégé, recontrôle du droit, accès autorisé ou refus attendu. Aucun mot de passe ni OTP traité par le script. Sans session synthétique disponible, laisser cette ligne ouverte. |
| H04 | Sur la connexion déjà disponible et autorisée, ouvrir la liste distante. En cas de perte naturelle du réseau, relever l’état d’attente puis actualiser au retour. Aucun basculement Wi-Fi ou données, aucun achat de connexion. | Pas de faux accusé, pas de doublon, même version au retour. Sans interruption réelle, noter la coupure non observée. |
| H05 | Dans la fiche contrôlée de test, ouvrir le sélecteur Android puis annuler sans explorer les documents personnels. Si un justificatif synthétique dédié est déjà disponible dans un emplacement isolé, vérifier l’aperçu de son empreinte et annuler avant envoi. | Retour dans la fiche, aucun fichier étranger ni autorisation globale demandée. L’application utilise le sélecteur de documents. Caméra, micro, NFC, géolocalisation et SMS ne sont pas des dépendances de ce binaire. |
| H06 | Dans Notifications locales, observer le consentement du rappel d’essai et l’état initial. Ne pas activer le rappel. Ne pas changer les réglages système. | Sous API 26, aucune demande Android 13 de POST_NOTIFICATIONS n’est attendue. Vérifier l’état du canal uniquement depuis BTP. Le rappel est périodique sur 24 h et conditionné à une échéance. Sans notification naturellement livrée pendant le créneau, conserver la réception et l’ouverture comme non éprouvées. Aucun envoi forcé. |
| H07 | À taille de caractères et langue existantes, vérifier lisibilité, focus, accès tactile au libellé et retour de la boîte de relecture. Si un lecteur d’écran est déjà actif, écouter titre, unité et motif. | Noter le parcours exact, toute perte de focus et les annonces entendues. Ne pas activer de service d’accessibilité ni modifier de paramètre. |
| H08 | Revenir sur la fiche après veille naturelle ou passage en arrière-plan. Confirmer le retour sans doublon et la protection de la session. | Distinguer une reprise du même processus et un véritable redémarrage par Android. Ne pas provoquer de fermeture, de veille ni d’arrêt du téléphone. |
| H09 | Après autorisation du pilote, vérifier que la connexion est masquée dans les états qui l’exigent. Si le formulaire est accessible dans le contexte fictif autorisé, vérifier le masquage du champ secret avec une chaîne synthétique sans valeur puis l’effacer sans valider. Ne demander aucun code. | Noter seulement le résultat du masquage. Aucune donnée personnelle, capture ou tentative de connexion. |
| H10 | Avec le même accord, vérifier que les commandes de langue et de thème sont accessibles, nommées, lisibles et atteignables au clavier ou au focus disponible. Ne changer aucune préférence. | Noter leur emplacement, l’état et le résultat. Ne pas conclure sur la restitution vocale si elle n’a pas été observée. |

Aucun envoi de message, aucune opération métier ou externe, aucune donnée personnelle et aucune modification de l’horloge. Si un geste suppose l’une de ces actions, le laisser non exécuté.

Une fois le créneau terminé, transmettre au pilote les marqueurs de statut, les mesures agrégées et les observations manuelles dépourvues de données privées. La continuité produit sera actualisée après relecture du résultat réel. Un contrôle d’installation réussi ne clôt pas les observations humaines ni les réserves métier antérieures.
