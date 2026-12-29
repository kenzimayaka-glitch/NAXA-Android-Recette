# Jobly · J’IA C01 R2 · 29 décembre 2026

**Revue privée de l’apparence en attente de Mayak.** L’autorisation de construire à partir des photos et vidéos du dépôt remplace l’attente d’un autre fichier 3D. La version R2 du buste est une création à partir de ces repères. Le modèle reste réservé à ce banc. Aucun ancien GLB ou rig rejeté n’a été réutilisé.

[Capture native Android 15](android/r2-api35.png) · [Animation muette de 12 s](r2/05-mouvement.webp) · [Buste GLB privé](r2/JIA-C01-R2.glb) · [Continuité et mesures](CONTINUITE.md)

![Référence et rendu 3D R2 au repos et en pose d’accueil](r2/03-comparaison.jpg)

## Repères de décision

- **Identité.** Comparer le relief du nez, le visage, la ligne des cheveux et la lecture des yeux derrière les montures avec les [références](r2/01-reperes.jpg). Les [vues à ±15°](r2/02-angles.jpg) et le [rapprochement vidéo](r2/08-reference-video.jpg) montrent les limites actuelles. Les images 1, 61 et 122 de JU-08cffed0b0d5 illustrent les directions. Leur orientation et leur focale ne sont pas calibrées. Sur le buste, le regard est encore solidaire de la tête et les volumes latéraux sont estimés.
- **Accueil.** La veste et les deux mains visibles correspondent à la pose choisie dans JU-4bdecffd108a. Au repos, les deux avant-bras restent trop relevés. La posture et le raccord du cou méritent encore une correction avant une longue conversation. [Clignement, articulation et accueil](r2/04-poses.jpg).
- **Expression.** [Treize commandes isolées](r2/06-expressions.jpg), y compris l’excès de fermeture à 25 s dans l’action diagnostique brute. [Comparaison avec le mélange corrigé sur banc local](r2/07-fermeture.jpg). Les paupières sont des surfaces déformées. L’occlusion et le relief de la bouche restent à affiner, particulièrement de biais. Aucune voix, aucun clonage ni affirmation de synchronisation avec un son joué.
- **Usage.** Seule l’association C01 a fait l’objet de cette fabrication. La revue porte sur le buste, l’identité, les lunettes, le foulard, les boucles et la posture. Les 78 autres combinaisons inventoriées, la fidélité hors champ et l’autorisation de redistribution ne sont pas validées.

L’animation privée utilise les échantillons de l’action du GLB local, 72 images distinctes sur 12 secondes. Elle n’est pas un enregistrement de l’émulateur. Les vues du banc local emploient un éclairage de comparaison. La capture Android montre la lumière du moteur natif.

## Historique de la première étude et provenance

### C01 R1

**Décision proposée à Mayak — examiner la ressemblance et la pose avant intégration.** L’étude a été réalisée à partir des seules photos et vidéos du dépôt, sur la décision propriétaire de 06 h 26. La veste saphir, les boucles latérales, les lunettes et les créoles dorées, le foulard et la broche appartiennent à l’association C01. Aucun ancien GLB, personnage tiers, rig V3 ou morph P0/P1 n’est utilisé.

### Voir les preuves

[Repères du dépôt](r2/01-reperes.jpg) · [Comparaison photo, volume et texture](03-comparaison.svg) · [Six vues à −15°, 0° et +15°](02-angles.svg) · [Paupières, articulation et accueil](04-poses.svg) · [Revue animée hors ligne](05-revue-hors-ligne.html)

En cas de limitation de la prévisualisation GitHub, ouvrir le fichier téléchargé dans un navigateur local. Le document HTML autonome contient le WebP animé et les comparaisons, sans script ni connexion. Le volet d’animation est fermé par défaut. Les 72 images distinctes échantillonnent 12 secondes de la première action du binaire, à 6 images/s. La cadence de lecture est un choix de la planche. Elle ne mesure aucune performance Android. Aucune piste audio.

### Références, provenance et limites

Les entrées du [manifeste Jobly](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/assets/jia/ultra/reference-manifest.json) ont été rapprochées de l’[inventaire](inventaire.tsv) et contrôlées par empreinte Git sur les 116 contenus distincts. Les 97 chemins photo contiennent un doublon. Le classement reprend 42 tenues, 23 coiffures, 25 accessoires ou objets et 79 combinaisons. Seule C01 est construite. L’index commence à zéro.

- [Photos 0 à 47](planches/references-0.svg) et [48 à 95](planches/references-48.svg). Classement visuel des bustes, avec 73 vues de face ou quasi-face, 12 inclinées ou légèrement tournées et 11 obliques ou trois quarts. Aucun profil photographique calibré ni vue de corps entier. Les angles sont estimés.
- [Vidéos 96 à 105](planches/references-96.svg) et [106 à 115](planches/references-106.svg). Images 1, 29, 61, 93 et 122 de chacune des 20 séquences, sans son. Les séquences 103, 104 et 114 donnent notamment des indications de quasi-profil. Une indication n’est pas une mesure simultanée des deux côtés. Le périmètre demeure le buste frontal à ±15°. Les séquences 99, 108 et 114 ont guidé la lecture des expressions, du mouvement de tête et du nez. Aucune extraction ou reproduction de voix.
- Sources de surface et de repérage contrôlées par empreinte à chaque fabrication. JU‑8c300fbc67a5 pour le visage frontal, JU‑1f3460290d63 pour le vêtement, JU‑4bdecffd108a pour les paumes et les poignets, JU‑b94c4d9056c3 pour le sourire et l’arcade dentaire. Les photos ne sont pas utilisées comme remplacement du personnage dans l’interface. Les volumes cachés restent estimés.
- [Déclaration du 8 décembre](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/assets/jia/ultra/release-candidate.json) et nouvelle instruction du propriétaire pour fabriquer l’étude. Aucune déduction de droit de publication, de clonage ou de distribution commerciale. L’autorisation d’intégration définitive reste à obtenir. Aucun changement du statut de livraison.

### Contrôle du binaire

[Source privée 85e00f7b](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/85e00f7bc3b9befe103464d767c5dc673b2f048a/recettes/jobly/jia/volume-20261229/) · [Archive 6e2b93d8](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/6e2b93d8ee9584c56ca058fe31182de5f73283ec/recettes/jobly/jia/volume-20261229/modele) · [Caractéristiques et sources](modele/controle.json) · [Mouvements](modele/mouvements.json)

Le GLB autonome privé est conservé en huit segments Base64 après compression zlib. Les huit segments ont été relus du dépôt, assemblés et contrôlés en mémoire. Longueur de 7 509 408 octets, SHA‑256 `8e28e5f4a7b37eeaf9e141773fb1e0316539465ae1ca3e5cbff5e7d60b2b3aad`. La commande `python3 modele/reconstituer.py` reconstitue exactement ce binaire en local, avec vérification de la taille et de l’empreinte, sans écrasement.

La fabrication utilise des sections anatomiques, des volumes courbes, une surface faciale avec relief, deux arcs labiaux séparés, une cavité buccale, des mèches en volumes, des montures et verres distincts ainsi que des doigts avec trois articulations chacun. Les matières utilisent un atlas UV issu des quatre photos et une contribution lumineuse intégrée. Il ne s’agit pas d’un relevé photogrammétrique. Les vues de revue viennent du rendu logiciel par triangles, profondeur et échantillonnage UV après relecture du GLB. Le rendu sans albédo permet de contrôler la forme sous les textures.

- Réimportation mémoire indépendante par Blender 4.3.2 réussie. Une armature de 40 os, sept maillages de scène, 63 158 sommets, 113 650 triangles déclarés et atlas 2 048 × 2 048. Deux séquences de 12 et 26 secondes. Le réimport retrouve 14 clés sur le visage et le cou en comptant la base, soit 13 cibles pilotables. Les noms répondent au contrat du moteur Jobly.
- Contrôles sur les canaux du binaire. 61 échantillons du geste, déplacement maximal des régions des deux index de 24,07 et 34,77 mm à l’échelle de travail, retour à zéro. Treize pics de morphs activés individuellement. Écart maximal des arêtes labiales nul au repos, 14,54 mm à l’ouverture complète et nul sous la commande de fermeture combinée. Ces dimensions sont propres au modèle.
- L’atlas décompressé en RGBA8 occupe 16 Mio avant mipmaps et environ 21,33 Mio avec la chaîne complète. Ni la taille du JPEG ni celle du GLB ne donnent la mémoire totale en exécution.
- Pour reproduire la fabrication, `python3 studio.py /chemin/vers/Jobly /chemin/prive/C01.glb` avec Python 3.12, NumPy 2.3.5, SciPy 1.17.0 et Pillow 13.0.0. Exécuter les outils de contrôle depuis ce dossier avec `PYTHONPATH=. python3 outils/verifier.py /chemin/vers/Jobly` et les autres scripts sur le même principe. Les arrondis et bibliothèques d’encodage peuvent modifier l’empreinte d’une reconstruction. Conserver l’archive pour une identification binaire stricte.

