# Interopérabilité Collect et My NAXA · Preuve du banc Android

[Source Collect 0.34](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/08f718f4d85093141798f268440ba2ef03475b91) · [Autorité du banc](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/6e0ae44de811400b267e1a8a9ff68a9b1aeb0126/preparations/my-naxa/collect-034-admission) · [7 échanges JVM de My NAXA](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52486368150/job/162373296623) · [Android 35 avec TLS mutuel](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52488013372/job/162378801222) · [rapport filtré](jobly.json).

## Correspondance du protocole

Le banc Android exécute les fichiers authority.py et bench.py de la révision My NAXA désignée ci-dessus. Les empreintes SHA-256 des deux sources et des deux fichiers Kotlin sont contrôlées avant compilation. Les méthodes du dépôt, l’autorité et la signature du protocole sont reprises sans traduction. Le scénario initialise son propre annuaire de test et un registre SQLite jetable, sans institution ni identité hébergée.

| Sujet | Comportement convenu sur le banc |
| --- | --- |
| Entrée | POST /collect/v1/membership. Les cinq lignes UTF-8 strictes sont collect-membership-v1, cm.naxa.collect, REQUEST ou STATUS, référence et défi. UUID v4 aléatoires canoniques distincts, aucun LF final. L’autorité limite la demande à 160 octets et consomme le défi. |
| Titulaire | Le certificat TLS client éphémère identifie le transport du sujet synthétique. Ni référence ni défi ne valent identité. La décision appartient au plan de contrôle indépendant. Aucune route de décision n’est exposée. |
| Décision | REQUEST idempotent par référence et titulaire, STATUS sans création. Réponse signée en écho exact, PENDING, APPROVED suivi de LOGIN, 120 et des cinq champs liés, ou REVOKED. Voir [format](../membership-v1.json). |
| Refus | DENY et WITHDRAW restent distincts dans l’autorité mais se traduisent tous deux par REVOKED. Un refus HTTP, un écho non conforme ou une signature invalide verrouille l’accès sans attester une révocation. Le client 0.34 affiche un retrait même si le premier accès a été refusé. Une formulation neutre est préparée séparément. Aucun nouveau mot-clé sur le fil. |
| Reprise | À la recréation de l’activité, seule la référence et son empreinte de liaison subsistent. Une lecture fraîche est exigée. La configuration ne remplace ni identification, ni contrôles d’accès métier. |

## Ce que démontre le nouveau job

Le runner a vérifié l’arbre `dc6759aca8499be87c2fdd2dbb26441904c750ed`. L’APK Debug instrumenté utilise FIRST_JOIN et le port JoinPort du banc, sans paramètre institutionnel ni point de service ajouté à la Release. Les certificats et clés éphémères restent sur le runner et dans le stockage privé du banc. Aucun secret n’est archivé par la sonde. Connexion HTTPS à la boucle locale seulement, vérification d’hôte et de chaîne, certificat client exigé, deux clés de réponse indépendantes. La fin du job confirme l’effacement des données de l’émulateur et du registre.

1. L’accès sans certificat a été refusé. Le formulaire a ensuite soumis REQUEST et affiché PENDING. Le superviseur fictif a décidé séparément.
2. Le premier STATUS a ouvert uniquement la connexion au site affecté. Aucun droit d’opération, compte ni authentification institutionnelle réelle.
3. L’activité a été recréée et verrouillée. Le deuxième STATUS a retrouvé exactement la même liaison. Le superviseur a retiré le droit du banc. Le troisième STATUS a fermé l’accès et l’ancienne liaison est restée refusée.
4. Les trois avis de test ont démontré le rejet de la clé d’adhésion pour les annonces et deux lectures concordantes par la bonne clé. Un flux opaque aléatoire de 8 192 octets a été interrompu volontairement après 512 octets. Une réponse 206 a complété le fichier avec le SHA-256 exact. Après retrait, les routes d’annonce et d’accès direct ont toutes deux rendu 403.

Le flux est une fixture de transport et ne constitue pas un APK. L’essai n’a exécuté ni installation ni signature Android. Le banc emploie les vrais vérificateurs de Collect, le stockage Android et le composant Compose. Le transport privé instrumenté fournit les identités TLS. La preuve JVM sur le transport configured de JoinService reste distincte. Aucune présomption de couverture de TLS mutuel dans le paquet de production.

## Décisions bloquant un raccordement réel

1. L’autorité My NAXA doit accepter l’identification du demandeur hors des cinq lignes et son lien au sujet, au décideur compétent et au périmètre. Le client de production n’installe pas de certificat de banc. Si un certificat par utilisateur est exigé directement dans l’application, prévoir son mécanisme légitime de fourniture, de sélection et de retrait avant tout raccordement. Sinon prouver le transport privé authentifié et la propagation d’identité compatible avec le client. Ne pas ouvrir le service sur la seule référence.
2. Fournir les origines HTTPS privées et les clés publiques de vérification authentifiées pour JOIN et NOTICE, distinctes de la clé APK. Aucun nom réservé du banc, certificat éphémère ou autre produit ne vaut paramètre admis.
3. Retenir un unique candidat, son arbre et le profil effectif avant d’affecter un créneau Jobly. La [remise historique](../REMISE.md) reste inactive. Mesurer après signature la nouvelle empreinte, l’installation neuve et la mise à niveau privée depuis la 0.21. Aucune autorisation réglementaire ne se déduit des essais.
