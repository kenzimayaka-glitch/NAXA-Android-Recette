# NAXA BTP 0.25 · dossier de recette Honor BND-L21

**Préparation uniquement. Téléphone non sollicité.** Kiosko détient le créneau. Le pilote central examine cette révision et reste seul habilité à accorder le verrou et à déclencher un essai. Aucun workflow exécutable n’est fourni sur cette branche.

## Binaire à utiliser

| Élément | Valeur |
|---|---|
| Version | cm.naxa.btp · 0.25 · code 25 · activité cm.naxa.btp.MainActivity |
| APK public autorisé | [NAXA-BTP-0.25.apk](https://github.com/kenzimayaka-glitch/NAXA/releases/download/naxa-btp-0.25-25/NAXA-BTP-0.25.apk) |
| Octets | 9 805 160 |
| SHA-256 de l’APK | `9f2b1d2c39660a828cc77dfbe5691c1f96c30626ae05b3ee218f2aa73629c3ee` |
| SHA-256 du certificat DER | `a56c862edd5ef41f7bfc5c47fc07e254072a932959fbef29c1f6d19c7605cf7d` |
| Compatibilité déclarée | minSdk 26, targetSdk 36, bibliothèques arm64-v8a et armeabi-v7a |
| Révision Android | [e9b8428a5d4596161e53a9b9926443aaa400cce5](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/e9b8428a5d4596161e53a9b9926443aaa400cce5) |
| Signature et contrôle Android | [Jobly 52243978548](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52243978548) |
| Continuité de départ | [dedc3efd](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/dedc3efdfaf7820b845db700170252e43bf9dcdc/docs/apps/naxa-btp/CONTINUITE_NAXA_BTP.md) |
| Banc privé de référence | [Kiosko 52235967421](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52235967421), succès pour Kiosko uniquement |

Le manifeste binaire des octets archivés a été décodé. Le certificat des blocs v2 et v3 et du bloc JAR correspond au certificat de distribution. La signature CMS du fichier SF a été vérifiée localement. Le SHA-256 de la copie privée et du fichier Jobly concorde avec la release. La signature Android complète a été contrôlée par Jobly. Le téléphone n’a encore livré aucune preuve BTP.

## Remise au pilote central

Le seul code à exécuter après accord est `btp/025/Honor-Btp025.ps1`. Son SHA-256 sur les octets ASCII avec fins de ligne LF est `8f11f783b967cfa15a4a6d131198355cfb9f236b4f255a5841393862051eb589`. Aucun exécutable provenant d’un dépôt public n’est récupéré par le script, hormis l’APK BTP lui-même, dont l’adresse et les empreintes sont fixes. Ne jamais charger le code d’une branche flottante. Le pilote sélectionne le SHA immuable de ce lot privé et vérifie le fichier avant toute exécution.

- Conserver le workflow central sur `main` du seul dépôt privé `kenzimayaka-glitch/NAXA-Android-Recette`. Exécution manuelle `workflow_dispatch` uniquement sur `[self-hosted, Windows, X64, android-physique]`. Exclusivité du pilote, groupe de concurrence `android-physique`, sans annulation en cours. Limite recommandée 12 minutes, lecture seule des contenus, pas de secret applicatif. Le groupe de concurrence seul ne confère aucun droit de lancement.
- Le pilote doit avoir confirmé le téléphone dédié, l’absence de données réelles BTP et l’absence de session client ouverte. Une ouverture sur un compte réel risquerait de reprendre une file existante. En cas de doute, différer. Si Windows PowerShell 5.1, les bibliothèques .NET ou ADB déjà présents ne sont pas utilisables, s’arrêter. Ne modifier ni politique d’exécution, ni pilotes, ni configuration du téléphone.
- Dans son job déjà verrouillé, le pilote peut récupérer cette révision privée par SHA avec le mécanisme de checkout approuvé, sans persistance d’identifiants. Ne charger que le dossier BTP. Le script requiert `BTP_APPROVED_SHA256` égal à l’empreinte du script relu, puis `BTP_PHYSICAL_SLOT` fourni par le pilote sous la forme `cm.naxa.btp/25/<identifiant du run>/<mode>`. Ces marqueurs de contexte ne remplacent pas l’autorisation centrale. Aucun créneau n’est émis ici.
- Commandes de l’étape privée, après les contrôles du pilote, depuis la racine de la révision exacte. La ligne d’installation s’utilise une fois. Le mode d’observation requiert son propre créneau accordé. Ne jamais indiquer la valeur d’un compte ni un code de connexion dans le job.

```powershell
$path = Join-Path $PWD 'btp\025\Honor-Btp025.ps1'
if ((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -ne '8f11f783b967cfa15a4a6d131198355cfb9f236b4f255a5841393862051eb589') { throw 'BTP25 SCRIPT_HASH' }
& $path -Mode InstallAndLaunch
```

Pour une observation après installation, le pilote remplace uniquement le mode par `Observe` après le même contrôle d’intégrité et l’autorisation correspondante. Le script n’installe rien dans ce mode. Exécuter depuis le processeur Windows PowerShell prévu par le pilote. Ne pas forcer le contournement d’une restriction d’exécution.

## Contrôles automatiques une fois le créneau accordé

1. Lecture HTTPS de l’APK fixé, validation de taille, condensat, signature CMS et certificat unique. Aucun code de construction ou de signature, aucune dépendance ajoutée. Si le téléchargement, la politique Windows ou la vérification échoue, arrêt avant ADB.
2. Un seul appareil dans la liste, en état disponible, série conservée uniquement en mémoire. Nouvelle vérification de la cible avant installation et relecture. Modèle exact BND-L21, Android 8.0, API 26. Toute autre cible ou connexion multiple arrête le script.
3. Interrogations limitées à `cm.naxa.btp`. Sans installation existante, double contrôle de l’absence et installation simple. Pour la 0.24, copie temporaire du seul APK BTP, comparaison aux 9 706 856 octets et au SHA-256 `1bd90ff3b0972e43517a09f1f939edcbcdd01bd8d7632fc67ccb2a8c336304f1` du prédécesseur officiel, contrôle du même certificat puis `install -r`. Pour la 0.25, contrôle du fichier installé sans réinstallation. Toute autre version, variante, chemin ambigu ou signature inconnue impose l’arrêt. Aucune désinstallation, rétrogradation, suppression de données, attribution de permission ou injection d’entrée.
4. Version, identité, UID conservé en mise à niveau, relecture intégrale du seul APK installé et contrôle du certificat. Lancement explicite de MainActivity, délai système si disponible et stabilité du processus pendant 10 secondes. Aucun arrêt forcé. Aucun journal brut, image d’écran, arbre d’accessibilité, presse-papiers, liste de notifications ou inventaire d’autres applications.
5. En mode observation, relire l’APK installé puis mesurer pendant 90 secondes les compteurs de rendu propres à BTP et contrôler la présence du même processus toutes les 10 secondes. Le pilote manipule uniquement l’application. Conserver les deux différences numériques de cadres rendus et saccadés. Les mesures sont indicatives. Un compteur indisponible, aucune image ou un redémarrage est un résultat à investiguer, jamais un succès de fluidité.
6. Nettoyage limité aux trois fichiers temporaires APK du répertoire unique de cette exécution sur Windows. Si le job est interrompu, vérifier l’état d’installation avant toute reprise. Aucun nouvel essai automatique.

## Gestes du pilote et preuves physiques complémentaires

Le pilote renseigne pour chaque ligne le run, l’état observé et le résultat parmi réussi, échec, non exécuté ou non applicable. Ne saisir que des références de test, sans identité, numéro, donnée de compte ou capture. Les tests automatiques ne prouvent pas ces lignes.

| Référence | Parcours à effectuer sur le Honor | Preuve attendue et limite |
|---|---|---|
| H01 | Dans l’essai local, ouvrir Dossiers métier puis P016. Utiliser le clavier à l’écran pour les décimales, les touches de retour et le défilement. Exemple fictif PL-QA, révision 2, 6 × 4, nombre 3, vides 2. | Champ visible au-dessus du clavier, action accessible et valeur nette 70 m². Consigner les occultations ou doubles appuis. Ne pas enregistrer si le précédent essai contient déjà cette référence. |
| H02 | Enchaîner sur 90 s de manipulation les cinq onglets, la fiche, le retour Android 8 et le retour au registre. Utiliser les touches ou gestes déjà configurés. | Délai observé, blocage éventuel, compteurs du mode Observe et intégrité du brouillon après reprise. Le retour prédictif moderne ne s’applique pas à l’API 26. |
| H03 | Si deux sessions de recette sont fournies par le pilote, ouvrir uniquement le site synthétique autorisé. Relire une fiche de test déjà partagée. Mettre BTP en arrière-plan puis revenir, sans ouvrir d’application tierce. | Écran protégé, recontrôle du droit, accès autorisé ou refus attendu. Aucun mot de passe ni OTP traité par le script. Sans session synthétique disponible, laisser cette ligne ouverte. |
| H04 | Sur la connexion déjà disponible et autorisée, ouvrir la liste distante. En cas de perte naturelle du réseau, relever l’état d’attente puis actualiser au retour. Aucun basculement Wi-Fi ou données, aucun achat de connexion. | Pas de faux accusé, pas de doublon, même version au retour. Sans interruption réelle, noter la coupure non observée. |
| H05 | Dans la fiche contrôlée de test, ouvrir le sélecteur Android puis annuler sans explorer les documents personnels. Si un justificatif synthétique dédié est déjà disponible dans un emplacement isolé, vérifier l’aperçu de son empreinte et annuler avant envoi. | Retour dans la fiche, aucun fichier étranger ni autorisation globale demandée. L’application utilise le sélecteur de documents. Caméra, micro, NFC, géolocalisation et SMS ne sont pas des dépendances de ce binaire. |
| H06 | Dans Notifications locales, observer le consentement du rappel d’essai et l’état initial. Seulement si le pilote autorise ce changement de préférence BTP sur une session de test, activer puis revenir à l’état initial. Ne pas changer les réglages système. | Sous API 26, aucune demande Android 13 de POST_NOTIFICATIONS n’est attendue. Vérifier l’état du canal uniquement depuis BTP. Le rappel est périodique sur 24 h et conditionné à une échéance. Sans notification naturellement livrée pendant le créneau, conserver la réception et l’ouverture comme non éprouvées. Aucun envoi forcé. |
| H07 | À taille de caractères et langue existantes, vérifier lisibilité, focus, accès tactile au libellé et retour de la boîte de relecture. Si un lecteur d’écran est déjà actif, écouter titre, unité et motif. | Noter le parcours exact, toute perte de focus et les annonces entendues. Ne pas activer de service d’accessibilité ni modifier de paramètre. |
| H08 | Revenir sur la fiche après veille naturelle ou passage en arrière-plan. Confirmer le retour sans doublon et la protection de la session. | Distinguer une reprise du même processus et un véritable redémarrage par Android. Ne pas provoquer de fermeture, de veille ni d’arrêt du téléphone. |

Une fois le créneau terminé, transmettre au pilote les marqueurs de statut, les mesures agrégées et les observations manuelles dépourvues de données privées. La continuité produit sera actualisée après relecture du résultat réel. Un contrôle d’installation réussi ne clôt pas les observations humaines ni les réserves métier antérieures.
