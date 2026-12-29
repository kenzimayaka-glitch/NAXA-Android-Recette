# My NAXA · Candidat STAFF 0.3.8 (12) · 822a9748

**Dossier inactif.** Aucune signature, installation ou diffusion de ce dossier. La seule version signée remise aux utilisateurs habilités reste la 0.3.7 (11). La version 0.3.8 n’ayant jamais été distribuée, ce correctif conserve le numéro 12. Ne pas employer les parties de b32804da dans le nouveau fichier. Ne pas reconstruire pour la seule signature.

### Entrées exactes

- [Sources Audrey](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/tree/822a974882206e15978826c429d381135eaf1305/apps/android/my-naxa). Le plan contient les 73 empreintes. Les seuls changements applicatifs sont ServicesPanel, N360Panel et ClientReviewPanel. ReceiptActionsTest étend le banc.
- [Jobly 52520362985](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52520362985/job/162487978409). L’archive chiffrée transitoire de sortie a été contrôlée avant déchiffrement. Le fichier brut reste dans le [dossier privé immuable](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/c9482a0c0ee8eae076165355b8e4a3909c440e0a/preparations/my-naxa/0.3.8-12-822a9748). Les identités de transfert temporaires ont été abandonnées après relecture. L’accès applicatif ne dépend pas de la conservation de l’artéfact Jobly.
- Le sous-arbre non signé est `dfaf4bf28b8ffb8a7a67e73c2a271a1e85f4a10f`. Ses 22 fragments binaires ont été téléchargés et vérifiés un à un puis réunis en mémoire. APK de 10999351 octets, SHA-256 `6fd5901d14faef830c8ef514abac498f12c237f05f917e7f37d002cd95bb59b6`. Les 124 entrées du ZIP sont intactes. Identité du manifeste compilé `2f12180d5ae0a156e17387dc9b4c7f59a43a58863a33c70231a2116bb089f91f`.
- Le précédent code 11 est dans [l’archive de référence](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/b66cb79c18396d815d9f7c63bc0cc39d93f02609/payload). Les 21 objets Git concordent en taille et identifiant avec le reçu. SHA-256 du précédent APK signé selon sa livraison `b4a038fc51faa2b1d6513158223bb3d05d650f7f6274d7028204ba5eaa88b5a9`. Ne pas confondre comparaison de ces métadonnées et nouvelle vérification du certificat sur émulateur.

### Contrôles du pilote de signature

1. Vérifier l’admissibilité métier, le créneau exclusif et la provenance dans le circuit historique [52399026149](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52399026149) sur Jobly. Aucun autre workflow ni profil de test ne satisfait ce contrôle. Conserver les protections. Ne jamais substituer la référence ancienne d’un workflow figé à la présente entrée.
2. Sur le runner autorisé, récupérer les dossiers privés par le transfert chiffré habituel. Comparer `signing-plan.json`, les objets de l’archive, leur ordre et l’empreinte du fichier reconstitué avec `python3 -B gate.py <dossier-non-signé>`. Ce contrôle ne donne aucune autorisation de signer.
3. Une fois le créneau accordé, appliquer le circuit historique avec le seul alias autorisé et le certificat SHA-256 `efab8f4986bb36824b4f45679ef995bdf01aa7c618e0c0ba4e960213de9206d6`. Rejeter tout écart, y compris un fichier recompilé. Exécuter `python3 -B gate.py <dossier-non-signé> <signé-12.apk> <officiel-11.apk>` avec les outils Android dans le PATH. Le contrôle compare les contenus signés aux 124 entrées d’origine et vérifie l’unique certificat v2 des deux versions.
4. Installer la référence sur émulateur API 26, relever UID et date de première installation, mettre à niveau avec conservation des données. Sur API 35 installer directement le même APK signé. Vérifier dans les deux cas l’ouverture, la reprise, les identités, et les octets relus. Archiver le résultat chiffré puis privé, comparer le SHA-256 final et retirer le lanceur en contrôlant l’arbre de départ. Aucune action sur un appareil physique.

### Situation vérifiée

Les 14 contrôles API 26 et 35 sont passés sur le même APK de test, à 200 %. Les 22 parties privées du binaire Release réunies donnent le SHA-256 attendu. Les tests synthétiques n’installent pas le fichier Release. Le code 11 et l’ancien dossier 12 restent intacts. Le dossier n’est pas exécutable comme workflow.

[Continuité Audrey](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/41cfb091789780ac5668c7b2005b4b139e8510c2/docs/naxa-control/CONTINUITE_MY_NAXA_LIAISONS_ISOLEES.md) · [Contrôle des raccordements](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/41cfb091789780ac5668c7b2005b4b139e8510c2/docs/naxa-control/qualification/final-038-822a9748/README.md) · [Référentiel maître](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/applications/MY-NAXA.md).

Le manifeste de production Pages du 29 décembre à 12 h 22 UTC est encore l’historique. L’archive 360 seule reste celle du [dossier privé](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/36052249362c8be5a4d7042740daae8f870a7d80/preparations/my-naxa/web-875922bd). Le projet est lié à Git. Ne pas déployer la tête ni le cumul Services par erreur. Vérifier l’ID courant depuis la session Pages habilitée et exclure une bascule en cours avant tout changement. Aucun code émis, aucune nouvelle authentification demandée.

Les prérequis de [l’admission Collect](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/636f79a02ea8ba093385ac02730c699f9a329694/preparations/my-naxa/collect-035-preflight/REMISE_COLLECT.md) et de Logistics restent séparés du panneau 360. Les habilitations de production et les accès aux comptes n’ont pas changé.

### Complément de qualification du 29 décembre 2026

[Parcours STAFF et résultats](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/331aa679a1a36fcc41516f2c9362bd5e697890e8/docs/naxa-control/qualification/final-038-822a9748/parcours/README.md). 16/16 contrôles supplémentaires à 200 % sur API 26 et 35 avec deux produits actifs de laboratoire. La vérification de l’arbre applicatif complet `0ef75468a6a1ef97cd05d3703936eb4caae9b4be` confirme l’absence de modification du candidat. Les deux types de paquets, débogage et distribution, restent distincts. Le dossier ne change ni la provenance du code 12, ni le contenu du plan, ni le certificat requis.

Maintenir HOLD. Il manque la réception Pages avec identité de déploiement et restauration vérifiées, les preuves hébergées et la coordination de signature. La publication Web 360 n’ouvre pas Services. La recette physique est réservée au propriétaire et ne conditionne pas ce maintien. Aucune habilitation de production ni remise d’accès n’a résulté de cet exercice.
