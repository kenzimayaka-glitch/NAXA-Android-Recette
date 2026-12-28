# NAXA RH · Banc Honor BND-L21

**Préparation uniquement. Aucun créneau attribué à RH.** Le pilote central du fil Kiosko conserve la décision et le verrou. Cette branche contient une action locale sans workflow de lancement. Les contrôles préparatoires du binaire ne sont pas une recette physique.

## Paquet

Le manifeste décrit le binaire officiel Android `cm.naxa.rh` 0.9.5 (14), son origine et ses 19 fragments binaires privés à lire dans l’ordre. Le manifeste binaire de l’APK indique minSdk 26 et targetSdk 35. Les ABI ARM 32 et 64 bits sont présentes. Les empreintes APK et certificat sont également fixées dans `verify.cjs`. Aucun téléchargement, aucune dépendance npm, aucune clé de signature ou identifiant de compte. Le contrôle local de signature vérifie le signataire v2 unique, la clef publique, la signature RSA SHA-256 et le contenu signé. Android 8 utilise v2. Un profil de signature inconnu est refusé.

## Contrat du pilote

1. Relire `review.cjs`, `verify.cjs` et `action.yml` au SHA exact communiqué. Uniquement dans le dépôt privé `kenzimayaka-glitch/NAXA-Android-Recette`. Utiliser le dispositif central existant, départ manuel sur main, auteur autorisé, verrou commun de concurrence `android-physique`, sans annulation, en série sur `[self-hosted, Windows, X64, android-physique]`. Aucun push déclencheur. Le pilote décide de la fin du créneau Kiosko et de l’attribution RH avant la planification. Les contrôles du script ne remplacent pas ce verrou.
2. Le pilote récupère ce dépôt privé au SHA figé, sans sous-modules, sans LFS et sans conserver les identifiants. Reprendre le checkout approuvé `actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683` du [run de référence](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52235967421) avec chemin `rh-kit`, droits contents en lecture seule. Ne récupérer ni exécuter une référence publique ou mobile. Appeler l’action locale `./rh-kit/naxa-rh` dans le même job. Le moteur Node intégré à GitHub Actions suffit. Le seul outil hôte attendu est le client existant `%USERPROFILE%\NAXA-ADB\platform-tools\adb.exe`.
3. L’étape privée doit recevoir `RH_HOST` depuis le contexte runner.environment, `RH_PHASE` fixé par le pilote à `install` ou `observe` et `RH_SLOT` construit exclusivement dans l’étape autorisée selon `android-physique:cm.naxa.rh:<run_id>:<phase>`. Ce repère non secret associe le passage à son exécution. Ne pas donner aux entrées utilisateur le contrôle des valeurs de garde. Seule la première tentative d’un déclenchement manuel est acceptée. Le script ne crée aucun droit.
4. Le pilote s’assure que le téléphone est libre, déverrouillé par son détenteur, sur le profil principal de test, avec un seul transport USB déjà autorisé. Arrêt si une session personnelle ou une activité non enregistrée risque d’être exposée. Une session RH synthétique autorisée et isolée doit être disponible pour les étapes métier. Aucun compte, rôle, site, droit ou mandat à créer. Aucun identifiant, mot de passe, code ou OTP dans les fichiers, le terminal ou les journaux. Le détenteur effectue la connexion directement si nécessaire. Sans compte synthétique, marquer les étapes dépendantes **non exécutées**.
5. Ne conserver que les lignes structurées RH9 et la grille anonymisée. Retirer uniquement le dossier de checkout dédié à la fin selon la règle du pilote, y compris après échec. Aucun APK ni rapport brut à publier. Aucun changement de configuration du poste ou du téléphone.

## Phase install

Vérification intégrale de l’APK en mémoire avant de contacter l’appareil. Un seul appareil autorisé, modèle BND-L21, API 26, ABI ARM et utilisateur 0. Sélection explicite du transport sans afficher son identifiant. Le script examine le paquet RH uniquement.

| État initial | Comportement |
|---|---|
| Absence confirmée par les deux requêtes ciblées | Installation initiale protégée contre le remplacement avec `install -R --user 0`. Si le client ou le système refuse cette option, arrêt sans repli. |
| Version antérieure, signataire RH confirmé, processus absent | Après deuxième contrôle, `install -r --user 0` puis vérification du même UID et des octets installés. |
| Même APK exact | Aucune réinstallation. |
| Signature non reconnue, version supérieure ou différente à code égal, paquet fractionné, profil ou état ambigu | Arrêt. Aucune suppression ou rétrogradation. |

Après installation, relecture du paquet par transfert en mémoire, contrôle signature, version, SHA-256, UID si mise à niveau. En cas de délai dépassé ou d’échec ambigu, vérifier manuellement l’état RH avant tout nouveau passage autorisé. Aucun redémarrage forcé. Lancement ciblé de MainActivity, durée fournie par Android si disponible, stabilité du processus sur sept secondes, métriques graphiques du seul paquet RH. Le temps d’ouverture n’atteste pas la réussite de la connexion.

## Parcours physiques supervisés

Le pilote note pour chaque ligne le statut **observé**, **échec**, **indisponible matériel** ou **non exécuté**, avec une justification sans donnée personnelle. Une capacité déclarée par Android ne suffit pas à prouver son fonctionnement.

| ID | Manipulation limitée au téléphone réel | Preuve recevable |
|---|---|---|
| H01 · EMUI et connexion | Ouvrir la distribution, vérifier le clavier réel et l’accès au bouton avec les barres système. Si le profil de test est disponible, se connecter via l’interface, lire seulement le dossier synthétique prévu. | Résultat du lancement et de la connexion distincts, clavier sans occultation, aucune identité dans la preuve. |
| H02 · RH17 caméra | Si caméra déclarée et permission déjà autorisée, tester l’autofocus sur un QR de formation inerte en environnement isolé, sans personne ni document dans le champ. Rester en amont de tout pointage. Si lecture automatique engage une action, ne pas scanner. Si permission absente, observer l’alternative et ne rien accorder. | Mise au point, retour au formulaire et repli manuel, ou permission absente. Aucun code conservé. |
| H03 · NFC et localisation | Vérifier la disponibilité matérielle. Sur appareil équipé et NFC déjà actif, seulement un support de test inerte, sans transaction, sur une vue de diagnostic non engageante. Observer les alternatives si capteur ou permission indisponible. | Disponibilité et lecture distinguées. Aucune coordonnée, aucun identifiant de badge, aucun réglage modifié. |
| H04 · RH57 réseau et reprise | Sur la connexion existante, consulter un contenu synthétique. En cas de perte naturelle du réseau, observer la reprise et l’absence de duplication. Sans perte, indiquer non observé. Le détenteur met RH en arrière-plan puis la reprend, sans ouvrir une autre application. | État d’écran et maintien du périmètre attendus ou réauthentification sûre. Aucun basculement Wi-Fi, données ou mode avion. |
| H05 · RH58 | Vérifier exclusivement la boîte interne du compte synthétique et un élément de test préexistant. Observer le retour après veille naturelle. Un avis système n’est évalué qu’en présence du consentement antérieur et d’un avis de test attendu, sans déclencher d’envoi. | Distinguer affichage, lecture et décision. Ne rien approuver. Aucune rémunération en clair. Aucun accès au panneau global des notifications. |
| H06 · X10 expérience physique | Sur l’affichage et la langue en place, tester au doigt les cinq destinations autorisées, le défilement, le retour et la reprise. Vérifier les zones tactiles avec le clavier et les bords EMUI. Avec lecteur vocal ou mouvements réduits déjà actifs, vérifier l’ordre de lecture et les annonces. | Écrans touchés, défaut de focus ou de lisibilité signalé sans capture. Ne pas activer de service système. |
| H07 · Fluidité | Avec la phase observe autorisée, parcourir pendant 45 s les écrans synthétiques RH et effectuer une reprise normale. | Nombre de trames et de trames saccadées dans l’intervalle si mesurables. Une fenêtre sans rendu ne vaut pas succès. Un changement de PID impose une analyse, sans conclure automatiquement à un crash. |

## Phase observe et clôture

La phase observe est un passage distinct sous verrou du pilote, sans installation, lancement ni saisie. Elle requiert l’APK exact et le processus RH déjà ouvert. Les compteurs de gfxinfo ne sont jamais remis à zéro. La fenêtre commence au marqueur `window-open`. La preuve automatique ne valide aucun geste humain, consentement, livraison externe ou scénario métier. Une absence de mesure doit être consignée. Aucun logcat, capture, lecture d’écran, exploration de fichiers personnels, envoi, paiement, SMS, paie, affectation, validation, nettoyage de données, désinstallation ou modification de permission.

À remettre au pilote après passage effectif uniquement : SHA du kit, SHA du workflow contrôleur, run/job, mode d’installation, intégrité et préservation UID, temps et mesures disponibles, verdict H01 à H07 et limites. Mettre alors à jour la continuité RH. Ne jamais confondre préparation, passage technique et qualification commerciale.


## Passage au code 14

Le code 13 reste archivé. Ne planifier que le code validé par le pilote. Vérifier avec des identités synthétiques le refus de connexion suivi d’une correction sans ressaisie, le masquage à la soumission et le retour au masque. Vérifier la reprise après veille, le rendu des deux barres système, le clavier, la police agrandie et les annonces TalkBack du refus puis de l’état de visibilité. Ne saisir ni montrer de secret réel, ne déclencher aucun message de récupération. Contrôler les préférences après fermeture, puis les vues jour, semaine et mois. Si un périmètre synthétique est fourni, examiner la boîte privée en lecture seule sans envoyer d’accusé. Ne créer aucun service et ne confirmer aucune action métier. La signature Android API 26 est vérifiée hors téléphone. L’installation et la mise à jour 13 vers 14 restent à constater par le pilote.

## Services d’équipe

La recette isolée du client 14 couvre les échanges, les pièces, la délégation et les alertes. Le bouton dépend du champ team du planning authentifié. Le serveur de production ne publie pas cette capacité. Ne pas modifier de données depuis le téléphone. Le transport ERP et Jobly reste simulé. Aucune intervention sur le Honor sans le verrou du pilote et une attribution explicite.
