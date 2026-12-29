# Collect 0.34 · Proposition de raccordement privé

État inactif. La première installation ne dépend plus du choix d’un établissement. Il n’existe dans cette remise ni service ouvert, ni mandat, ni droit, ni point d’envoi préconfiguré. Le contrat ci-dessous est une proposition côté Collect. Son adoption par My NAXA et l’exploitation du canal restent à confirmer. N’utiliser ni domaine deviné ni clé d’un autre produit.

## Profil de construction protégé

- Laisser vides NAXA_COLLECT_ORG_PROJECT, NAXA_COLLECT_ORG_PUBLISHABLE_KEY et NAXA_COLLECT_ORG_SITE. Ne pas les remplir depuis une entrée générique du fichier mobile. Les trois paramètres du pilote restent également vides. Le chemin FIRST_JOIN est obligatoire pour cette distribution.
- Faire admettre NAXA_COLLECT_JOIN_HOST et NAXA_COLLECT_JOIN_SPKI, autorité dédiée de My NAXA, sous contrôle de son propriétaire. Sans cette paire le seul échange disponible est la remise manuelle d’une référence opaque. Aucun accusé local ni connexion par défaut.
- Faire admettre NAXA_COLLECT_NOTICE_HOST et NAXA_COLLECT_NOTICE_SPKI pour l’origine privée de diffusion. Les deux clés publiques SPKI DER encodées Base64 sont distinctes et indépendantes du certificat APK. Aucun secret dans l’application, le dépôt ou un argument journalisé. Vérifier la provenance et l’empreinte des deux clés hors bande, refuser toute clé malformée avant la construction officielle.

## Demande My NAXA

POST HTTPS sur /collect/v1/membership, hôte compilé et vérification TLS Android, sans redirection ni cache. Cinq lignes UTF-8 séparées par LF, sans LF final.

1. collect-membership-v1
2. cm.naxa.collect
3. REQUEST pour solliciter, STATUS pour relire
4. UUID aléatoire local de la demande
5. UUID aléatoire renouvelé à chaque échange

La référence peut être montrée au responsable. Elle ne constitue jamais une preuve d’identité. Le service doit authentifier indépendamment le demandeur et le responsable, identifier le site et le compte légitimes, dédupliquer REQUEST, limiter les essais, tracer toute décision et bloquer définitivement une référence révoquée. Aucun rôle ne se déduit du nom d’une application ou d’une référence. Avant tout usage connecté, revoir la confidentialité des identifiants retournés et restreindre le service aux clients autorisés.

Réponse 200 de longueur explicite, au plus 3 072 octets. X-Collect-Signature contient la signature SHA256withRSA du corps exact en Base64, clé RSA de 2 048 bits au minimum. Reprendre les cinq lignes à l’identique puis ajouter, après LF, PENDING ou REVOKED, ou les huit lignes APPROVED, LOGIN, 120, UUID organisation, UUID site, UUID acteur, référence projet et clé publiable. Limite aller-retour 15 secondes sur horloge monotone. La validité de 120 secondes court à partir du départ de la requête avec relecture à 45 secondes. L’affectation lie le compte, le projet, la clé publiable, l’organisation et le site à la référence. Le changement de ce périmètre nécessite une nouvelle demande. Aucune URL fournie par l’utilisateur. La configuration active reste en mémoire. Une relance exige une vérification fraîche. La suppression locale ne retire pas une demande distante.

Après approbation, seule la connexion au site attribué est ouverte. Ne pas créer d’espace à cette étape. My NAXA doit garantir la correspondance organisation/site/projet. L’identité authentifiée, les facteurs, les sites autorisés, la validité de l’accès et les droits effectifs restent sous contrôle du serveur institutionnel. Un retrait doit aussi invalider les autorisations serveur et les jetons, sans attendre la relecture mobile. Ne pas raccorder les 11 contrats absents, ni activer 044–046 avant revue. Aucun usage de collect_lab_finance en production.

## Canal d’annonces privé

La signature garantit l’origine du contenu, elle ne restreint pas le téléchargement. Proposer une origine HTTPS sur réseau privé à accès individuel déjà autorisé, y compris pour le binaire, sans redirection ni URL publique. Vérifier le refus depuis l’extérieur et après retrait d’accès. En l’absence de cette frontière d’accès, laisser le canal désactivé. Ne jamais intégrer de jeton GitHub ni de clé de service dans l’APK.

- GET /collect/v1/notice?challenge=UUID. Reprendre exactement le format collect-release-v1 de ReleaseChannel.kt, 18 lignes, challenge frais, réponse sous 30 secondes monotones, longueur connue au plus 16 384 octets, corps signé sous X-Collect-Signature. Uniquement un paquet commercial effectivement publié et approuvé. Ne pas signer la revue.
- GET /collect/v1/{versionCode}.apk sur la même origine, prise en charge de Range et Content-Range cohérents. Exiger taille et SHA-256 exacts, package cm.naxa.collect, version attendue et certificat historique. L’installation conserve le consentement Android. Prévoir retrait sur serveur, conservation de la dernière version saine et correctif de code supérieur. Aucune désinstallation ou baisse de version automatique.
- Avant admission, vérifier la restriction d’accès aux deux routes, la correspondance clé/hôte, la signature et l’expiration de réponse, puis le téléchargement et l’installation de la version autorisée uniquement. Le banc du code 31 ne démontre pas l’existence de ce réseau privé.

## Décision d’admission

Le pilote affecte un créneau Jobly et le mainteneur examine uniquement le profil Collect et sa provenance, historiquement 2825ba42. Conserver tous les autres produits et les protections. Après revue des paramètres et du contrat My NAXA, reconstruire depuis la source retenue puis vérifier le manifeste, les paramètres publics admis et l’absence des fixtures. Faire signer uniquement par la chaîne historique. Comparer le certificat au repère COLLECT_SIGNER, vérifier apksigner, taille et SHA-256 après archivage privé. Éprouver installation neuve et mise à niveau sans désinstallation en conservant les données synthétiques, retrait d’accès, perte réseau, restauration et annonces sur le paquet final. Garder la diffusion fermée jusqu’au verdict du pilote. En cas de rejet, conserver le code 33 et son dossier intacts, ne pas publier la branche de travail.
