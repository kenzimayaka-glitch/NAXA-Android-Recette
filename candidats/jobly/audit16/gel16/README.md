# Jobly Android · 0.1.15 code 16

**Candidat interne non signé.** Le code 15 historique est préservé. Aucun APK commercial n’est distribué dans cette passe.

[Catalogue CM et sauvegardes](historique-CM.md) · [70 canaux et projection](sources-CM.md) · [Registre TSV](inventaire-CM.tsv) · [Manifeste et mesures](verification.json) · [117 destinations et 157 repères Kotlin](ancrages.tsv)

## Assemblage et traçabilité

La CI [52498152916](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52498152916) a assemblé la Release depuis la [source privée 222f6f35](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/222f6f35a79d822d31dad52c4ab3eaef7b85bf53/candidats/jobly/) sur [base 2fe020b1](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b). Les 36 empreintes du manifeste privé ont été contrôlées. 33 fichiers de la superposition restent identiques à la reprise 6f528dac. Le delta comprend le tableau de recrutement, la révision du dossier et le test instrumenté. Accès, authentification et moteur J’IA inchangés.

| Contrôle | Résultat |
|---|---|
| Variante | assembleRelease avec joblyPublicDistribution=true, non débogable, sans signature de distribution |
| Identité | com.jobly.android · code 16 · 0.1.15 · SDK minimal 24 · cible 36 · JoblyDeskActivity |
| Octets | 121011418 |
| SHA-256 de cette archive éphémère | `90f1240a50cae2eeaee3add8c02e03ce44f8184145f031da3ccd7dfede07264a` |
| Manifeste source | `0e5c0e27ca8e37c13d258037bacc5728fc7268c6c4a965b79471ffaa8bd1137d` |
| Distribution | CRC ZIP vérifié, origine Vercel présente, marqueurs de test recherchés absents, dont les URL de laboratoire, localhost, 127.0.0.1, QA.pdf, bench.glb, voice.json et classes de banc. Contrôle ciblé, sans promesse de détection de tous les secrets possibles |
| Limites | Aucune configuration FCM fournie au banc. Le binaire de diffusion avec configuration protégée et signature aura une autre empreinte. L’archive de contrôle a été supprimée en fin de tâche |

Le banc d’interface est une activité de démonstration compilée en debug, distincte de la Release. Les captures PixelCopy sont limitées à sa fenêtre non protégée. Aucun retrait de FLAG_SECURE dans l’application. Les images n’établissent ni mise à niveau signée ni utilisation du téléphone physique.

## Contrôles ciblés

Le premier run est en échec global. Il établit six succès indépendants, trois sur chaque API, et deux échecs du contrôle de mouvement du portrait. [Journal filtré](mesures-52498152916.txt) · [12 empreintes PNG](images-52498152916.json).

### Dossier Talent

Le dossier passe en défilement commun sous 340 dp de hauteur ou sous 520 dp avec un agrandissement d’au moins 150 %. Le bilan revient en tête et s’annonce comme région dynamique. Les états fermés ou en erreur conservent un libellé et une couleur distincts. La progression tient compte du mouvement réduit.

À 284 dp de hauteur en arabe à 200 %, thème sombre, la commande de confirmation et les résultats sont atteignables. Quatre sélections, dont une externe, trois appels de soumission interne avant la reprise. Le deuxième échoue sur une panne injectée, le troisième est fermé. Seul le deuxième repart après confirmation. Bilan en français après changement de thème et de taille, deux accusés synthétiques, une fermeture et une finalisation externe. Aucune interaction avec un employeur. La preuve est locale, distincte des essais SQL cumulés. [Android 8](bilan-26.png) · [Android 15](bilan-35.png).

### Suivi Recruteur

Colonnes adaptées à la largeur et au facteur de police, titres d’étape en arabe, indicateur de proportion, cartes accessibles de 56 dp au minimum, appui animé seulement si permis. Le défilement aller en RTL à 200 % a parcouru 876 px sur chaque appareil virtuel. Consultation de la seconde candidature puis balayage inverse, passage en anglais sombre et consultation de la première. Aucun statut écrit. [Android 8](atsRTL-26.png) · [Android 15](atsRTL-35.png). La surface isolée ne prouve pas le rendu tablette avec détail simultané.

### J’IA R2 · preuve de banc Recruteur

L’original de référence reste hors des ressources de diffusion. L’empreinte de l’original approuvé est `f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958`. Le modèle de banc dérivé par l’outil existant est vérifié sous `27de08815669a03de9af8502dc8daeaada8e7a09d6a907fbbd839e46815db6c1`. Affichage natif en anglais, salut, contrôle de mâchoire à 620 et 910 ms sur piste silencieuse, interruption, mode immobile, changement de thème et détachement de la vue au retour. Aucune voix, aucun test de latence audio.

| Banc | Geste | Repos clair | Repos sombre | Pixels différents entre repères sur 160² | Trames compteur / présentations observées |
|---|---|---|---|---:|---:|
| API 26 | [PNG](silence-26.png) | [PNG](neutral-26.png) | [PNG](neutralDark-26.png) | 6 924 | 137 / 32 |
| API 35 | [PNG](silence-35.png) | [PNG](neutral-35.png) | [PNG](neutralDark-35.png) | 6 919 | 135 / 44 |

Dans chaque paire au repos, 14 246 pixels entièrement transparents communs, 10 902 presque opaques communs (alpha > 245), 547 partiellement couverts en clair. Les catégories se recouvrent. Le mouvement global peut aussi contribuer aux différences entre repères. Ces compteurs ne donnent pas une fréquence physique.

Contrôle distinct sur les PNG bruts de 1 080 × 2 160 px, rectangle [450,400,1040,1030[. Le fond est lu en (12,574). Classer comme sujet les pixels dont au moins un canal s’écarte de plus de 12 du fond. Intersection divisée par union des masques clair et sombre au repos, 99,02 % sur API 26 et 98,96 % sur API 35. La différence symétrique du geste et du repos en clair atteint 7 428 et 9 242 pixels. Pas de plaque rectangulaire observée. Cette mesure ne certifie ni licence, ni synchronisation vocale, ni absence de tout artefact de bord.

### Accueil Talent et parallaxe

Le premier test suivait le bord inférieur du conteneur de mise en page, qui reste immobile par rapport au panneau. Il mesurait 0 px sur les deux API et a échoué à la ligne 431. Le [second passage ciblé 52500913816](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52500913816) suit les pixels du dessin après application de la transformation, avec contrôle de l’amplitude et du retour. Les deux contrôles réussissent. [Journal](mesures-52500913816.txt) · [Empreintes](images-52500913816.json).

L’illustration de test, originale et non personnelle, mesure 480 × 620 et compte 2 047 pixels d’alpha partiel. Le banc mesure le centre vertical des pixels de couleur de référence (196,109,68, tolérance de 3 sur chaque canal) par rapport au bord inférieur du panneau. Cible pour 144 px de défilement, −6,624 px. Écart admissible inférieur à 1,75 px. À mouvement réduit, la référence immobile est mesurée à nouveau avant un balayage tactile de 143 px. Le retour par la navigation, le rendu de la destination témoin, l’intégrité du bitmap en mémoire et le changement de thème ont été vérifiés.

| API | Initial | Défilement relatif | Retour inverse | Sombre, réduit | Résidu relatif |
|---|---|---|---|---|---|
| 26 | [PNG](origin-26.png) | [−6,193 px](forward-26.png) | [PNG identique](reverse-26.png) | [avant](stationary-26.png) · [après](reduced-26.png) | < 0,001 px |
| 35 | [PNG](origin-35.png) | [−6,202 px](forward-35.png) | [PNG identique](reverse-35.png) | [avant](stationary-35.png) · [après](reduced-35.png) | 0,011 px |

Les empreintes mesurées des positions initiales et de retour sont identiques sur chaque API, y compris avec [le premier départ 26](portraitFR-26.png) et [le premier départ 35](portraitFR-35.png). Ces quatre fichiers identiques sont archivés par leur contenu déjà vérifié, sans seconde copie de transfert. Au total 22 observations PNG, 18 contenus distincts. Les deux workflows de banc éphémères ont été retirés. Après une première lecture incohérente au second retrait, une nouvelle lecture du commit et la comparaison récursive des arbres confirment un écart de zéro fichier. L’arbre de la branche de test a retrouvé son empreinte initiale.

L’assemblage est issu de la source 222f6f35. La [révision 31e39f82](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/31e39f8287282b6ae4491fb75e92ba49b4173674/candidats/jobly/) ne change que Variants16Test.kt et le manifeste associé dans les fichiers de construction. Les 35 autres empreintes concordent. Aucun nouvel assemblage Release n’a été effectué pour ce changement de mesure.

# Portée de la validation

Une seule branche de travail privée `jobly/cumulatif-native-20261229`. Le sous-module public Jobly reste sur 2fe020b17c219b71614be083064020414c8f6d7b. Vérifier le fichier manifest.json avant toute reproduction du montage. L’archive signée du code 15 et les sources des bancs ne sont pas des données d’exécution du code 16.

- J-057 est rendu depuis DirectTalent.kt ligne 194, NativeTalentHomeScreen.kt ligne 68. Vérification avec une illustration synthétique originale en mémoire. Le test de navigation ouvre une destination témoin /ai/companion et contrôle le retour. Il n’ouvre aucune conversation réelle.
- J-073 et J-072 partagent ReviewApplications.kt ligne 48 via TalentChoices.kt ligne 102 et JoblyDeskActivity.kt ligne 1398. Le test de lot cible ce composant avec une doublure de transport. Ne pas le confondre avec le point J-024 de revue d’un dossier enregistré, ni avec l’accusé de réception sur un serveur de production.
- J-097 est relié à RecruiterBoard par JoblyDeskActivity.kt ligne 729 et DeskRecruitmentActions.kt ligne 168. Sélection d’un dossier de démonstration sans affectation ni mutation de statut.
- J-106 propose le conseiller par JoblyDeskActivity.kt lignes 329 et 330. Les PNG Recruteur sont issus de RecruiterJia, modèle injecté sur banc privé. J-021 côté Talent a ses propres contrôles antérieurs. La géométrie de référence, les 116 références et l’authentification ne sont pas réécrites.
- J-075 conserve séparément la [liste des éléments juridiques manquants](../cameroun-interface/J-075.md). La durée locale documentée ne fixe aucune conservation serveur. L’acceptation des CGU par le propriétaire ne fournit pas la raison sociale, l’adresse ou le canal d’exercice des droits de l’exploitant.

Les lignes de [la matrice](ancrages.tsv) sont des repères de code. La colonne historique garde les contrôles à conserver. Le cumul antérieur 14/14 Android et 12/12 serveur, les huit contrôles complémentaires, puis les six variantes du run [52494881189](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52494881189) restent associés à leurs sources. Aucun calcul de taux global à partir de ces suites hétérogènes. Les contrôles de score et de provenance, de menu et de saisie n’ont pas été rejoués. Les vérifications de rendu complet de chaque état sur chaque destination, les grandes fenêtres, le portrait photographique autorisé, les gestes du lecteur d’écran sur appareil et le comportement sous charge restent distincts.

## Distribution

[Kit privé historique du code 15](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/6f528dac54e0910e58d269be1339779336ca11ce/recettes/jobly/0.1.14-15/payload/manifest.json) conservé tel quel. Reconstitution en mémoire de 37 fragments, 18 998 546 octets, CRC ZIP correct et empreinte SHA-256 `5e154d087355bbb8f96b5922df356278e957d145f48cf11ab3ac9826650a2abd`. Empreinte du certificat lu dans les blocs v2 et v3 `0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a`. La validation cryptographique de signature et la mise à niveau n’ont pas été réexécutées ici.

Aucune signature, publication, installation sur téléphone, mise à jour de production, manipulation d’identité ou de secret. Aucun runner physique. Avant distribution, obtenir les autorisations média et voix, valider le lot de rendus et les conditions de diffusion de J’IA, résoudre les informations juridiques, puis respecter le créneau central et les deux contrôles de signature existants. Recontrôler le binaire final avec sa configuration protégée, le certificat historique, le paquet, le code et la mise à niveau conservant les données. Aucun binaire actuel de cette passe n’est à installer.
