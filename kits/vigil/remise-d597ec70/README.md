# Historique de mise à niveau · procédure suspendue

**Aucun téléchargement de la version 4 n’est requis pour la première distribution du code 5.** Le propriétaire confirme qu’elle n’a jamais été diffusée à des clients. [Dossier applicable](../first-d597ec70/README.md). La procédure antérieure ci-dessous reste réservée à une éventuelle vérification physique ultérieure. Ne pas l’exécuter pour la première distribution.

---

# Vigil 0.1.4 (5) · récupération et contrôle de remise

**Décision du 29 décembre 2026 · HOLD.** Autorisation de signature du candidat [d597ec70](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/d597ec70da3360d1711aac2a41fab30d4d35ef96) conservée. Le [kit source](../queue-d597ec70/README.md), ses trois jobs protégés et son verrou restent inchangés. Ce répertoire ne contient aucun APK, jeton, droit, clé ni workflow. Pas de test de l’application ni de signature dans cette passe. Ne pas publier le brouillon.

## 1 · Obtenir la version 4 auprès du propriétaire

**Geste unique** — joindre dans le canal privé du pilote le fichier [Vigil-by-Naxa-0.1.3-4.apk](https://github.com/kenzimayaka-glitch/NAXA/releases/download/untagged-7b718b50502304442066/Vigil-by-Naxa-0.1.3-4.apk) depuis le [brouillon authentifié](https://github.com/kenzimayaka-glitch/NAXA/releases/tag/untagged-7b718b50502304442066), en tant que propriétaire. Aucun identifiant à transmettre. Ne pas le distribuer aux clients.

La métadonnée GitHub du brouillon 501061728 indique un seul actif correspondant, 959228955, état uploaded, 11 512 657 octets, SHA-256 `1a3f79c5c5488b2c7986e2cfaf6d53435f3c6c0bde7ae4b5d8fb9c469a2e0781`. Concordance avec [le reçu historique](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/e775d729dc40e1885d5ff447ba6c7e36722130bc/recettes/vigil/0.1.3-4/receipt.json) et [le contrat de mise à niveau](../queue-9b90c527/upgrade-from.json). Les fichiers receipt.json et verify.py reprennent ce kit privé sans changement. Les runs 52321057394 et 52324856136 ne présentent plus d’artefact à télécharger. Le [403](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52541587610/job/162560527742) du runner n’a pas été rejoué. La tâche historique d’archivage utilisait contents:write. Ne pas l’octroyer au runner de lecture.

En alternative au téléchargement manuel, sur le poste du propriétaire déjà authentifié à github.com par gh, exécuter depuis ce répertoire, hors CI, dans un dossier de sortie existant, privé, non synchronisé et hors Git.

```sh
python3 -I recover4.py --owner-download "$DOSSIER_PRIVE"
```

Le programme utilise uniquement des requêtes GET vers le profil courant, le brouillon et l’actif fixe, contrôle l’identité du compte, l’unicité, les métadonnées avant et après, la taille, le SHA-256 et le ZIP. Création locale exclusive, sans écrasement, puis relecture. Ce chemin distant n’a pas été exécuté. Ne fournir ni variable de jeton ni clé.

À réception, le pilote vérifie de nouveau les octets puis le paquet avec les outils Android autorisés. Utiliser une copie du kit privé épinglée au commit et les build-tools validés du circuit.

```sh
python3 -I recover4.py --check "$APK4" --build-tools "$BUILD_TOOLS"
```

Seul CODE4_BYTES_AND_ANDROID_OK confirme le contrôle complet. La vérification impose cm.naxa.naxasecurity, version 0.1.3, code 4, SDK 26/35, signature v2, certificat unique SHA-256 `364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c`. L’option sans build-tools contrôle seulement les octets. Utiliser cet APK en entrée chiffrée de la mise à jour, jamais comme candidat 5.

## 2 · Comparaison avec la remise BTP

[Archive privée BTP](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/81800bec3ead96d7e92e2618f84bce0419e2efb0/btp/028/receipt.json) · [Jobly 52555908073](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52555908073). Réutiliser les vérifications d’origine et de condensat, la séparation des jobs, la comparaison DER, le transport éphémère chiffré et la relecture intégrale. Conserver le contexte cryptographique Vigil avec ses 42 champs et ses deux sens de transport. Aucun identifiant de BTP ne sert d’attestation Vigil.

| Garantie | État observé | Décision Vigil |
|---|---|---|
| Intégrité | Relecture BTP sur commit immuable et comparaison d’octets | Applicable à la relecture d’une version fixe. |
| Identité privée | Le reçu Git ne désigne pas le propriétaire Library historique ni ses ACL | Exiger l’attestation du contrôleur indépendant. |
| Création unique | ID Git et chemin distincts du triplet Library | Exiger création exclusive et réservation durable avant l’écriture. |
| Confirmation | Aucun libraryId, fileId ou versionId dans le reçu BTP | Refuser le reçu BTP. Relire la version authentifiée hors réponse de l’émetteur. |
| Usage unique | [Essai de concurrence Git](../lab-once-90149e68/README.md) avec une seule connexion | Ne pas en déduire une attestation de production. |

Relecture de métadonnées hors ligne avec les modules épinglés et la dépendance cryptography déjà présente dans le circuit.

```sh
python3 -I review.py
```

[Résultat](review-result.json) obtenu en mémoire à partir des objets Git d’origine, du reçu et de la projection des champs BTP. Aucun test physique, aucune mutation de Library. La routine compare_after_independent_authentication ajoute la cohérence des octets non signés, du manifeste, des 42 liaisons, de la preuve d’installation et de la relecture avant et après contrôle temporel. Elle ne réalise aucune authentification, n’émet aucun reçu et ne modifie pas la décision de signature. Elle n’a pas été exercée sur une remise réelle.

## 3 · Relève pour le pilote

1. Le responsable de remise doit disposer d’un contrôleur authentifié distinct de l’émetteur et relié au destinataire historique. Vérifier via son canal l’identité, la confidentialité personal-private non partagée, la création exclusive, la capacité à réserver et consommer une seule fois et à relire une version fixe dans le délai de 900 s. Les outils Library de cette session ne garantissent pas ces propriétés. Aucune approbation textuelle ne remplace cette preuve. Maintenir le relais HTTP 410 fermé.
2. Vérifier le fichier 4. Après attribution d’un créneau, faire examiner le raccordement sur la référence exacte du [contrat](../queue-d597ec70/handoff.inactive.json), le parent, le workflow et les trois jobs build, sign, install sous production. Ne jamais changer les indicateurs du gabarit pour le rendre exécutable. Le circuit historique vise le code 4.
3. Reconstruction protégée à partir des 105 entrées. Exiger 12 158 914 octets et `6598b00d825483200f90c15991d32fe7309201f9e086bf140b7687a4a7f607e9` avant signature. Même certificat, installation neuve puis 4 → 5 sur API 26 et 35, sans désinstallation intermédiaire, conservation de l’UID et des préférences. Exiger les mêmes octets installés et remis.
4. Dans le job vivant, lier l’identité et la provenance à chaque phase. Réserver avant création, relire indépendamment la copie privée nommée Vigil-by-Naxa-0.1.4-5.apk et son triplet immuable, vérifier sa confirmation, consommer une seule fois. Mettre en quarantaine toute issue ambiguë et retirer les transferts. Aucun rejeu du même ticket. Aucune sortie publique.
