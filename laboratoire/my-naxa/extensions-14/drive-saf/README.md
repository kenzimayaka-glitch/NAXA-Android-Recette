# Kit Android Drive sans client OAuth supplémentaire

## Objet et preuve
Ce kit est une brique native de transport d'archives déjà chiffrées, **pas une intégration produit déployée**. Le propriétaire a demandé l'exécution directe le 29 décembre 2026 à 22 h 23, sans relancer de conversation Codex ni reconstruire les APK signés.

- `ArchiveTransfer.java` : flux de sauvegarde sur un **nouveau** document, vérification SHA-256 après relecture, limite de taille, refus en présence d'un document altéré, indisponible ou d'une autorisation non vérifiée. Restauration limitée à la lecture authentifiée pour aperçu ; aucune écriture dans le métier. Le vérificateur fourni par le produit doit valider cryptographiquement le format, le périmètre et la session actuelle. Ne jamais prendre le double de test comme vérificateur.
- `SafArchiveDocuments.java` : sélecteurs Android CREATE_DOCUMENT et OPEN_DOCUMENT avec autorisations temporaires, MIME json et octet-stream, fournisseur de documents compatible. Aucune autorisation de stockage globale, aucun OAuth, aucune clé ou permission Drive permanente.
- `ArchiveTransferTest.java` et `CompileAndRun.java` : **16/16 contrôles JVM réussis**, OpenJDK 21, compilation langage/cible 8 (`--release 8` indisponible sur le poste, avertissements de bootstrap). Pas de preuve Android 8 réelle à partir de cette compilation, et pas de compilation du fichier Android en l'absence de SDK.

Exécution directe : `java CompileAndRun.java`. Aucun réseau, aucune Action, aucune conversation Codex. Les fichiers relus sur GitHub sont identiques au contenu préparé. Le test précédent de dépôt et relecture réels sur Drive est documenté dans [DRIVE.md](../DRIVE.md) ; il ne qualifie pas le client Android.

## Raccordements
Conserver le package Java `cm.naxa.shared.backup` dans les sources du module ou extraire une bibliothèque Android commune. Ne pas écraser la crypto, les droits, les schémas existants ou les quatre clients historiques.

Le parcours hôte (Jetpack Compose, ActivityResultContracts.StartActivityForResult) doit distinguer CREATE_DOCUMENT et OPEN_DOCUMENT, bannir la réutilisation de leur résultat dans l'autre action, vérifier l'identité et les droits métier immédiatement avant chaque opération puis lors du retour, exécuter les I/O hors thread UI, annuler et oublier l'archive et le secret lorsque la session change, et n'appeler la restauration métier qu'après aperçu, validation explicite et nouvel examen de l'autorité. Le mot de passe ou la clé de récupération demeure propre au produit et ne doit pas être stocké dans les URI ou dans Drive.

- Agricolte 12 : le [chemin signé](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/7a528ccd72aa4ebfc3adddf034cd8bbbcc02bec7/apps/android/kultiva/src/main/java/cm/naxa/kultiva/NativeBackupScreen.kt) utilise déjà CREATE_DOCUMENT et OPEN_DOCUMENT. Ne pas réécrire la version signée.
- ZippLe 13 : les écrans [justificatifs](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/96f4f27f327aba7db06ba9aef3740bcabd385057/apps/android/zipple/src/main/java/cm/naxa/zipple/ZippleFinanceBackup.kt) et [registre métier](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/96f4f27f327aba7db06ba9aef3740bcabd385057/apps/android/zipple/src/main/java/cm/naxa/zipple/ZippleBusinessBackup.kt) disposent **déjà** des deux sélecteurs Android, en plus du client Drive financier. Ne pas remplacer ces parcours. Une preuve SAF sur Drive reste requise sur appareil compatible.
- Cotiz, Jobly, NAXA 360, BootiK, BTP, TV et WideMeet : le kit est à brancher sur leurs exports et restaurations métier déjà autorisés, avec les types et limites propres à chacun. Aucun fichier des produits, aucune source officielle ni APK n'a été modifié à ce stade.
- My NAXA, Collect, Edu, Finance, Logistics, RH, Services, SUITE, Vigil : ne pas exporter de donnée institutionnelle sensible vers le Drive personnel d'un agent. La politique de sauvegarde institutionnelle demeure distincte.

Les noms de boutons côté utilisateur doivent être simples : « Sauvegarder », « Restaurer », « Choisir un fichier », « Sauvegarde enregistrée », « Vérification non confirmée ». L'interface doit préciser si Drive est disponible dans le sélecteur et ne jamais annoncer une synchronisation distante à partir de la relecture locale seule. FR/EN/AR, TalkBack et mouvement réduit selon le cahier propre au produit.

## Condition de livraison
La nouvelle sauvegarde automatique Drive n'est plus un bloqueur de livraison commerciale selon la recommandation validée par le propriétaire. Conserver toutes les protections métier et les sauvegardes historiques. Ne pas déclarer une nouvelle intégration active avant compilation et qualification. Google Auth Platform reste inaccessible HTTP 403 ; ne pas contourner la restriction.
