# Jobly · candidat cumulatif privé

La référence produit est le sous-module **base**. Il fixe l’historique Jobly à `2fe020b17c219b71614be083064020414c8f6d7b`, arbre `7c0754aab4860676e63b02641a6923e42da705c6`. Les [vingt sources du candidat](manifest.json) sont des fichiers complets. Les routes TypeScript et le code Kotlin peuvent être directement lus et révisés. Aucune application de correctif texte ni extraction d’archive. Les fichiers du rail de contrôle en dehors de ce répertoire ne participent pas à la construction.

## Montage déterministe

Depuis la racine d’un clone privé sur le commit indiqué dans la continuité, avec Git et Python 3.10 ou plus récents, exécuter les deux premières commandes pour préparer une copie locale distincte. La dernière commande décrit les cibles de construction du banc hébergé Jobly. Utiliser le JDK 17 et Gradle 8.13 du projet. Aucun déclenchement depuis le dépôt de recette.

```sh
git submodule update --init --checkout -- candidats/jobly/base
python3 candidats/jobly/assemble.py ../jobly-candidat-16
gradle -p ../jobly-candidat-16/apps/android --max-workers=2 -PjoblyPublicDistribution=true :app:assembleNativeRc :app:assembleRelease
```

Le script contrôle la révision du sous-module et l’empreinte des fichiers, crée une copie Git détachée et y pose les fichiers à leurs chemins réels. Il refuse une sortie existante. Le même arbre est obtenu en CI par checkout de ce SHA et matérialisation des fichiers validés depuis le transfert privé. Ne pas pousser le contenu de cette copie vers une origine publique. Pour retirer la copie, contrôler ses changements dans Git et utiliser `git worktree remove` depuis le sous-module après avoir sauvegardé tout travail utile. Le retrait de la branche de travail n’exige aucune migration de production.

## Identité et limites

- Version de travail **0.1.15, code 16**, package com.jobly.android. Le code 15 signé est préservé. Le code 16 n’est pas réservé sur un canal de distribution. Le certificat historique ne peut pas être attesté sur un binaire non signé.
- Cible de lancement natif **nativeRc** dérivée de release avec le manifeste publicRc. Le contrôle de release ordinaire reste distinct. Ne jamais distribuer ni installer le binaire de test ou une archive non signée.
- [Rapprochement avec le code 15](heritage.json). Chaque ligne identifie le fichier, son objet Git à 70da9f4e, son objet à 2fe020b1 et le SHA-256 du fichier livré lorsqu’il est modifié. Les seules variations parmi ces quatorze fichiers concernent EntrySheet, NativeAuthHero et JoblySession. Les deux premières relient l’ancrage et la sortie du lancement déjà qualifié. La troisième transmet la taille de la sélection lors d’une candidature. Aucun formulaire, validateur de connexion, paramètre OAuth ou rôle n’est remplacé.
- Registre [117 destinations](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/docs/qualification/JOBLY-117-DELTA-20261229.tsv) inchangé. J-021 et J-072 sont les accès Talent ciblés. J-080 utilise le même composant de fiche, sans extension des droits publics. La non-régression n’équivaut pas à l’exécution de toutes les destinations.
- [Fiches et candidatures](../../recettes/jobly/offres-20261229/RESULTATS.md) et [START-01](../../recettes/jobly/start01-20261229/RESULTATS.md). Les tests sur SQLite et PostgreSQL restent distincts d’une migration ou d’un envoi réel. Le lancement est déjà éprouvé à 1 500 ms, sans attente minimale. Aucun rejeu de START.
- Les [critères CM et le retour arrière du worker](DECOUVERTE.md) sont séparés des routes de candidature et de la mise en production. La logique d’éligibilité réelle n’a pas été assouplie.

## Personnage et sécurité

L’original [R2](qa/jobly/approved.glb) est un objet Git privé inchangé. [L’extension du squelette](qa/jobly/r2eyes.py) ajoute sous la tête deux articulations locales autour des centres oculaires. Les poids décroissent avant le bord fixe des paupières. Le contrôle compare directement les octets de la texture, des positions, des normales, des coordonnées UV et des déformations existantes. Le visage au repos conserve la géométrie et les 13 commandes de R2. Les iris appartiennent encore à la surface d’origine. Les articulations entraînent les sommets des régions oculaires sans remplacer les yeux par des globes indépendants. Une légère convergence différencie la rotation des deux yeux.

Sur le banc, la commande à 780 ms maintient la tête et le poignet au repos. Un clignement ferme le regard, puis le salut articule les doigts et le poignet jusqu’au retour au repos. Des repères locaux à 430 et 995 ms pilotent l’ouverture et la fermeture de bouche sur un tampon silencieux. Aucune voix jouée, aucune conclusion de synchronisation audiovisuelle. Aucun changement de photo, de matériaux, de fournisseurs, de catalogue approuvé ou de code de qualification du droit de diffusion.

Le modèle et l’outil de préparation sont hors des répertoires de ressources Android. Ils ne sont disponibles que dans l’environnement privé de test. La qualification des looks, la vérification des droits, les matériaux requis et les mesures de performance sur matériel restent indispensables avant diffusion. L’absence du modèle dans la version non approuvée est intentionnelle.

## Mesures du candidat

Le contrôle préparatoire [52476383820](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52476383820) a rejeté avant Gradle une reconstruction de même taille mais d’empreinte différente. La cause de la divergence n’est pas établie. Le candidat utilise désormais le blob original directement et exige son SHA-256. La version régénérée est écartée.

[Source 99db24e2](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/99db24e22b3908cff4c93db74a540a501656852b/candidats/jobly) · [CI Jobly 52476792038 réussie](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52476792038) · [extraits de mesures](mesures.txt). Les empreintes correspondent à des fichiers éphémères de validation, supprimés après contrôle. Aucun actif de diffusion créé.

| Variante | Octets | SHA-256 |
|---|---:|---|
| nativeRc, lancement JoblyDeskActivity | 121 011 418 | `c21bdebd4d8ac8d6a225e2c496f6fd69bc8b7af5da9b1708cb92245f0dfa751b` |
| release | 121 329 494 | `d1a51af5f1180fea6250d48ce8334a8c14b30679126142954eb343858a157e37` |

Contrôle des métadonnées par aapt, nom de paquet, versions, origine Vercel et inspection des DEX, ressources, XML et actifs des deux archives. Absence de fichiers GLB, d’entrées de fixtures et des marqueurs de test Jobly, URL locales HTTP et données du banc recherchés. Ce contrôle ne remplace pas un audit exhaustif de toutes les dépendances. Aucune clé de signature de distribution chargée, aucune assertion sur la configuration FCM ou sur un serveur en ligne.

Une seule compilation de débogage hors réseau pour les deux émulateurs. SHA-256 de l’APK `6c1c51840fc34c919914cb57adbb7ea79db7ac8229510c7d4f8dc07929546cf4` et instrumentation `61519fcbae35f780b84c7f74b659312725ec728d90f8bde1aca0362c57703fc8`. La permission réseau a été retirée du manifeste debug pour le banc. Les deux tests par API vérifient ensemble la fiche courte, la confirmation annulée, la consultation seule FR et RTL à 200 %, et J’IA dans le parcours Talent. Les contrats serveur avaient été testés séparément sur des données synthétiques. Aucun nouvel envoi. Aucun nouvel essai d’une session réelle ni d’un recruteur.

| Contrôle du mouvement | Android 8 | Android 15 |
|---|---:|---:|
| Pixels différents à temps piloté, deux poses en 432 × 432 | 240 | 233 |
| Écart maximal de la matrice locale de tête | 0 | 0 |
| Écart maximal matrice oculaire gauche | 0,0659256 | 0,0659256 |
| Horodatages de surface distincts / soumissions cumulés | 58 / 209 | 67 / 179 |
| Durée du sous-scénario poses, ms | 12 169 | 13 625 |
| PSS avant puis pendant les poses, Kio | 35 834 → 109 473 | 128 642 → 204 354 |

Les compteurs démarrent avec la surface et couvrent aussi le préchauffage. La durée de la séquence de poses a un autre point de départ. Aucun calcul de FPS ou de latence sonore à partir de ces chiffres. Les deux articulations suivent une cible commune avec convergence légère. Le changement de pixels est mesuré sur l’ensemble de la surface de test, sans prétendre localiser chaque pixel dans l’iris. Le contrôle de réduction et d’interruption du delta porte sur le moteur local. Il n’équivaut pas à une recette TalkBack humaine.

L’original de 4 587 888 octets est conservé sous SHA-256 `f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958`. La dérivation privée de 4 590 852 octets est reproductible par le script sur cet original. SHA-256 `27de08815669a03de9af8502dc8daeaada8e7a09d6a907fbbd839e46815db6c1`. Deux groupes de 48 sommets, 42 articulations au total. Les 63 972 triangles et les 13 commandes d’origine restent en place.

Le workflow temporaire et les six fragments chiffrés ont été retirés. [Arbre de la branche de banc restauré](https://github.com/kenzimayaka-glitch/Jobly/commit/99dc2041dfe04f0413d311022804c3144cf06eff), identique à la base 2fe020b1.

### Contrôle du détourage

[Android 8 sombre](banc/C01-26.png) · [clair](banc/light-26.png) · [mesures](banc/contours-26.json). Sur la première paire la résolution a changé. La seconde, à 432 pixels de limite, retrouve les deux empreintes du contrôle historique au repos. Aucun écart périphérique sur 13 848 pixels. Résidu au 95e centile de 0,77 niveau de canal en haut de la silhouette.

[Android 15 sombre](banc/C01-35.png) · [clair](banc/light-35.png) · [mesures](banc/contours-35.json). La première paire à 432 pixels est stable. Aucun écart périphérique sur 15 408 pixels. Résidu au 95e centile de 0,78. [Méthode de calcul](banc/contours.py). Les quatre prises de repos sont issues de l’activité isolée au repère 2 400 ms. Elles montrent les deux fonds, sans remplacer les contrôles instrumentés du regard.

[Quatre originaux de référence](originals.json) à conserver séparément. Les fichiers de la fiche sont des captures comparatives antérieures du même contenu synthétique. Aucune image n’a été retouchée.

## Suite du code 16 · branche privée

La section M2 précédente est historique. Le dernier [rapport de préparation](audit16/README.md) décrit les 33 fichiers du manifeste cumulatif, le lancement natif des deux variantes sous joblyPublicDistribution=true et les empreintes correspondantes. Les commandes du montage restent valides. Aucun fichier à distribuer.


## Gel cumulatif du code 16

Le manifeste couvre désormais 36 fichiers. Voir le [rapport de gel](audit16/gel16/README.md), les [empreintes](audit16/gel16/verification.json) et le [diagnostic du catalogue camerounais](audit16/gel16/historique-CM.md). Les nombres mentionnés dans les sections précédentes documentent les révisions antérieures. Aucun APK de distribution dans ce lot.
