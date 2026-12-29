# My NAXA · laboratoire Notifications et Backup

**Aucun service actif.** Ce dossier est extérieur aux applications et aux livraisons. Aucun APK à distribuer. [Inventaire et liens par version](INVENTAIRE.md) · [contrat et cahier commun](CAHIER_COMMUN.md) · [résultats et limites](CONTINUITE.md).

## Entrées contrôlées

- `hub.py` est la politique commune. Elle reçoit les interfaces d’autorité et de transport propres à chaque partition. Refus par défaut de toute cible hors laboratoire.
- `fixtures.py` contient les seuls fournisseurs disponibles. Deux profils de notification et deux profils de sauvegarde entièrement fictifs. Les profils Drive ne reproduisent aucune identité cliente et n’utilisent aucun stockage distant. Une horloge contrôlée, des rôles en mémoire et des instantanés synthétiques remplacent les interfaces institutionnelles.
- `test_lab.py` appelle directement le moteur, deux connexions SQLite concurrentes comprises. Aucun service externe. `fixtures.py` fait ensuite passer deux événements par cible par submit puis dispatch, avant traduction locale en contrat de réception.
- `mobile` contient deux variantes debug sans permission Internet. Les charges sont lues dans les ressources synthétiques de l’APK. Aucun appel réseau de l’application. Le projet Gradle télécharge uniquement les dépendances de compilation auprès des dépôts habituels sur le runner de recette.
- `probe.py` et `bench.sh` sont destinés aux émulateurs éphémères Jobly exclusivement. Ne pas les lancer sur une machine ou un téléphone avec d’autres données. Seuls sont conservés le verdict, les noms de cas et les empreintes. Aucune capture d’image d’une interface protégée.

## Provenance des fonctions de présentation

- [KioskoPushLocal](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/63fc2cdbcd50c50486ee6eee7f7007de87bce45d/apps/android/kiosko/src/main/java/cm/naxa/kiosko/KioskoPushLocal.kt), objet complet a72e4025c5bf4a2c5504df6d1c307d16725fd453. Le [contrat](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/63fc2cdbcd50c50486ee6eee7f7007de87bce45d/apps/android/kiosko/src/main/java/cm/naxa/kiosko/KioskoPushContract.kt) est repris jusqu’à la fin de KioskoPushContract. Les liaisons de compte et la configuration de construction sont remplacées par des entrées locales de recette. Les fonctions de mise à jour ne sont pas appelées.
- [PushPreferences](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/d36515a1dcc3e53fc40d4c1a8a33268e3fa6d3e4/apps/android/widemeet/src/main/java/cm/naxa/widemeet/PushPreferences.kt), objet source d58ee437f50d8a27fe01c984a4d69ae7d3bbce56. Reprise de postPrivateNotice, remainingLease, drainNotices, préférences, canal et contrôles de permission. Le banc simule le bail dans une installation éphémère. L’enrôlement, le SDK réseau et l’identité de l’expéditeur Firebase sont hors banc.
- Les deux profils injectent uniquement des valeurs fictives dans les deux variantes de laboratoire. Les activités MainActivity locales ne sont pas les applications originales. Elles exercent le contrôle d’accès de démonstration, l’état de lecture unique et les destinations de laboratoire. Elles ne prouvent ni l’identité de l’application signée ni l’accès aux écrans commerciaux.

## Reproduction limitée aux créneaux de recette

Reprendre les fichiers épinglés dans preuves.json, vérifier les objets Git et ne transférer au runner autorisé que ces sources par capsule chiffrée à usage unique. Aucun profil, jeton ou fichier de service requis. Le banc utilise Ubuntu 24.04, JDK 17, Gradle 8.14.3 et Python 3 avec cryptography. Dans son espace temporaire privé, le lanceur place le dossier sous app, exécute les tests unitaires par `/usr/bin/python3 -B -m unittest -v test_lab` dans app, puis `/usr/bin/python3 -B fixtures.py`. Compiler avec `gradle --no-daemon -p app/mobile assembleDebug`. Le pilote Jobly réserve des émulateurs vierges x86 API 26 et x86_64 API 35 et appelle `bash app/bench.sh` avec le numéro de l’API. Ne rien installer sur un appareil réel. Ne pas faire transiter d’archive utilisateur, de jeton, de donnée de production ou d’APK de distribution par ce circuit.

Les 17 tests portent sur les entrées du moteur. Ils sont distincts des vérifications de notification Android. Les clés de chiffrement locales sont générées en mémoire pour un seul essai et ne seront jamais des clés utilisables par un titulaire. Ne pas exposer le laboratoire comme API.

Le mode supplémentaire `bash app/bench.sh 26 channel-only` isole la désactivation des canaux après préparation de deux avis et ouverture pour vider les deux files locales. Les refus de réouverture ou de compte ne sont alors pas rejoués.
