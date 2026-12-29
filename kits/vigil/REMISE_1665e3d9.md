# Vigil by Naxa · remise privée 0.1.4 (5) · activation après adhésion

**Inactif et non distribuable.** Dossier de provenance et de recette. Aucun APK, identifiant personnel, secret ni autorisation d’exécution.

| Élément | Valeur |
|---|---|
| Application | cm.naxa.naxasecurity · version 0.1.4 · code 5 · min 26 · cible 35 |
| [Source figée](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/1665e3d9d590f7773dab965de0872c68eceabbc9) | `1665e3d9d590f7773dab965de0872c68eceabbc9` |
| Manifeste Release | VIGIL_1665e3d9.json · 103 entrées · SHA-256 du dictionnaire manifest sérialisé JSON compact à clés triées `9825fb1c0c7e49d470a38f6c0e80d78c30959889206199106229669a7e4e61fe` |
| [Jobly sans configuration](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52484338515/job/162366454763) | `2f71db3da710d0a2736f1f326fbd0d8189f82127` · archive de sources compressée `262b787cc07f96226ca67f5008065197c567f2c8491e451d9fc0ff5278eb1a34` |
| Témoin sans configuration, non signé, supprimé | 12 109 762 octets · SHA-256 `d7e88f5ef2fe09193708d2b8db0829e08c6568d9a18982de187de44f63dc1b73` |
| Certificat DER produit attendu | `364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c` |
| Base privée de mise à niveau | 0.1.3 (4) · 11 512 657 octets · SHA-256 `1a3f79c5c5488b2c7986e2cfaf6d53435f3c6c0bde7ae4b5d8fb9c469a2e0781` |

La [remise précédente](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/e45ce97440003af380ecd41e0394af69da808ee0/kits/vigil/REMISE_2010724d.md) reste intacte. L’empreinte de 2010724d est obsolète pour cette source. Celle du témoin hors configuration ne convient pas au circuit de signature. Les cinq fichiers de production modifiés sont listés dans le manifeste.

## Préparation contrôlée au prochain créneau

1. Relire le kit privé et comparer son SHA-256. Vérifier les 103 blobs de la révision figée, sans prendre la tête de branche ni inclure les sondes. Ne jamais utiliser le paquet 5cc39a5a sans configuration. Refaire la lecture des métadonnées du projet historique. Exiger une seule entrée publique moderne default active et une origine canonique HTTPS identique à HOST. Arrêt en cas d'ambiguïté ou de changement de cible.
2. Reprendre le [mode de construction Jobly vérifié](https://github.com/kenzimayaka-glitch/NAXA/blob/4594275debca0aec6eed1c4b685880ab1250f816/.github/workflows/vigil-android-22b01305.yml) pour les propriétés securityPublishableKey et securityMediaOrigin uniquement. Le workflow éphémère archivé est lié à un transfert terminé et ne doit pas être rejoué. Vérifier la provenance du nouveau runner et les empreintes de la nouvelle enveloppe chiffrée. Aucun JWT, compte ou secret serveur. Aucune valeur en argument, journal, cache ou document.
3. Ubuntu 24.04, Temurin 17, Gradle 8.14.3, plateforme 36 et outils 35.0.0. Reprendre le script d'initialisation Gradle de la recette, répertoire apps/android/naxa-security/standalone, tâche :naxa-security:assembleRelease, deux workers, sans daemon persistant, caches de build et de configuration désactivés, UTF-8, Xmx5g et ActiveProcessorCount=3. Propriétés limitées au processus de compilation isolé. Vérifier leur correspondance dans les champs générés et les DEX sans les imprimer.
4. Contrôler version, activité, ZIP, absence de signature et de fixtures, absence d’URL de laboratoire et de permissions ajoutées. Produire une **nouvelle** référence configurée non signée sur ces entrées. Consigner sa taille et son SHA-256. Exiger la reproduction de cette référence avant signature et bloquer en cas de différence.
5. Le [workflow historique](https://github.com/kenzimayaka-glitch/NAXA/blob/6477569e3ad75ed25942ea85fe6b2a6ebfa181b1/.github/workflows/audrey-famille-vigil-by-naxa-prod1.yml), blob `cb095921f1db9e7365ca4355734a611d438619bb`, vise encore la révision 7434f200 et le non signé du code 4. Ne pas le déclencher tel quel. Le pilote doit faire approuver le SHA exact du circuit dédié actualisé pour le code 5, sa source et les empreintes attendues. Conserver main et production protégés, l'approbation requise, les étapes de qualification, le contrôle du SHA du run, la séparation des runners, l'intégrité et la confidentialité du transfert. Pas de clé de substitution, aucun accès aux clés par le runner source.
6. Après autorisation uniquement, vérifier indépendamment le paquet signé avec apksigner, la validité à partir de l'API 26, le signataire unique, l'empreinte DER attendue, le contenu, la version et le SHA-256 final. Aucun changement de visibilité. Détruire les entrées éphémères et les sorties non destinées à la remise.

## Recette d’installation conditionnelle

Sur émulateurs dédiés API 26 et 35 uniquement, contrôler d'abord l'installation vierge hors ligne, le démarrage, l’absence d’autorisation automatiquement accordée et l’absence de session active. Pour l’upgrade, installer la base privée authentifiée code 4 sur un second état vierge, enregistrer un réglage local non sensible, relever package, UID, première installation et certificat. Mettre à jour par remplacement du même paquet sans désinstallation, sans effacement et sans rétrogradation. Exiger le code 5, le même UID, la même première installation, le certificat attendu et la conservation du réglage. Vérifier le lancement après arrêt, la reprise et l’absence de droit ou session inventés. Une session mémoire ne doit pas être reconstituée. Aucun flux, caméra, équipement ou compte réel. En cas de refus, conserver le diagnostic et bloquer la distribution.

Le pilote devra établir un reçu indépendant après téléchargement privé avec taille, SHA-256 et certificat du fichier signé, et rattacher les résultats aux SHA source et Jobly approuvés. Ne pas confondre admission technique et couverture des opérations physiques ou de service.


## Contre-recette des deux sondes

[Jobly 52485271648](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52485271648/job/162369560139) · **2/2 réussis**, mêmes paramètres d’émulation. [Modification du seul test Android](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/50adb1474b7f5c4c7f34a29c40f21b00b50694a8). Les 103 entrées de production sont inchangées. SHA-256 du lot de 110 entrées `11d26433651170c62851b1ee21113bdf592fdbe99fa5248ef425fa98d95939c1`.

- noPlaybackWithoutGrantThenWithdrawAndReadBack. Le premier essai tentait de défiler dans la fenêtre modale sans parent défilant. La sonde vérifie directement la visibilité de la confirmation et clique. Autorisations vides, lecture verrouillée. Attribution fictive, accès proposé. Retrait confirmé, relecture indépendante du droit révoqué et disparition de l’action de lecture. Séquence stricte de deux lectures, un retrait et une dernière lecture.
- syntheticFramesStopOnWithdrawal. La première sonde sans dimensions explicites n’a pas établi la première image. La seconde utilise le même rapport 16/9 et la même largeur que le panneau, avec écoute de l’événement de rendu installée avant préparation. Une mire silencieuse de 320 × 180 à 12 images/s, générée pour androidTest uniquement, a déclenché MEDIA_INFO_VIDEO_RENDERING_START. Le lecteur protégé de Vigil était en lecture. Le renouvellement avec retrait synthétique a échoué comme prévu, arrêté la lecture et bloqué la relance. FLAG_SECURE contrôlé, sans capture de la surface.
- [Génération de la mire et sélection des deux méthodes](https://github.com/kenzimayaka-glitch/NAXA/blob/ba11ebe75f18a4bb4c7c8a5cc33403d5ee776ff9/.github/workflows/vigil-android-22b01305.yml). Le fichier est lu en local par le lecteur de production avec une autorisation et un contexte synthétiques. Ce test n’ouvre aucune URL. Il complète le contrôle du relais isolé sans prétendre à une lecture hébergée de bout en bout.

Nettoyage du banc Jobly vérifié avec zéro fichier de différence, commit `0f7bea9d2cac9550391540814993e86e6304e3c3`. Le contrôle initial de six méthodes a réussi sur quatre cas. Seules les deux sondes ci-dessus ont été corrigées et rejouées.


Archive privée contrôlée · Vigil-0.1.4-5-1665e3d9.zip · 12335 octets · SHA-256 `97ad39112969d47163e07dbe62a15beed064be127900d433d8ec3a57650d49fc`.
