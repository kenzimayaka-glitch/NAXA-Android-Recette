# Collect 0.31 · Contrat local d’annonce HTTPS

Ce banc ne publie rien. Il exerce la lecture d’une annonce en mode debug sur émulateur Jobly API 35. Le certificat de laboratoire ne figure dans aucune variante distribuable. Les données de test ne représentent aucune version publiée. P095 et P098 conservent leur statut partiel.

## Frontières de confiance

- La configuration officielle attend `NAXA_COLLECT_NOTICE_HOST` pour l’hôte et `NAXA_COLLECT_NOTICE_SPKI` pour la clé publique de vérification des annonces. Cette dernière est un SPKI RSA DER encodé en Base64. Elle est indépendante du certificat historique de signature de l’application et du certificat TLS du serveur. Aucun paramètre hébergé n’est lu par la sonde.
- Le service Android de production exige une variante release configurée et une installation dont le certificat correspond. Son point d’entrée `ReleaseChannel.lookup` crée un défi UUID, prend l’heure monotone avant la requête, ouvre la connexion et appelle `readSignedNotice`. À version identique, il contrôle aussi le nom, la longueur et le condensat de l’APK existant. Ces portes restent en place. Le banc rejoint le code au niveau du lecteur de la réponse HTTPS. Il ne rend pas le client debug admissible au canal commercial.
- L’émulateur atteint exclusivement le serveur de boucle locale du runner par redirection du port 18443. Le serveur écoute sur 127.0.0.1. Le certificat de test porte cette adresse dans son SAN, et le magasin de confiance dédié à la connexion de test ne contient que ce certificat. Le vérificateur du nom d’hôte du système reste actif. Les clés TLS et de publication de laboratoire sont générées séparément, puis leurs fichiers sont supprimés après chargement. L’application ne reçoit aucune clé privée.

## Requête et réponse

`GET /collect/v1/notice?challenge=<UUID>` sur HTTPS, sans cache ni suivi de redirection. Le client officiel demande une réponse sans compression, attend au plus 10 s pour la connexion et 15 s par lecture. Une réponse 200 doit annoncer entre 1 et 16 384 octets et fournir exactement ce nombre d’octets. Le champ HTTP `X-Collect-Signature` porte la signature SHA256withRSA du corps brut en Base64. Clé RSA de 2 048 bits au minimum. Aucun recodage avant contrôle.

Le document UTF-8 compte exactement 18 lignes séparées par LF, sans ligne finale vide.

| Position | Contenu |
|---|---|
| 1 à 4 | `collect-release-v1`, `cm.naxa.collect`, `commercial`, `published` |
| 5 | Défi UUID canonique de cette demande |
| 6 à 8 | Code de version au moins égal à celui installé, nom numérique avec points, API minimale compatible |
| 9 à 11 | Taille en octets de 1 à 536 870 912, SHA-256 hexadécimal minuscule de l’APK, empreinte officielle attendue |
| 12 et 13 | Révision source hexadécimale de 40 caractères et référence de qualification |
| 14 à 16 | Trois compteurs entiers positifs et identiques |
| 17 et 18 | Notes FR et EN non vides de 1 à 1 800 caractères chacune, sans caractères de contrôle ni de format |

Le contrôle de fraîcheur porte sur la demande. Le délai monotone depuis son départ doit rester entre 0 et 30 000 ms, bornes incluses, après lecture et vérification. Le protocole v1 ne porte aucune date de fin absolue du contenu éditorial. Le scénario lent envoie cinq fragments à 6,2 s d’intervalle avant le solde. La sonde exige le refus après plus de 30 s, avec une signature valide et sans exception de transport.

## Limite de la recette

La sonde isole le bon cas et huit motifs de refus. Les en-têtes de sélection du cas et de rappel de l’empreinte publique appartiennent exclusivement au serveur jetable. Ils ne font pas partie du contrat officiel. Une signature correcte n’atteste ni l’existence du fichier déclaré, ni son installation, ni un accord de publication. Les étapes d’admission, les deux entrées officielles, la publication autorisée, la distribution privée et l’essai de mise à niveau signée restent distincts. Aucun téléchargement d’APK, envoi d’annonce ou changement d’accès ne fait partie de cette recette.
