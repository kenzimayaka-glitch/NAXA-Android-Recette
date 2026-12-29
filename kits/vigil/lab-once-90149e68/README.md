# Vigil · Réservation de recette et contrôle du destinataire

**État au 29 décembre 2026.** Preuve de fonctionnement limitée à la branche privée de recette. Aucune autorisation de signature. Le [kit 7002d485](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/7002d485262befd371e22b2fbb2dc702b5abfff5/kits/vigil/queue-90149e68/) et la source 90149e68 restent gelés. Aucun déclenchement de workflow, aucune mutation de Library, aucune tentative de remise commerciale.

## Expérience réalisée

[Journal des observations](./evidence.json). Les opérations Git natives ont porté sur le répertoire dédié `kits/vigil/lab-once-90149e68/` de la branche existante `kit/vigil-1665e3d9`. Un seul ticket de test, une archive synthétique préexistante, deux noms de concurrents fictifs. Les deux demandes passent par le même connecteur, sans création d'une nouvelle identité. Ni secret ni clé de production. Aucun rejeu des 199 contrôles ou de la compilation.

| Transition | Tête attendue | Écriture conservée | Candidat concurrent écarté |
| --- | --- | --- | --- |
| Réserver | `7002d485262befd371e22b2fbb2dc702b5abfff5` | lab-a · `ecdbc4d44bb66c98c0223511ab865689a629368a` | lab-b · `557950c4cde86a867d9d9579c4f644df65b2ccc3` |
| Consommer la réservation de lab-a | `ecdbc4d44bb66c98c0223511ab865689a629368a` | lab-b · `d479b65c91b213225eab20203dd43711283e6094` | lab-a · `79728d110c2c581a38d6911e089123e4434ff9eb` |

À chaque phase, deux commits frères ont été proposés concurremment par update_ref sur la même tête attendue, sans forçage. L'une des demandes a répondu success=true et l'autre « Action failed ». Aucun motif HTTP détaillé n'est disponible. Le contrôle après écriture a retrouvé exactement le commit gagnant et un seul nouveau fichier. Les deux autres commits sont divergents et ne font pas partie de la branche. Aucun essai refusé n'a été relancé.

Une nouvelle lecture sans les objets de requête initiaux a retrouvé la réservation et la consommation depuis leurs SHA immuables puis depuis la branche. Les blobs, le lien au ticket, le bénéficiaire synthétique et le SHA-256 de l'archive de recette concordent. Le nouvel état exclut une deuxième réservation et une deuxième consommation. La consommation est un exercice de stockage fictif, sans validation d'identité commerciale. Le verdict de remise réelle est resté HOLD dans les deux états.

## Limites et conditions d'emploi

La preuve porte sur la persistance hors processus et la concurrence de deux écritures sous la même tête Git. Elle ne prouve pas une conservation inviolable si un tiers peut réécrire la branche, une création exclusive imposée par Library, une transaction distribuée ou une protection contre un autre chemin d'écriture. Le nom de fichier seul ne verrouille rien. Ne jamais transformer ce registre de laboratoire en autorité réelle par simple changement d'identifiant.

Pour une future admission, le contrôleur doit retrouver l'ascendance approuvée et le même identifiant de destination stable, commun à toutes les tentatives, indépendamment du ticket aléatoire. Il doit être le seul chemin habilité à émettre la création. Toute réservation déjà présente, divergence, écriture ambiguë ou rupture de la chaîne interrompt le traitement. Ne pas réessayer sur une tête plus récente. Après réservation, une perte de réponse impose la réconciliation de l'état distant en lecture seule. Une réservation expirée ne rend pas une seconde écriture licite. Consommer uniquement après vérification indépendante du destinataire, des preuves Android et de la relecture de la version exacte. Ne jamais remplacer la preuve de création exclusive par une recherche préalable du nom.

## Contrôle indépendant du destinataire

Le contrôle de métadonnées a porté uniquement sur la sonde du run 52508402540. Le contexte personnel et les identifiants du fichier correspondent. Le connecteur ne renvoie pas de preuve indépendante liant le destinataire historique à l'identité propriétaire, ni d'inventaire authentifié des droits directs et hérités. Les champs observés sont énumérés dans le journal sans valeurs privées. Les copies antérieures relues par la même connexion et les noms fictifs de cette expérience ne peuvent satisfaire ce contrôle. Aucun nouveau téléchargement. Le contrôle d'identité reste en refus.

**Prérequis minimal.** Une autorité déjà habilitée, indépendante de la connexion Library d'écriture, doit attester sur son canal authentifié la correspondance entre destinataire CMS historique et propriétaire de la destination personnelle exacte, la confidentialité effective, l'absence de partage non approuvé et le mécanisme garantissant une seule création. L'attestation doit être vérifiable par le contrôleur et liée au défi frais, à l'audience, au produit, à la source, au run et à sa première tentative, au SHA-256, au destinataire et à l'échéance. Après écriture, exiger une confirmation indépendante de l'identifiant immuable, de la version, des droits et de la relecture complète. L'empreinte configurée ne remplace pas celle du futur APK signé. Sans cette autorité et la garantie de création exclusive, maintenir le refus. Aucun identifiant d'accès ou secret à remettre dans la conversation.
