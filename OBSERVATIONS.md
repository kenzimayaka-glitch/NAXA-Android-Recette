# NAXA 360 · Épreuves privées du code 16

Ces fichiers proviennent exclusivement de ComponentActivity sous AndroidX avec données synthétiques. Le test refuse une autre activité ou une fenêtre sécurisée. La protection de MainActivity reste activée. Aucune capture du Honor ni d’utilisateur. Le banc s’arrête avant toute requête d’accès.

| Dossier | Source et méthode |
|---|---|
| avant-35 | [Banc de référence](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52425164523/job/162170738597), commit b5ca53c0d2595dd1245700ffc42878c048bf741f. Même code principal que le 15. Sept vues par configuration. |
| intermediaire-26 | [Lot A](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52426372419/job/162174789107), commit 7918dd04527d70d1cbc88bdb8d78fb4e4a84f52a. Extrait de quatre observations, notamment l’ordre du ratio arabe et le fond vert du groupe. |
| apres-26 | [Lot B](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52427748787/job/162179346599), commit 79e2f882885eca569da6561eb90368e27f089d96. Neuf vues en français clair, anglais sombre et arabe sombre. |
| apres-35 | [Lot B](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52427748787/job/162179346599), même source, mêmes trois variantes sur API 35. Le contrôle de sélection en fin d’étape attendait 34 tests, les 33 exécutés ont réussi. Le lecteur français de cette étape n'a donc pas été lancé. L'image en anglais sombre de la carte intercepte le dessin pendant la révélation. |
| variantes-35 | [Lot C](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52429063716/job/162183720657), même source principale. Modifications de l'hôte de test uniquement, français sombre, anglais clair et arabe clair. |

Le nom des fichiers identifie la langue, le thème et le point de lecture. Les vues start, login, wave et recover suivent la même horloge de test. Les vues clients et profile partent de quatre prospects synthétiques. Le détail proof vient de deux montants de 7 et −3. Les vues targets et map exercent des contrôles distincts sur les composants dans un hôte minimal. La période et les montants sont fixes. Les dates indiquées ne sont pas la date de collecte des images.

Chaque PNG est le fichier d’origine du contrôle, sans redessin. La liste SHA256SUMS permet de vérifier chaque fichier. Les artefacts de travail ont été transmis sous chiffrement et vérifiés dans le poste de réception. Le dossier ne contient ni clé ni paquet installable.

## Comparaisons directes

| Surface | Avant | Après |
|---|---|---|
| Accès | ![](avant-35/n360-fr-light-login.png) | ![](apres-35/n360-fr-light-login.png) |
| Démarrage | ![](intermediaire-26/n360-fr-light-start.png) | ![](apres-26/n360-fr-light-start.png) |
| RTL | ![](intermediaire-26/n360-ar-dark-targets.png) | ![](apres-26/n360-ar-dark-targets.png) |
| Profil | ![](avant-35/n360-en-dark-profile.png) | ![](apres-35/n360-en-dark-profile.png) |
| Détail | ![](avant-35/n360-ar-dark-proof.png) | ![](apres-35/n360-ar-dark-proof.png) |
| Contacts | ![](avant-35/n360-fr-light-clients.png) | ![](apres-35/n360-fr-light-clients.png) |

| Avant | Passage | Après |
|---|---|---|
| ![](apres-35/n360-fr-light-login.png) | ![](apres-35/n360-fr-light-wave.png) | ![](apres-35/n360-fr-light-recover.png) |
| ![](variantes-35/n360-ar-light-login.png) | ![](variantes-35/n360-ar-light-wave.png) | ![](variantes-35/n360-ar-light-recover.png) |
