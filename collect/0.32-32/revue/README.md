# Collect 0.32 · Dossier privé inactif de revue

[Révision source](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/16a28676bf14ac6aa328c5f9a724d20c155e8644) · [rapport et limites](REVUE.md) · [critères d’accès et onze contrats du pilote](../../0.30-30/revue/ADMISSION-CONTRATS.md)

Branche source `qualification/naxa-collect-031-2087ba90` issue de `2087ba90f4bd9ff3f7ef2d63d4588dbbe47cd8f6`. Le candidat `16a28676bf14ac6aa328c5f9a724d20c155e8644` correspond à l’arbre `532c491d92623a288ab6b51068877d4c617cbe3a` de `apps/android/naxa-collect`. Le profil du code 30 et sa proposition d’admission ne s’appliquent pas au code 31. La demande d’examen est inactive, sans variable sensible, APK ni autorisation de signature. La procédure officielle doit valider la provenance exacte du nouveau candidat avant toute diffusion. Aucune modification de main, des protections ni de la référence commune.

## Provenance

L’archive de 578 894 octets contient uniquement la description du candidat et le relevé de sources. Vérifier `SHA256SUMS` puis les 362 entrées de `sources-review.json`. Les 356 textes sont encodés en UTF-8. Les 3 images initiales sont référencées par objet Git et à reprendre uniquement de la base contrôlée `86fd55ef536d272f3ea61af9cfd166f73eb26d5c`. Les trois images supplémentaires viennent du pilote public `fb0df3e9444d60040b1b999cf3c91d03ced23cec` et sont désignées dans `candidate.json`. Reconstituer l’arbre, contrôler chaque identifiant d’objet et comparer le résultat de `git write-tree` à l’arbre attendu. Refuser tout écart. Ne pas inclure les sondes dans cet arbre.

Les scripts présents sous `sondes` sont des compléments isolés de recette liés aux identifiants des jobs. Ils ne sont destinés ni à la signature ni à la publication. Chaque exécution vérifie d’abord le SHA et l’arbre référencés dans `preuves`. La sonde TalkBack utilise le moteur silencieux local uniquement pour observer les motifs et l’UID. Les clés de laboratoire du contrat HTTPS sont jetables.

## Prescription et preuve

[Prompt maître Collect](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/e603abbc70664e8eee10fbc5269a07f448220336/prompts-maitres/refonte-20261228/applications/NAXA-COLLECT.md). La décision START-01 de 08 h 01 impose une durée nominale plafonnée à 1 500 ms avec sortie immédiate si la route est prête. Les observations archivées ne certifient aucune publication.

Les sondes des jobs en échec sont conservées pour l’audit. Ne pas les réexécuter. La recette de référence du lancement est 52473229869, avec vérification de l’absence de permission Internet dans le manifeste debug. Le changement de thème sous horloge Android est mesuré par 52473377025.
