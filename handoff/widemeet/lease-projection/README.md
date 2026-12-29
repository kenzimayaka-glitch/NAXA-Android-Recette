# WideMeet et My NAXA · validité au départ

[Jobly 52519679250](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52519679250/job/162485642385) · SUCCESS · [workflow temporaire](https://github.com/kenzimayaka-glitch/NAXA/commit/9d956390f4bc941f9314f22e4ede385911feae89) · retrait 1d7b4196e48065eeb250a59ee740dd0f2a33bacd. Aucun appel FCM. Aucun changement de configuration, d’identité ou de permissions. Registre réel fermé.

## Provenance

Les deux scripts du banc accompagnent le [manifeste](./inputs.json). Rétablir dans le même dossier privé les deux entrées [preflight.py et registre.json](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/3852f8ac1b92a87ab84f3a05a2f3004d5bfd397e/laboratoire/my-naxa/notifications-backup/pilotage-v2/audit-fournisseurs/) et le [port de session de la révision Jobly](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b50ed299abfeb86e69327846a8fae6d01b9d060b/packages/widemeet-domain/push-delivery.mjs). Même objet Git du port sur code 12 et 109e4cb2. Lecture locale de la projection WideMeet du pilote. La session, l’installation, les droits et les dates sont synthétiques. La fonction de transport est intégralement remplacée et tout autre fetch interdit. Aucune clé ou référence utilisable n’est incluse.

## Résultats

- Le répartiteur réel lit la cible deux fois, termine une fois puis relit une file vide. 18 réservations synthétiques, 18 clôtures, aucune seconde attribution. Deux projections conformes à 120 secondes ont obtenu une réponse de mémoire. Le champ de données et le bloc Android concordent. Contrôle d’absence de notification Android automatique. La configuration WebPush séparée n’est pas qualifiée.
- 15 annulations avant le transport de laboratoire. Les cas comprennent un bail de 119 999 ms, deux secondes, une expiration, une installation remplacée, le changement de génération ou de session, une extension de bail et le retrait de chacun des huit prérequis de projection.
- Une échéance est franchie entre le second contrôle et la tentative de départ. Le banc la bloque avant toute sortie. Le port conserve le résultat incertain et ne relance rien. Cette issue ne doit jamais alimenter un compteur de succès.
- La projection avec raccourcissement autorisé sur le banc seul donne successivement 120, 119, 119, 2, 1 secondes puis deux refus. L’heure courante est arrondie vers le haut et la limite vers le bas. Aucun raccourcissement en production.

## Décision attendue du pilote

Le [contrat SQL de cible](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/9a4955274b4382d074eef8bf0f58a3417aca5bad/docs/widemeet/hosted-migrations/widemeet_push_inbox_alignment.sql) n’expose pas une échéance Android ni la liaison complète du hub. Le banc associe un contexte séparé à la réservation unique. Le délai de reprise de la file ne donne aucun droit à émettre pendant 120 secondes. Le pilote My NAXA doit décider et faire appliquer le lien à la réservation côté serveur, imposer le contrôle au dernier instant puis rapprocher les résultats sans rejouer les incertains. Avec le port actuel, refuser dès qu’il reste moins de 120 secondes. Un fournisseur capable de raccourcir exigerait un adaptateur distinct revérifiant la durée restante sans extension, y compris aux reprises. Avant une livraison réelle, le pilote et l’administrateur habilité doivent autoriser le même binaire et l’appareil de recette consentant. Ce banc n’autorise aucun envoi.
