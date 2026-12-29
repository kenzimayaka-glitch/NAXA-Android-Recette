# Google · contrôle administratif en lecture seule

**En attente d’une session administrateur autorisée.** Cette fiche ne lance aucune commande. Un refus ou une vue partielle laisse le contrôle indéterminé. Ne demander ni clé, ni jeton, ni archive de comptes. Ne rien activer, accorder, révoquer ou facturer.

## 1. Une seule fois pour l’émetteur

Dans le projet source déjà approuvé, retrouver le compte de service central désigné à partir de la référence interne de l’administrateur. Vérifier sur place son identifiant immuable, son état actif, le projet source, l’API Firebase Cloud Messaging et la liaison de charge de travail. Si le principal ou le projet source n’est pas désigné, s’arrêter ici. Ne pas prendre par défaut l’émetteur d’un produit.

Vérifier si le compte est attaché au seul service prévu ou si le fournisseur fédéré déjà configuré lie l’émetteur OIDC, l’audience, le sujet et l’environnement exacts. Pour une délégation, vérifier la permission d’utiliser ce seul compte. Une délégation globale, une ambiguïté sur le sujet ou un prérequis payant suspendent la suite. Ne jamais ouvrir l’onglet des clés ni demander de jeton de contrôle.

Restituer uniquement l’heure UTC et trois états **oui / non / indéterminé** pour le compte actif identifié, l’API d’envoi et la liaison de charge vérifiée. Le nom technique local de restitution est « émetteur central ».

## 2. Même lecture pour chacune des huit cibles

| Produit | Projet cible | Paquet attendu | Client Drive à contrôler |
|---|---|---|---|
| Services | `naxa-services` | `cm.naxa.naxaservices` | Hors périmètre |
| WideMeet | `naxameet` | `cm.naxa.widemeet` | Hors périmètre |
| Jobly | `jobly-276db` | `com.jobly.android` | Hors périmètre |
| BootiK | `bootik-819ae` | `cm.naxa.bootik` | Hors périmètre |
| NAXA+ | `naxatechnologie` | `cm.naxa.app` | Android |
| Loyable | `loyable-5a66e` | `cm.naxa.loyable` | Android |
| Kiosko | `kiosko-675fb` | `cm.naxa.kiosko` | Android |
| GrillaD | `grillad` | `cm.naxa.grillad` | Web et PKCE |

1. Sélectionner directement le projet indiqué. Dans les paramètres Firebase, comparer localement projet, numéro d’expéditeur, paquet et variante. Confirmer le périmètre exclusif du projet auprès de son responsable, sans ouvrir les autres applications. Pour NAXA+, vérifier le périmètre des variantes. Si la séparation ne peut pas être garantie, laisser la cible fermée.
2. Dans IAM, filtrer sur l’identité exacte de l’émetteur central. Vérifier les droits directs, hérités, conditionnels, les éventuels refus et les limites de périmètre. Consulter le détail des permissions des rôles. Si l’analyseur de règles est déjà disponible et autorisé, contrôler **pour ce principal** la permission `cloudmessaging.messages.create` sur le projet. Le résultat pour l’administrateur connecté ne répond pas à cette question. Un rôle visible ne suffit pas à exclure d’autres droits.
3. Classer le résultat **strict** si le seul droit effectif sur la cible est la création de messages, **absent** si l’absence de droit est établie, **refusé** si un refus effectif s’applique, **élargi** si des droits supplémentaires existent, **indéterminé** si la lecture est incomplète. Signaler à part toute condition non résolue. Un refus de consultation est indéterminé. Ne pas altérer l’identité historique, en particulier celle épinglée par Kiosko.
4. Pour les quatre lignes Drive uniquement, contrôler dans le projet OAuth déjà associé le type de client, le nom du paquet et la concordance locale de l’empreinte du certificat Android ou, pour GrillaD, le rappel Web enregistré. Comparer la portée Drive déclarée avec `https://www.googleapis.com/auth/drive.file`. La configuration déclarée ne prouve pas le consentement effectif. Ne consulter ni utilisateurs, ni fichiers, ni listes de dossiers, ni jetons. Aucun droit Drive pour le compte FCM.

## 3. Restitution minimale

Une ligne par produit, identifiée par son nom commercial, selon le modèle ci-dessous. Laisser « hors périmètre » pour les quatre lignes sans Drive.

```text
Produit | Cible concordante | Projet exclusif | Droit effectif | Condition non résolue | Client Drive concordant | Portée Drive déclarée conforme
…       | indéterminé       | indéterminé      | indéterminé    | indéterminé            | indéterminé              | indéterminé
```

Ne conserver ni adresse de principal, identifiant de client, numéro d’expéditeur, certificat, nom de tiers, politique brute, capture ou valeur d’authentification. Aucune bascule automatique. L’examen de cette fiche est séparé d’une éventuelle écriture IAM et d’une recette fournisseur.
