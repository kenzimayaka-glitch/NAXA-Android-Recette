# NAXA 360 · Réception des preuves P0 du code 21

**Lecture préparée, non exécutée.** Aucun ordre de publication. N’utiliser que sur le poste habilité, après confirmation du déploiement Production actif par l’opérateur du projet naxa-control et accord de contrôle. Ne transmettre aucun secret ni journal de session. Si le résultat du précédent transfert reste inconnu, consulter uniquement la fiche du déploiement actif. Ne pas relancer la publication.

## Ce qui est établi

Le manifeste de l’alias communiqué le 29 décembre à 10 h 37 UTC correspond au JSON de l’archive privée eb418275 après restitution du saut de ligne final. SHA-256 attendue du fichier contrôle `2e8e11b25d7e035fcd9ccf79d4036c81955e646fc6f5e86ae8aa71a3eda68010`. Ce constat ne donne aucune identité de production.

## Contrôle limité aux fichiers statiques

1. Dans la fiche **Production** du projet, relever état actif, UUID complet, origine, commit, branche et possibilité de retour. Conserver la pièce côté opérateur. Arrêter en cas de version différente. L’aperçu c9af0bef et le retour e2362440 sont exclus.
2. Si la pièce de comparaison statique des deux origines existe déjà, la réutiliser. À défaut, conserver ensemble les deux fichiers de ce dossier sur le poste autorisé. Avec Node déjà installé (version 20 ou supérieure), utiliser uniquement l’UUID constaté en production.

```text
node reception.mjs UUID_PRODUCTION --read-static-only
```

Le script n’est pas une procédure de publication. Il ne reçoit ni jeton, ni mot de passe et ne suit aucune redirection. Il lit le manifeste en premier, puis les ressources de l’URL immuable et du domaine officiel. Le bordereau privé épinglé contient 35 lignes, dont la règle _headers, contrôlée par la politique de cache de quatre réponses. L’export présente uniquement la date, les hôtes, l’UUID fourni, l’empreinte du bordereau et les compteurs. Une redirection, un accès refusé ou une dérive arrête le contrôle. Ne pas modifier les protections. Le contrôle n’atteste pas que l’UUID entré est Production, le renouvellement de la PWA ou une habilitation STAFF.
3. Joindre à la confirmation de l’opérateur la preuve de parcours STAFF autorisée et la réception PWA. [État du contrat My NAXA](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/a8eb0ff0de600adf6d70deb7cb0feb6c906ac8b5/docs/naxa-control/qualification/raccordements-038/README.md). Ne pas emprunter une session et ne créer aucun compte pour cette vérification.

## Après réception

Le [protocole d’unique bénéficiaire](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/748d57395264f1daeaf83c0b1063af07f0dba95d/docs/naxa360/PROTOCOLE_PILOTE_UNIQUE_018.md) réserve au pilote central la décision de P1 à P4. Une habilitation temporaire à des indicateurs ne vaut pas affectation commerciale. Aucun essai de remise tant que le mandat permanent sur les sites A et B et la capacité v1 ne sont pas attestés. Le seul test de coupure en ligne admissible est une omission de réponse ciblée déjà autorisée après validation du ticket. À défaut, garder la coupure au laboratoire.
