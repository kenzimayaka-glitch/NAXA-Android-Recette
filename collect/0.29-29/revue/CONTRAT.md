# Collect 0.29 · Contrat de remise privée en revue

Le profil joint est inactif. Aucun champ nul ne reçoit une valeur déduite du laboratoire. Le service de publication signe une réponse éphémère. La signature du paquet appartient au circuit Android historique. Il s’agit de deux autorités distinctes.

## 1. Propriétaire et périmètre

- L’entrée Android est `cm.naxa.collect`, version 0.29 code 29, minimum 26, cible 36, source `99614ecb16079b47fc9d564033d42abd9fd3e669`, arbre `cd03db6a2601a81890d66eb932949165add1992c`. Le seul fichier admissible après validation est `NAXA-Collect-0.29-29.apk`. Ce nom est réservé. Aucun paquet n’est joint.
- Le mot `commercial` identifie le canal attendu par le parseur. Le transport et la remise doivent rester privés. `ReleaseChannel.open` ne fournit aucun jeton GitHub et refuse les redirections. Une URL d’artefact GitHub privée, même accessible au mainteneur, ne suffit donc pas à assurer la mise à jour automatique. Exiger un domaine HTTPS validé et un périmètre réseau privé autorisé, accessible au terminal avec ce protocole. Tester l’interdiction hors périmètre. À défaut, laisser le service inactif et réserver la remise manuelle du futur paquet au circuit privé authentifié. Ne jamais placer de jeton dans l’APK, l’URL ou la réponse.
- Le propriétaire fournit séparément le profil organisation autorisé, le domaine sans schéma ni chemin, et la clé publique RSA du manifeste, SPKI DER en Base64. Authentifier son empreinte indépendamment. Aucun secret de signature n’est transféré. Le script partagé actuel omet les deux propriétés NOTICE. Les cinq propriétés requises figurent dans la fiche d’admission.
- Préconditions fermées à toute absence de preuve. La source et les ressources doivent être admises pour Collect seul, le digest du lot complet approuvé, la provenance et les validations du même run conservées. Les hashes des archives non signées sont interdits comme valeur de production.

## 2. Avis signé

GET `/collect/v1/notice?challenge={uuid}`, UUID canonique nouvellement tiré par le client, HTTPS sans redirection, aucune compression, Cache-Control no-store. Statut 200 et Content-Length exact entre 1 et 16 384 octets. Le lecteur exige moins de 30 secondes ou exactement 30 secondes mesurées par temps monotone. Toute réponse retirée, inconnue ou expirée retourne 404 ou 410 et ne doit jamais livrer de binaire.

En-tête `X-Collect-Signature` en Base64 classique sans retour à la ligne, 256 à 1 024 caractères. Signature SHA256withRSA avec clé RSA d’au moins 2 048 bits sur les octets exacts du corps UTF-8 sans BOM. Dix-huit lignes, séparateur LF, aucun LF final. Le JSON de revue ne doit pas être servi au lecteur Kotlin.

| Lignes | Valeurs exigées |
|---|---|
| 1–5 | collect-release-v1, cm.naxa.collect, commercial, published, UUID exact de la requête |
| 6–8 | 29, 0.29, 26. Entiers décimaux canoniques sans zéro initial |
| 9–11 | Taille réelle du paquet signé en octets entre 1 et 536870912, SHA-256 du fichier entier en hexadécimal minuscule, SHA-256 DER historique `edd24d6f2d638d471cfee2d303810985ee42581c2c7996307940a766850a1f9b` |
| 12–13 | Commit complet `99614ecb16079b47fc9d564033d42abd9fd3e669` et référence QA authentifiée de 3 à 100 caractères ASCII alphanumériques, point, tiret ou soulignement |
| 14–16 | Nombre exigé, exécuté et réussi. Trois entiers positifs égaux, rapprochés du registre approuvé sans comptabiliser les contrôles ignorés |
| 17–18 | Notes en français et anglais, non vides, au plus 1 800 unités UTF-16 chacune, sans contrôle ni caractère de formatage |

Le serveur lie une seule version au digest, au commit et au bilan QA. Le client exige des avis identiques hors challenge avant et après réception puis avant installation. Un numéro égal à la version installée n’autorise aucun remplacement. Le lecteur vérifie alors le nom, la taille et l’empreinte du paquet déjà installé. Un numéro inférieur est refusé.

## 3. Téléchargement et contrôle hors installation

GET `/collect/v1/29.apk`. Réponse 200, corps du paquet complet, Content-Length exact et aucun Content-Range. Pour une reprise depuis n octets, Range `bytes=n-`, statut 206 avec Content-Range `bytes n-(taille−1)/taille` après substitution des valeurs numériques, et Content-Length égal à taille moins n. Si le serveur répond 200, reprendre à zéro. Aucun contenu compressé. Répondre 416 à un intervalle impossible. Refuser toute reprise sur digest différent. Maintenir au moins 10 Mio de marge au-delà du téléchargement ou de la copie.

Sur le runner Jobly autorisé uniquement, avec le SHA-256 provenant du registre de signature indépendant, utiliser le fichier vérifié du kit précédent en mode signé.

```sh
python3 check_distribution.py NAXA-Collect-0.29-29.apk --expected-sha256 "$APPROVED_APK_SHA256"
```

Exiger une seule signature DER historique, signature APK v2 ou v3 vérifiée, aucune division en split, aucun débogage, paquet de test, profil fictif ou donnée confidentielle. Après archivage privé, retélécharger avec le compte habilité et vérifier à nouveau la taille, la signature et l’empreinte. Ne publier aucune URL temporaire dans les journaux.

## 4. Installation et refus

Sur émulateurs Jobly isolés, conserver séparément la preuve d’installation neuve et celle d’une mise à niveau sans désinstallation, depuis le dernier APK officiel authentifié de code inférieur. Vérifier la version, le certificat, le démarrage, les brouillons synthétiques, le cloisonnement des comptes, la langue et le thème après redémarrage. Tester les notifications refusées et acceptées sur API 33+, puis le refus et le retour du réglage d’installation de sources externes. Le transfert vers l’installateur système ne prouve pas l’installation. Exiger une relecture après relance. Aucun essai physique depuis ce dossier.

Vérifier séparément le retrait entre avis et transfert, le retrait avant installation, un faux challenge, la modification d’un seul octet, une longueur tronquée, un mauvais intervalle, un paquet signé par une autre clé et un bilan incomplet. Aucune de ces situations ne doit conduire à l’installation. Consigner uniquement les résultats, versions, tailles et empreintes. Révoquer la diffusion côté service en cas d’incident, conserver les preuves et préparer une version corrective de code supérieur. Aucune rétrogradation ni suppression des données.
