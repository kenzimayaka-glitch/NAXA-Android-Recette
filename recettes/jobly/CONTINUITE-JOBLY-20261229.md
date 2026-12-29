# Jobly Android · continuité privée du 29 décembre 2026

## Point de reprise

Branche `jobly/jia-photo-volume-20261229` du dépôt privé de recette. Les correctifs sont fournis sous forme de fichiers natifs et de différences contrôlées sur la base [Jobly 2fe020b1](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b). Les preuves portent sur les changements décrits ci-dessous. Aucun verdict de distribution. La version installée sur le téléphone reste inchangée.

| Périmètre | Révision du banc privé | Preuve et portée |
|---|---|---|
| R2, gestes et transparence | `e069920be864ea723ec30d2d9b0d72241d80c142` | [Moteur, six poses par API, mesures et limites](jia/volume-20261229/CONTINUITE.md) |
| Critères CM, fiche, candidatures individuelles et par lot | `44d7dbd0e653f238989f8e64f0d182be97a67eeb` | [Tests Android → routes HTTP → SQLite, 18 contrôles serveur et 7 du filtre](offres-20261229/RESULTATS.md) |
| Validation SQL séparée | `ab5788b5b6b842bdb639ee97f2dc8e68567dfd1c` | [PostgreSQL 16.16 isolé](offres-20261229/banc/postgres.txt) |
| START-01, Jobly au premier plan | `b16342c2ad14b396fa65bdc5ebc47d1a51dea35b` | [14/14 sur Android 8 et 15, 23 logos, mesures de lancement et d’animation](start01-20261229/RESULTATS.md) |
| Fiche courte, indication de lecture externe, comparaison R2 à pose contrôlée | `63f8755047df44d74fc3423aaae0aecc39a058d7` | [Dernier contrôle ciblé](offres-20261229/RESULTATS.md#contrôle-de-la-fiche-courte) |

Le contrôle de résolution Android 8 est isolé dans la révision de test `22f95bd83bfdaf52a9f945ee857fe186177e43d3`. [Résultat et limites de la comparaison](jia/volume-20261229/CONTINUITE.md#comparaison-sur-deux-fonds).

Le [cahier des charges](../../docs/qualification/JOBLY-CDC-AFRIQUE-54.md) et le [prompt Jobly](../../docs/design/JOBLY-PROMPT-MAITRE-IMMERSIVE-360-20261210.md) ont été complétés sur cette branche [par ajout](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/commit/1e9c8b33ece8fb2b74c5279dbfc40de66f6063c2). La décision de 08 h 01 fixe **1 500 ms au maximum**. Elle ne retarde jamais une destination prête. Le calage de START sur le logo et le signal de fin de résolution de session laissent la présentation et les contrats de connexion inchangés.

## Décisions et suites

- Garder les critères actifs et la cadence existante. [Les deux hypothèses sur 38 cas](offres-20261229/AUDIT-CM.md) ouvrent trois consultations supplémentaires, toutes de simple lecture. La cause du renouvellement insuffisant en production n’est pas démontrée par cette expérience. Le premier passage observé a renvoyé HTTP 546. Aucune collecte supplémentaire, aucune activation du worker corrigé ni mesure de volume réel depuis le banc. Les 300 nouvelles annonces uniques en 30 jours par pays restent une cible.
- Pour les candidatures, une confirmation distincte vaut pour la liste récapitulée. L’envoi individuel et le lot disposent de reçus vérifiés sur base isolée. Le passage de deux offres sur trois exclut celle dont la fermeture vient d’être attestée. Une redirection, une annonce consultable ou une demande de pièce supplémentaire ne compte jamais comme envoi. L’intégration en ligne, l’exercice réel des droits sur données de production et les parcours hors Jobly sont exclus de la preuve.
- Conserver R2 dans le kit privé. La direction visuelle a été validée, la disponibilité commerciale du modèle, des assemblages et du son reste à établir. Les séquences d’échantillons ne qualifient ni fluidité de téléphone ni synchronisation vocale.
- Les dossiers techniques détaillent la pose et le retrait de chaque correctif. Les tests antérieurs sur les 117 destinations restent référencés dans l’historique. Ils n’ont pas été répétés. Aucun changement de droits, de fournisseur, de clé, de branche principale, de service de production ou de l’appareil physique. Aucun APK commercial construit ou signé.

### Traçabilité

Les [empreintes SHA-256](EMPREINTES-20261229.sha256) sont calculées sur les fichiers relus dans le dépôt privé. Depuis la racine du dépôt de recette sur cette branche, `sha256sum --check recettes/jobly/EMPREINTES-20261229.sha256` vérifie les dix entrées Kotlin et correctifs archivés pour le contrôle du 29 décembre et la seule variante de test utilisée pour reprendre la comparaison de fonds. Le journal du banc énumère les fichiers réellement appliqués. Les fichiers de démonstration, serveurs de test, comptes fictifs, captures, modèles de revue et correctifs d’instrumentation ne sont pas destinés à la distribution.

## Intégration privée Android et serveur · révision cumulative 16

Reprendre la branche `jobly/cumulatif-native-20261229`, [source exacte](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/99db24e22b3908cff4c93db74a540a501656852b/candidats/jobly) `99db24e22b3908cff4c93db74a540a501656852b`. [Montage et résultats](../../candidats/jobly/README.md) · [journal](../../candidats/jobly/mesures.txt) · [paramètres de comparaison et retour arrière](../../candidats/jobly/DECOUVERTE.md). Le code applicatif a été réuni en fichiers complets avec référence Git fixe. Le dossier de preuves historiques demeure inchangé sur la branche d’origine. Les anciens correctifs individuels ne doivent plus être appliqués par-dessus le candidat cumulé.

[CI Jobly 52476792038](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52476792038) réussie. Les deux variantes compilées sont non signées. Les quatre scénarios d’instrumentation reposent sur un APK de débogage commun aux deux API. Aucun exercice sur un binaire de distribution. L’ancienne signature et les données du téléphone restent intactes. Aucun compte réel, publication, appel vers une source d’emploi, candidature réelle, collecte ou modification de droits.

La trajectoire oculaire entraînée par deux articulations conserve le visage au repos. Les masques de peau n’équivalent pas à des globes indépendants. Les entrées livrées dans le banc sont privées. Rester hors distribution pour R2 tant que les conditions de qualification du modèle, des tenues, des surfaces et des droits ne sont pas réunies. Les repères labiaux sont silencieux. La synchronisation au son effectivement joué, les performances et la validation sur matériel restent distinctes. Aucun vert commercial.

[Inventaire des quatre originaux PNG, poids et SHA-256](../../candidats/jobly/originals.json). La destination des quatre fichiers vérifiés est le dépôt de recette privé. Aucun identifiant de copie Bibliothèque confirmé.

- [Jobly-C01-26.png](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/f9cf934ee805c961a1734e646c7fe983699c17e3/recettes/jobly/jia/volume-20261229/m1/alpha/paire-26/C01-26.png) · 343706 octets · `2e7d2f61ba737763cfabf86dfff4fb592b44139d8de42791f3176fe85b2d2f17`
- [Jobly-light-26.png](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/f9cf934ee805c961a1734e646c7fe983699c17e3/recettes/jobly/jia/volume-20261229/m1/alpha/paire-26/light-26.png) · 350058 octets · `647cc1eced9c6f4ce3608bc26ab47056c9acb44a3be9e7ba4af363c62ab5b80c`
- [Jobly-before-26.png](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/f9cf934ee805c961a1734e646c7fe983699c17e3/recettes/jobly/offres-20261229/banc/before-26.png) · 138248 octets · `23c5f2b2c238a0ba7101f39525c7483b9d12cc1f0231b164acd339c8935f76e1`
- [Jobly-after-26.png](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/f9cf934ee805c961a1734e646c7fe983699c17e3/recettes/jobly/offres-20261229/banc/after-26.png) · 141120 octets · `537c301c940a7e5100b4f97f4c665229d58bd00602a455c20afcd3fd72d31f1f`

## 29 décembre · candidat cumulatif 16 · décisions, historique et lancement natif

**Dernier point de reprise** — [Source privée c1b7a650](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/c1b7a6508a7dcc9f35d6fb9bcc1175aa06793d8d/candidats/jobly), branche `jobly/cumulatif-native-20261229`. Base Jobly épinglée à `2fe020b17c219b71614be083064020414c8f6d7b`. [Comparaison des 33 fichiers](../../candidats/jobly/audit16/comparaison.tsv) avec la [source de construction c9b33041](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/c9b33041964cb3c8f4c25d4f86ac711c105af1b3/candidats/jobly). Seuls deux fichiers de tests Android diffèrent.

- [Premier essai 52480633513](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52480633513) en échec de compilation des anciens appels de test. Le contrat exige désormais la version consultée.
- [Banc 52482712604](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52482712604) en échec global. Contrôles serveur 12/12 en mémoire, assemblages des deux variantes publiques non signées, 8 contrôles instrumentés réussis et 6 à reprendre. Les deux échecs de scénario du cycle complet par API venaient de la doublure de la liste locale. L’autre scénario par API demandait un libellé commun au filtre et à la ligne du dossier.
- [Reprise 52485288616](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52485288616) réussie, 6/6. **Cumul de 14/14 contrôles ciblés sur API 26 et 35**, transport synthétique. Vérification du refus de décision après retrait, de la version et de l’auteur du reçu, de l’annulation et du cycle jusqu’à la relecture de la décision par le Talent. Les contrôles historiques de l’offre seule et du lot, du démarrage et du modèle Talent restent rattachés à leurs preuves antérieures.
- **com.jobly.android 0.1.15, code 16** sous l’option de distribution publique. L’entrée Compose est contrôlée sur release et nativeRc. Release non signée de 121 011 418 octets, SHA-256 `35f020711b28c33485b8194041b022e2301190fc365e04000924cd0f3e1eb3ea`. La CI a supprimé les binaires éphémères. Aucun fichier de distribution, signature ou installation. Le code 15 signé est préservé.
- [Rapport et huit captures PNG](../../candidats/jobly/audit16/README.md) · [Registre des 117 destinations](../../candidats/jobly/audit16/routes.tsv) · [Revue du prompt, gestes et indicateurs](../../candidats/jobly/audit16/interface.md). Toutes les images ont été relues après dépôt privé. Les 117 correspondances sont documentaires. Les tests ne couvrent pas chaque écran ou chaque combinaison de thème, langue et accessibilité.
- [Permissions et sources CM](../../candidats/jobly/audit16/sources-CM.md). Jobicy et Remote OK complètent les trois pistes de présentation. Aucun chiffre d’annonces CM ou de 300 par pays n’est déduit des conditions. Le seuil de 60 et la variante sans échéance demeurent au laboratoire. Aucun déploiement ni appel de flux.

Restent à documenter séparément la qualification du portrait sur photo autorisée, le rendu et les interactions à grande police avec TalkBack réel, la couverture visuelle par état, les droits et performances du modèle R2, sa synchronisation avec le son et le vestiaire. Le contrôle du contenu légal J-075 demeure distinct de la validation des CGU. Aucune licence de média ne se déduit des permissions d’annonces. Les essais physiques et la signature sont réservés au pilote. Aucun vert commercial déclaré.
