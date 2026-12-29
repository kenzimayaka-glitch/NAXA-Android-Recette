# NAXA Collect · 0.36 · transport d’un appareil déjà géré

État **hors diffusion**. Le code `fcb07f3127d1efcc81442b11c5bd1729ea3cabd3` est une variante isolée de `1defba4955d7f4b41c3544c8b66a6dcb4905e8ee`. L’arbre attendu est `4b7b67191f1fc98ebaeb14d8b74098d0d5a6dd65`. Ne pas lui attribuer les résultats de la compilation du candidat précédent et ne pas utiliser son binaire. Le prix, les contrôles métier et les décisions de l’établissement ne changent pas.

## Remise privée au pilote Jobly

La lecture Git anonyme a échoué avant compilation lors de [Jobly 52575964567](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52575964567/job/162680089646). Le connecteur du produit lit l’arbre, celui du compte Jobly a renvoyé 404. Le composant nécessite un montage **en lecture seule, privé et déjà autorisé** du présent dossier et de `collect/0.35-35/revue/Collect-0.35-35-sources.zip` avec leur arborescence relative sur le runner Jobly. Aucun secret, transfert de sources sur une branche publique, téléchargement de client de contrôle ou relance de la lecture refusée.

- Réserver la branche `ci/naxa-collect-036-transport-1defba49`, runner GitHub hébergé, sans environnement de signature. L’exemple `jobly.inactive.yml` n’est jamais déclenché depuis ce dépôt. Il suppose la remise privée dans RUNNER_TEMP/collect-private et l’empreinte du lot confirmée par le pilote. Ne pas le publier tant que cette remise n’est pas disponible.
- Le fichier `restore.py` contrôle l’archive, le complément de 21 fichiers, les modes et les empreintes de chaque objet, puis l’arbre Git complet. Inventaire rapproché en mémoire avant remise, 378/378 fichiers. Les six binaires graphiques sont sous assets par identifiant de blob. Le script et les contrôles suivants n’ont pas été exécutés par Jobly.
- Les trois essais JVM ciblent les origines et chemins, l’identité ou l’usage incorrect et une négociation TLS mutuelle de boucle locale, avec et sans certificat. Les identités temporaires de test ne sont jamais installées. La compilation de contrôle attend FIRST_JOIN et dix champs vides. Elle ne peut pas être signée.
- La qualification du transport Android requiert en plus une attribution de banc par le gestionnaire existant sur émulateur isolé. Vérifier les refus de profil absent ou en attente, de titulaire erroné et de certificat retiré. Sur les deux origines vérifier la demande, le statut, la révocation et la reprise interrompue. Sans ces résultats garder cette variante à part. Aucun essai sur le Honor.

## Contrat avec l’exploitant My NAXA

L’interface de l’autorité reste collect-membership-v1. La mise à jour est celle du canal privé Collect et ne passe pas par le programme transversal de notifications ou de sauvegarde. Référence d’interopérabilité My NAXA `636f79a02ea8ba093385ac02730c699f9a329694`. La remise antérieure n’atteste aucune configuration réelle de la version 36.

Le système doit **déjà** gérer l’identité de l’appareil et autoriser l’accès à sa clé non exportable pour cm.naxa.collect. Cette branche ne provisionne rien. Si cette solution n’est pas disponible, ne pas la substituer à un transport privé transparent effectivement attesté. L’application lit les restrictions Android à chaque ouverture, sans journaliser les valeurs. La politique ne confère aucun rôle. Les deux origines et clés publiques de signature de contenu, distinctes, restent fixées lors de la construction contrôlée du paquet.

| Restriction gérée | Contrat |
| --- | --- |
| collect_identity_alias | Alias local déjà autorisé dans Android KeyChain |
| collect_identity_sha256 | SHA-256 hexadécimal minuscule du certificat client DER, jamais celui de la clé de signature des annonces |
| collect_membership_origin | https et hôte exact du paramètre JOIN_HOST, sans barre finale |
| collect_updates_origin | https et hôte exact du paramètre NOTICE_HOST, sans barre finale |

Dans le périmètre privé de l’exploitant, conserver les justificatifs du profil hors Git. L’outil `points-prives/verify_binding.py` accepte un répertoire d’attestations, puis deux empreintes indépendamment validées de review.json et deviceEnrollment.evidence, en Python avec cryptography 42 ou plus récent. Le répertoire contient les entrées attendues par prepare.py, le certificat public device-leaf.der et le fichier managed-policy.json (quatre chaînes ci-dessus). Pour cette seule variante, deviceEnrollment.evidence est un objet JSON de champs product, source, tree, policySHA256, leafSHA256, expires (secondes Unix), revocable et enrolled. Les empreintes portent sur les octets exacts. Aucun secret, alias réel ou certificat de terminal ne doit être envoyé au dépôt ou au pilote. Le contrôle de cohérence local ne vérifie pas l’autorité émettrice ni la révocation en ligne. Il ne déclenche aucune publication.

## Signature et réversibilité

La demande de revue reste inactive et le digest d’admission vide. Le mainteneur doit figer une seule révision après la preuve du transport, reconnaître son arbre et la version 0.36 code 36 pour la seule entrée Collect. Le script historique de la branche attend encore la 0.25 et le circuit central la 0.21. Ne modifier ni la source commune ni les autres produits. Reconstruire le paquet configuré avec JOIN_HOST, JOIN_SPKI, NOTICE_HOST et NOTICE_SPKI préfixés NAXA_COLLECT_, sans affectation de site, de pilote ou d’institution. Contrôler le profil, les refus et l’empreinte à admettre avant tout créneau de signature. Après signature officielle vérifier identité historique, taille, SHA-256, installation neuve et remplacement de la 0.21 sans suppression de données. En cas de refus, écarter la branche de transport. Aucun changement de production à annuler.
