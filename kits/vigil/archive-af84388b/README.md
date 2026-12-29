# Vigil · Rapports de site et fournisseur de documents isolé

## Périmètre

Les opérations B6.26 et B6.27 portent sur le rapport agrégé des sept derniers jours pour le site actif. Le serveur reste la référence. La restauration consiste à déchiffrer et consulter une copie, sans import en base. Le chiffrement AES-256-GCM déjà en place s'appuie sur AndroidKeyStore. La clé dépend de l'installation, du membre, de l'organisation et du site. Le type du contenu est lié par les données authentifiées. Une copie privée ne permet pas une restauration après perte de la clé ou sur un second appareil.

Le §22.11 (NS-34) du cahier NAXA Security impose de protéger les objets et d'en maîtriser le partage. La politique du module commun interdit les données institutionnelles sensibles de Vigil sur le Drive personnel de l'agent. Un URI content:// ne certifie pas le tenant du fournisseur. Aucun sélecteur ni transfert externe n'est ajouté en distribution. La future sauvegarde Drive automatique, non bloquante, nécessiterait une destination institutionnelle vérifiée et une procédure approuvée de récupération des clés. Aucun accès OAuth n'est requis pour cette qualification.

## Reconstitution privée

1. Contrôler chaque entrée de manifest-source.json sur la source Audrey indiquée dans les résultats. Chaque valeur donne le mode, le SHA Git du blob et sa longueur en octets. L'empreinte du manifeste est calculée sur les octets JSON triés et compacts, sans saut de ligne final.
2. Construire le banc dans un répertoire jetable à partir de manifest-banc.json. Ajouter les fichiers Debug et VigilArchiveScopeTest de la même source. Appliquer overlay/ uniquement au banc. Sur API 26, appliquer aussi api26/ en dernier et comparer avec manifest-banc-api26.json. Seul le manifeste Debug change, pour enlever la permission Internet. Le descripteur de débogage remplace celui du banc et limite le fournisseur non exporté à cache/archive-lab.
3. Ajouter ArchiveTransfer.java et SafArchiveDocuments.java sous apps/android/naxa-security/src/androidTest/java/cm/naxa/shared/backup/ depuis [la version commune homologuée](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/b1cff904cab4ac6fa6ce66cdf448784a311b481c/laboratoire/my-naxa/extensions-14/drive-saf). Comparer les blobs au manifeste du banc. Le code commun ne fait pas partie de la distribution.
4. Gradle 8.14.3, projet apps/android/naxa-security/standalone, tâches :naxa-security:assembleDebug et :naxa-security:assembleDebugAndroidTest. Sur émulateur Jobly jetable exclusivement, le script instrumentation-api35.sh ou instrumentation-api26.sh prend le niveau API correspondant en argument et exige le périphérique virtuel attribué. Aucun APK ou jeu de clés n'est conservé ici.

## Limites de la preuve

Le fournisseur Android local manipule de vrais octets chiffrés. Les URI, résultats d'intention, comptes, réponses d'habilitation et de rapport sont synthétiques. Aucun test interactif du sélecteur Google, transfert Drive, essai de synchronisation ni essai de reprise après désinstallation. Aucun test des autres chantiers. La recette ne signe ni n'admet une nouvelle Release. Les empreintes des précédentes versions ne s'appliquent pas à la source modifiée.

## Contrôles à l'entrée Android du coffre

| Scénario | Assertion |
|---|---|
| sevenDaysAndReadOnlyPreview | Requête sur sept jours, marqueur absent du chiffré, relecture identique sans seconde requête de rapport et sans changement du fichier. |
| revokedDuringReportPreservesCopy | Perte du rôle pendant la génération. Ancien chiffré inchangé et consultable seulement après réhabilitation. |
| ownerManagerAndRefusals | Propriétaire et responsable autorisés. Opérateur, observateur et agent refusés. Adhésion inactive ou session expirée refusées. |
| wrongMemberSiteAndOrganisationWithExistingKeys | Clés indépendantes présentes pour les autres périmètres. Chaque clé ouvre son propre rapport et refuse l'archive étrangère. |
| authenticationAndSizeBoundary | Bit inversé, troncature, tableau vide et dépassement de 2 Mio rejetés. Copie locale altérée refusée sans réécriture. |
| cancellationBeforeCommitPreservesCopy | Annulation pendant la réponse du rapport. La copie initiale conserve les mêmes octets. |
| encryptedPrivateDocumentRoundtrip | Écriture et relecture au moyen du fournisseur local, empreinte SHA-256 et égalité binaire. Réouverture du même descripteur en écriture refusée. Suppression du rapport initial puis restitution du contenu pour aperçu sans réécriture locale. |
| revocationAndDamagedDocument | Export sans droit refusé avant création. Import en aperçu refusé après désactivation ou troncature. |
| cancelledAndNonContentResultsAreInert | Intentions de création et d'ouverture sans droit persistant, deux annulations et URI file refusés, aucun fichier créé. |

## Provenance

- [Delta Audrey](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/af84388b8f8eb3519167b407b8b29173eff8e0f7) depuis 743886161b3331ab302b37bb5ac8abdd95ed56e7. Le candidat historique d597ec70 est conservé.
- Manifeste source de distribution, 105 entrées et 1581626 octets de fichiers. SHA-256 du manifeste `89eb3e680b952064a0ba7661d645f3fb198b59c8ac44e4d772c4511327b22311`.
- Entrée compressée éphémère du premier banc, 115 fichiers. SHA-256 `773fa02bf03042871da64ac96d7d099dd12d7e843f08b6d36b2673f37580fbdd`. Les 105 entrées de distribution correspondent octet pour octet aux entrées homologues du banc. La différence contient dix entrées Debug ou de test.
- [Jobly 52623137944](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52623137944/job/162842465463), révision 5892ad3442f337d8b29396aa767a3a076c53f5bf. Android 15 API 35, 9/9. Échec global du job sur le second émulateur, sortie 137 du processus préparant Android 8 avant tout résultat instrumenté. Retrait des fichiers de transfert à 9ef5f8a0a66747d841e708c4150b4fcf83dd2097.
- [Jobly 52624507246](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52624507246/job/162847096400), révision b6964e7e55765cc2eed06f1b8214fca69396ead4. La diffusion système AIRPLANE_MODE est refusée à l'utilisateur shell de l'émulateur API 26 avant installation. Aucune élévation ni nouvelle tentative de diffusion. Retrait des fichiers de transfert à 94759f7b2251ec04a5e48e8d6fd1d583d7fc62a9.
- Banc API 26 séparé, 115 entrées, SHA-256 du paquet comprimé `beb01cc536ab41bb15553151a4e651b3dc588c8dd647352271b289753824e946`. Seule la permission Internet du banc a été retirée via le manifeste Debug. Tests, module commun et 105 entrées de distribution identiques au premier banc. Contrôle aapt avant installation et contrôle du paquet installé. Entrées temporaires retirées à bc6e015643c02c0a845b57ca6514caa0a25ebbfe.
- [Jobly 52625658381](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52625658381/job/162850983958), révision d2d243d2bb5dd3328cef872cc125fe3617513c86. Android 8 API 26, 9/9, job réussi. Les deux marqueurs VIGIL_LOCAL_NO_INTERNET et VIGIL_LOCAL_INSTALLED_OFFLINE précèdent les neuf résultats.
- Total de 18 exécutions réussies pour neuf scénarios sur deux versions Android. Les 16 tests JVM antérieurs du module commun n'ont pas été rejoués. Le fournisseur Google Drive réel n'a pas été utilisé.
- Nettoyage de la branche Jobly dédiée à cd621126ad3ee86f8bdee7aa22413ae3f8a029a9. [Comparaison avec la base](https://github.com/kenzimayaka-glitch/NAXA/compare/d895807a5f208906ecc0acbe52ab2cda6d00f758...cd621126ad3ee86f8bdee7aa22413ae3f8a029a9) sans différence de fichiers. Aucun workflow de signature ou de production modifié.
