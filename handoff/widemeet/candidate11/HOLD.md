# WideMeet · Qualification ciblée 0.1.10 code 11

## 29 décembre 2026 UTC · WideMeet 0.1.10 code 11 · HOLD

**Candidat gelé sur [`0eec0d5f7708018e6dae69442320ff35ea60e093`](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/0eec0d5f7708018e6dae69442320ff35ea60e093)**, branche `qa/widemeet-interactions-22ae4b2d`. Le code 11 succède au [code 10](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/22ae4b2d56df623647657f45f5a7777a1bf7b652) après correction des retours, de la lecture des fils et des contrôles de service. Sur le SHA gelé, [Jobly 52492381137](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52492381137/job/162393494082) a réussi 3/3 tests API 35 et l’ouverture à froid depuis une notification locale. [Jobly 52492928759](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52492928759/job/162395353522) a réussi 2/2 sur API 35 et 4/4 sur API 26. Ce sont neuf exécutions instrumentées ciblées et un contrôle de démarrage distinct. Les preuves précédentes restent rattachées à leurs SHA.

## Révisions et résultats

Le changement des sources justifie le passage à 0.1.10 code 11. La branche part de la continuité `ce398e18e65cf3b7ff0feeaffce50bb9f00c4ba3`. Neuf fichiers Kotlin et le numéro de version Gradle diffèrent. Les 141 entrées de provenance sont comparées à Audrey. Le code de recette et la préparation de notification en processus séparé sont limités au banc et conservés à part. Aucun modèle, média personnel, secret de signature ou compte fournisseur ne fait partie des essais.

| Source | Preuve | Résultat et interprétation |
|---|---|---|
| 22ae4b2d | [Jobly 52489084732](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52489084732/job/162382397793) | 1/3. Préparation de l’avis et refus synthétiques réussis, pertes de focus et de position reproduites. Le pilote n’a pas retrouvé la cible après la fin de l’instrumentation. Le démarrage n’est pas validé par cet essai. |
| fbfe47eb | [Jobly 52490513069](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52490513069/job/162387194244) | 11/13. Retour à la même ligne, focus du contact, aide FR/EN, cinq contrôles média et voix, commutateur, maintien et répartition. Le guide n’avait pas de distance à faire défiler sur ce format et le balayage depuis le bord n’a pas atteint la vitesse maximale. Ce run reste en échec. |
| 0eec0d5f | [Jobly 52492381137](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52492381137/job/162393494082) | 3/3. Refus d’admission, fil privé et annonces arabes. Le volet système a montré un libellé générique unique après sortie du processus préparateur. Ouverture de l’activité et retrait de l’avis vérifiés séparément. |
| 0eec0d5f | [Jobly 52492928759](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52492928759/job/162395353522) | 2/2 sur API 35 et 4/4 sur API 26, format 960 × 1 200 et police à 200 %. Les essais de vitesse et du guide utilisent un geste intérieur et un contenu qui défile réellement. Sur API 26, maintien et commutateur aussi. |

Le second commit modifie uniquement RoomPanel et WorkspaceCenters. Les résultats de la première itération ne constituent pas une nouvelle exécution sur la seconde. Les deux variantes initiales sont conservées dans les preuves pour comparaison. La cause exacte du geste depuis le bord n’est pas attribuée au système. Le banc valide la piste utile, les actions accessibles et la liste, sans garantir un geste commençant dans la zone de retour système.

## Périmètre Android et limites des données

Référence [prompt WideMeet et addendum START-01](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/applications/WIDEMEET.md). Lecture complémentaire du [tableau des 18 scènes](./QUALIFICATION_CODE10.md). Les tests ciblent de nouvelles variantes. Le fichier Release du code 10, ses 13 résultats, les 108 vues, START-01 et le corpus de voix ne sont pas rejoués.

| Repère ou scène | Chemin vérifié et limite |
|---|---|
| 0 et 10 | Les transitions de formulaire et le clavier déjà qualifiés sont conservés. L’aide à la traduction ajoute une entrée par le menu public, changement de langue en connexion puis annulation. |
| 1, 14 et 16 | Création et pass conservés sur le code 10. Le nouveau banc média couvre collaborateur, gestionnaire, promoteur et propriétaire individuel. Une identité étrangère est refusée. Aucun scrutin, pass ni compte réel. |
| 2 et M02 | Sur MediaSwitch, refus pendant l’attente, confirmation, changement de direction et révocation. Assertions sur l’état, le rôle de commutateur et la cible de 48 dp. Les annonces arabes « reconnexion », « connecté » et « connexion terminée » utilisent la zone d’annonce polie. Ces assertions de sémantique ne mesurent ni la courbe de la pastille ni l’audition. La simultanéité témoin système et piste reçue demeure distincte. |
| 3 et M05 | Le défaut initial est reproduit dans la liste de contacts. Le retour replace le focus de saisie sur le même identifiant, après relecture, si le contact est toujours présent. Le repère reste limité au composant de la session. |
| 4 | Le refus de favori reste documenté dans la recette précédente. Aucun essai de publication ni droit supplémentaire. Le retour à un article n’est pas déduit du retour à un contact. |
| 5 et 13 | L’affichage du bilan utilise exclusivement les valeurs déjà disponibles. Voir D01, D02, D09 et D10. |
| 6 et 11 | Un visiteur passe de l’aide FR à la connexion EN, revient à la même rubrique et au même contrôle, puis retrouve le texte FR et le focus. Aucun droit de traduction ni de lecture acquis par cette manœuvre. La protection contre les sous-titres incertains est testée séparément. |
| 7 | L’annulation du transfert et l’absence d’écriture sont acquises. Un transfert atomique ne justifie pas un pourcentage. |
| 8 | La conservation du brouillon, de la pièce jointe et du curseur reste rattachée au code 10. |
| 9 et 15 | Le vrai service reçoit un RemoteMessage de laboratoire. Rejets pour autre application, identifiant mal formé et date future. Après dépôt local, les processus de préparation et d’application sont absents. Le système conserve l’avis jusqu’au geste. Un geste sur l’unique libellé générique ouvre MainActivity dans un nouveau processus, puis l’avis disparaît. Aucune donnée métier en charge utile d’ouverture, aucune session automatique. L’amorce réside dans src/debug sur le banc, hors des 141 fichiers du candidat. Aucun accès à une activité protégée pour capturer son contenu. Le test ne couvre pas le verrouillage matériel ni une réception du réseau Firebase. |
| 12 et M04 | Sur 55 réunions, retour à la ligne 37 avec la même coordonnée verticale à un pixel près et une seule lecture de liste. Cette assertion porte sur une liste inchangée et le Retour validé. |
| 17 | Une demande retenue puis refusée n’ouvre pas les commandes de participation. Le motif est exposé à l’accessibilité. La fermeture sur réponse périmée est acquise sur le code 10. |
| M08 | Le maintien sur la réinitialisation locale ouvre la revue vers 1,4 s. Relâcher à 700 ms l’annule. Aucun effet à 1 150 ms, une ouverture à 1 550 ms sans doublon au relâchement, et ouverture distincte par l’action accessible. Le dialogue de confirmation est toujours requis avant l’envoi. |
| M10 | Les quatre vitesses autorisées restent 0,75×, 1×, 1,25× et 1,5×. Le curseur discret et le menu modifient la même préférence locale. L’inclinaison de la poignée est bornée à 25 degrés et neutralisée en mouvement réduit. Le geste RTL de 94 % à 6 % de la largeur, le réglage accessible, le choix à 1,25×, le retour de focus et la désactivation sont vérifiés sur les deux API. |

## Motifs de données

| Motif | Application |
|---|---|
| D01 et D02 | Valeurs tabulaires et jauges existantes, affichage sans ratio lorsque le dénominateur est absent. Pas de répétition du test de variation du numérateur. |
| D03 | Le fournisseur de fichier remet un bloc vérifié. Aucune progression en octets reçus avant la remise, donc attente indéterminée. |
| D04 et D05 | Aucun seuil gradué ou niveau de remplissage continu dans ces données. Les charges, coûts et permissions restent explicites. |
| D06 | Cinq étapes réelles du guide, aucune étape fictive. Le défilement est mémorisé séparément pendant la visite pour chaque page. Après geste avant puis inverse, la première position est restituée à un pixel près, la deuxième démarre à zéro. |
| D07 et D08 | Aucune suite homogène de valeurs successives dans la réponse de bilan. Pas de courbe extrapolée à partir d’un total. |
| D09 | Deux organisateurs à 2/5 et 3/5 sur une même population, proportions sémantiques de 0,4 et 0,6 vérifiées. |
| D10 | Nouvelle barre empilée du bilan. Ordre fixe, libellés et dénombrements exacts. Jeu 1, 2, 0, 1, 1 sur 5. Aucune barre en cas de valeur manquante, négative, de somme incohérente ou de total nul. Les barres par organisateur restent accessibles. |
| D11 et D12 | Même partition de statuts que D10. Une seconde répartition radiale répéterait les cinq valeurs. Aucun taux cible distinct. |
| D13 | L’agenda filtré n’établit pas la complétude des jours absents. Aucun jour vide n’est transformé en zéro d’activité. |
| D14 | Le motif de refus d’admission est annoncé après réponse. Aucune étape favorable prédite pendant l’attente. |
| D15 | Dans le fil privé, la réponse est contrôlée à la lecture et à l’actualisation. L’auteur doit appartenir à la paire. Si le destinataire est fourni, il doit être l’autre membre. Rejet des identifiants vides ou dupliqués. L’accent de 260 ms s’applique aux nouveaux messages datés plus récents sur la page courante. Le banc contrôle l’ordre d’arrivée, la position à un pixel près et le retrait d’une réponse adressée à un tiers. Pas de mesure de cadence. |
| D16 | L’envoi incertain et la reprise du compteur restent documentés sur le code 10. Le refus et l’acquittement du commutateur sont éprouvés séparément. |
| D17 et D18 | Aucun itinéraire, carte ou flux de positions dans ce périmètre. Aucune localisation collectée. |

Les limites de mise en mouvement et les possibilités d’observation varient selon l’écran. Le tableau ne certifie pas un rendu à 60 Hz, une revue humaine de toutes les animations ni une exécution intégrale des 18 scènes sur le dernier SHA.

## Échanges média et voix

Les fonctions natives utilisées pour la connexion et pour la lecture des sous-titres reçoivent des réponses injectées dans le banc. Le transport et la synthèse sont coupés à la frontière du test. Il n’y a ni émission de jeton valable, ni socket de réunion, ni appel, ni audio réel.

* Le code vérifie les droits avant et après l’obtention du droit média. Il refuse une adresse non WSS, une requête dans l’URL, un port invalide, un jeton non textuel ou contenant des espaces, une expiration non numérique ou dépassée, un retrait en cours de requête ou une contrainte de mot de passe. Les contrôles après connexion rejettent une salle, une identité ou un ensemble de pistes initiales inattendus. Reconnexion avec deux valeurs distinctes et rejet du rejeu sur quatre rôles. Les contrôles locaux n’attestent pas le service hébergé.
* La voix ne demande que les passages autorisés. La réception revérifie la session, le choix de langue et le maintien de l’écoute. Les tests contrôlent le retrait en vol, l’indisponibilité, la piste incertaine, le repli, la mauvaise langue, une valeur non textuelle et une validité épuisée. Une phrase synthétique admissible donne une clé stable. Aucun nouveau résultat d’inférence ni mesure d’intelligibilité. Le corpus précédent reste à 8 erreurs sur 138 mots. La latence du modèle Medium ne convient toujours pas au direct sur ce banc.

## Conditions d’exploitation et admission

1. **LiveKit.** Le [diagnostic hébergé](./RECETTE_WSS_RECUPERATION_20261228.md) situe le HTTP 503 observé avant la connexion au serveur média. Faire vérifier par l’exploitant les deux conditions d’ouverture média et appel direct et la disponibilité de la procédure d’admission. Un 503 ne prouve pas à lui seul quelle condition manque. Le [plan d’exploitation](./RELAIS_MEDIA_EXPLOITATION.md) décrit l’hôte permanent administré, le nom DNS et TLS, WSS sur 443, les services privés 7880 et 7881, les transports RTC, TURN, les clés concordantes et la supervision. Valider après raccordement les deux participants, l’expiration, la perte de réseau et la révocation sans réouverture des pistes.
2. **Voix.** Il faut un traitement permanent autorisé et dimensionné, des sessions synthétiques raccordées au circuit de consentement et de retrait, et une preuve de latence de fin de phrase à restitution avec purge. Le contrôle local d’un refus ne remplace pas cette étape.
3. **Firebase.** La [réception historique sur émulateur](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/51910893057) reste acquise sur sa version. Elle précède la [correction de filtrage](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52317704824). Le chemin actuel doit être vérifié de la planification à la réception du message de données avec le projet autorisé, un appareil de test inscrit, son consentement, puis retrait et changement de compte. Le démarrage depuis une notification injectée ne confirme pas cette livraison. Aucun nouveau compte ni fournisseur ne sont requis par le test local.
4. **Distribution.** Aucun nouvel APK Release, aucune signature, modification de main ou de production ni essai Honor. Le code 7 reste le dernier paquet officiel signé. Après admission seulement, le circuit protégé devra vérifier le SHA, le certificat historique, les signatures v2/v3, l’alignement, l’installation et la conservation des données à la mise à niveau. La qualification physique est distincte.

[Branche de recette Jobly après retrait du workflow](https://github.com/kenzimayaka-glitch/NAXA/compare/0bb52733e6e89b809a72db8d026629520d067244...3f3cc4aeea6f6d47bbb8e66b7f100bb67ebd1c83) · zéro fichier de différence.
