# Firebase · lecture unique du compte Audrey

**Geste unique** dans [Cloud Shell](https://shell.cloud.google.com/) déjà connecté et autorisé pour le compte Audrey : copier intégralement [la commande prête à exécuter](CLOUD_SHELL.sh) avec le bouton de copie du fichier GitHub privé, la coller dans Bash et valider une fois. Le code est lisible, sans téléchargement distant, installation ou composant supplémentaire. Le compte naxa.home reste hors périmètre. Si Google demande une nouvelle autorisation, ne pas l’accorder dans ce cadre.

Le terminal indique un état par produit et le nom d’un seul fichier privé `naxa14-*.json` dans le répertoire courant. Conserver ce rapport en privé. Pour le rapprochement, fournir ce seul fichier au pilote par le canal privé déjà autorisé. Aucune capture, clé, configuration Firebase, session, commande de connexion ou autre sortie à transmettre. Les codes d’arrêt sont suffisants si le contrôle ne démarre pas. Si le fichier est déjà disponible dans le répertoire de travail, la commande équivalente est `python3 -IB naxa14.py --audrey`.

## Ce que le lecteur fait

1. Contrôle en mémoire que gcloud utilise bien le compte actif attendu. Refuse les substitutions de compte et l’impersonation usuelles. Les commandes gcloud sont non interactives et leurs flux ne sont pas imprimés. Le justificatif d’accès de la session existante reste dans le processus. Aucun consentement OAuth demandé ni profil modifié par le lecteur. Le comportement de renouvellement normal de gcloud reste celui de la session de l’opérateur.
2. Lit la liste paginée des projets Firebase visibles, avec une sélection restreinte de champs. Seul le nombre de lignes visibles et les projets reconnus pour les quatorze applications sont consignés. Les libellés sont comparés à une liste fermée. Un projet renommé, une variante imprévue ou un homonyme ne constitue pas une preuve d’appartenance. Les noms inconnus et les huit historiques sont ignorés. Le lecteur n’énumère ni utilisateurs ni fichiers ni clés, ne lit aucune configuration applicative ou stratégie IAM.
3. Pour un projet actif correspondant à un libellé admis, lit les métadonnées Android paginées. En présence d’un autre package, d’un ID incohérent avec le numéro du projet, d’un état non actif ou d’un doublon, arrête l’approfondissement de ce projet. Un projet mixte requiert une revue, sans sonde supplémentaire. Aucun suivi de redirection.
4. Pour une application Android active et isolée au package exact, lit les SHA-1 et SHA-256 enregistrés, l’état de l’API FCM et les permissions limitées du seul opérateur. La seule méthode HTTP POST est le test non mutateur `projects.testIamPermissions`. Aucun envoi FCM, même validate_only. La permission de l’opérateur ne démontre ni une identité d’exécution ni une fédération ni le droit du service d’émettre.
5. Seuls les champs utiles sortent. Le rapport local est créé avec un nom aléatoire et des droits 0600 sous Linux. Il contient le code produit, le paquet, l’ID technique des projets retenus, les empreintes publiques, des statuts et les seules permissions demandées et observées. Aucun e-mail, numéro de projet, appId, membre IAM, certificat privé ou corps d’erreur. Le script ne transmet ce fichier nulle part.

## Lire les résultats

| Indication | Interprétation |
|---|---|
| REGISTERED | L’enregistrement Android actif correspond au package. Consulter séparément les certificats, l’opérateur et l’état FCM. |
| NOT_IDENTIFIED | Aucune correspondance admise parmi les résultats visibles. Peut résulter d’un nom, d’un compte ou d’un accès différent. |
| NOT_OBSERVED | Aucun résultat observé sur cette lecture. Ne jamais créer de ressource à partir de ce constat. |
| MIXED_OR_OTHER, AMBIGUOUS, UNCONFIRMED | Revue requise. Les données d’une autre application ne sont pas conservées. |
| REFUSED, INVALID, UNAVAILABLE | Accès non accordé, réponse non reconnue ou information indisponible. Aucun droit n’est inféré. |
| WRONG_ACCOUNT, SESSION_OVERRIDE, AUTH_REQUIRED | Arrêt sur une session non conforme ou indisponible. Ne pas donner de jeton au lecteur. |
| LIMIT, INCOMPLETE | Limite ou pagination incohérente. Aucun réessai automatique ni publication. |

Un test de permission vide ou refusé n’établit pas que le projet est inexistant. Une empreinte absente ou non concordante ne retire pas une qualification de livraison antérieure. La liste des applications et la comparaison de signature ne prouvent pas la réception Android.

## Import privé par le pilote

Placer le rapport à côté d’un checkout de confiance du présent dossier et exécuter hors ligne depuis le dossier du collecteur, en indiquant le chemin réel du rapport.

```bash
python3 -IB naxa14.py --import-report /chemin/prive/naxa14-rapport.json
```

L’import vérifie les empreintes de `engine.py` et `registry.json` de la révision qualifiée 73e13164, les quatorze produits et les paquets. Il construit les lignes avec `rows_for_plan(report)` puis appelle `engine.plan(rows)`. Les indicateurs de l’opérateur ne peuvent pas alimenter les deux indicateurs serveur. Les champs `sender_bound` et `send_allowed` restent à faux par défaut de preuve indépendante. Le champ `sha_verified` indique uniquement la présence d’un SHA-256 de référence dans les métadonnées lues. Ni ce drapeau ni un rapport modifié ne peuvent ouvrir une route. Aucune écriture dans le registre. Le rapport n’est pas une attestation signée.

Ne pas perdre les statuts par projet du JSON en interprétant le résultat du moteur. Un refus ou une réponse incomplète ne deviennent pas des absences. Les états attendus du moteur à ce stade sont INVENTORY_REQUIRED, INCOMPLETE ou AMBIGUOUS.

[Références des certificats](CERTIFICATS.md) · [Liste des projets](https://firebase.google.com/docs/reference/firebase-management/rest/v1beta1/projects/list) · [Applications Android](https://firebase.google.com/docs/reference/firebase-management/rest/v1beta1/projects.androidApps/list) · [Empreintes publiques](https://firebase.google.com/docs/reference/firebase-management/rest/v1beta1/projects.androidApps.sha/list) · [Test des permissions](https://cloud.google.com/resource-manager/reference/rest/v1/projects/testIamPermissions) · [État d’un service](https://cloud.google.com/service-usage/docs/reference/rest/v1/services/get)
