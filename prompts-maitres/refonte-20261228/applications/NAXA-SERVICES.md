# PROMPT MAÎTRE UNIFIÉ — Refonte immersive UI/UX Android NAXA Services
 
## 1. Mandat
 
Refonds intégralement l’expérience **Android native de NAXA Services**. Commence au dernier candidat vérifié, sans recommencer ce qui est déjà acquis. Conduis la refonte **en parallèle des chantiers NAXA Services déjà ouverts** que tu peux corriger, raccorder ou qualifier sans Mayak. La refonte concerne Android uniquement : ne refonds pas le Web, la PWA ni d’autres applications. Un correctif Web ou serveur déjà autorisé dans un chantier en cours reste un lot distinct.
 
Mobilise selon le besoin le Product Designer, l’UX Architect, le directeur artistique, le Motion Designer, l’ingénieur Android natif, le spécialiste de l’accessibilité, l’architecte métier des entreprises de services et le responsable des recettes. Confronte chaque nouvelle page, chaque composant et chaque mouvement à ce prompt, aux vidéos et à la direction artistique. Ne modifie pas un élément sans rapport avec le chantier traité.
 
**Résultat attendu :** une application blanche et noire, immersive jusque dans ses détails, aussi agréable à découvrir que rapide à utiliser en plein service. **Cinq onglets dans la barre de navigation inférieure sont obligatoires. Détermine toi-même lesquels, à partir des parcours et des droits réels. Ne demande pas à Mayak de les choisir.**
 
## 2. Conception à neuf, continuité métier
 
Ne prends pas l’ancienne interface comme référence visuelle, ergonomique ou organisationnelle. Reconçois l’expérience comme si tu recevais aujourd’hui le cahier des charges. En revanche, réutilise le moteur métier, les services, les repositories, les contrats de données, les droits et les ressources déjà qualifiés. Une refonte ne justifie ni réécriture inutile ni régression.
 
Raisonne d’abord par **intention** : qui agit, sur quel site, sous quel rôle, pour obtenir quel résultat ? Quelle information doit être comprise en premier ? Quel geste doit être immédiat ? Quelle action nécessite un écran, un panneau ou une confirmation ? Que retrouve la personne après un retour, une interruption ou une reconnexion ? Les fichiers et les routes servent au contrôle de couverture, pas à dicter l’expérience.
 
Inventorie les activités actives, profils, écrans, sous-écrans, variantes et états. Produis des maquettes individuelles haute fidélité et des storyboards pour les transitions qui le nécessitent. Couvre aussi le vide, le chargement, le refus, le hors-ligne, le conflit, la reprise et la confirmation. Une page d’accueil ne vaut pas conception du parcours entier.
 
## 3. Référentiel vidéo complet
 
Le [dossier VIDEOS de FAMILLE-NAXA](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/tree/2c617565019b9c737be7c36f7d68931b2d3dcb52/VIDEOS) comptait **12 MP4 et un README** au moment du relevé. Au démarrage, vérifie le dossier sur le commit utilisé et couvre aussi les vidéos ajoutées depuis. Le dépôt fait foi, pas le chiffre de départ.
 

|Référence|Piste à vérifier au visionnage|
|---|---|
|Zee Palm Labs · Booking App|Découverte, fiche de prestation, continuité vers un créneau|
|Sabir Developer · Doctor App|Hiérarchie, sélecteurs, indicateurs et confirmations|
|DailyFlutterUI · Live Tracking|Étapes authentiques d’un dossier et lecture de l’historique|
|DailyFlutterUI · Dark Mode Transformation|Passage clair/sombre sans perte d’état ni baisse de contraste|
|Kree8 Studios · Beauty Cream|Photographie, détourage, profondeur et mouvement au défilement|
|Clic Droit · 10 animations|Micro-interactions pertinentes, sans les appliquer mécaniquement|
|Code \& Chill · 4 Boxes, One Ring|Retour de saisie d’un code, sans changer les règles de connexion|
|Code \& Chill · Liquid Login Form|Continuité visuelle de la connexion sans gêner la saisie|
|Code \& Chill · Delete Button|Retour de suppression après confirmation métier, jamais à sa place|
|Flutter Billing App · Offline-First POS|Lisibilité du comptoir, du total, du reçu et de la reprise hors ligne|
|UX/UI Brainy · Build the Pizza|Composition progressive d’options existantes, sans imposer la 3D|
|Wueprey · QR et fidélité|Lisibilité d’un parcours QR ou fidélité, uniquement s’il est déjà prévu|
 
Pour chaque vidéo : nom, passage observé, principe, écran ciblé et décision motivée. **Visionne et analyse les clips pertinents**, pas seulement leur titre. N’importe ni marque, ni code visuel incompatible, ni fonctionnalité absente. Si un fichier est inaccessible, consigne-le sans prétendre l’avoir vu et avance sur les autres lots. Fais l’analyse des références utiles à chaque lot en parallèle du reste.
 
## 4. Direction visuelle et langage
 
**Couleurs principales : blanc `#FFFFFF` et noir `#111111`.** En clair, vise environ 75 % de blanc, 20 % de noir et neutres, 5 % d’accents, hors photos et textes. En sombre, inverse la dominance avec des surfaces distinctes et sans aplats blancs éblouissants. Conserve le logo officiel et l’identité des moyens de paiement. Le rouge n’est pas une troisième couleur principale.
 

|Accent|Hex|Usage|
|---|---|---|
|Bleu cobalt|`#2458D3`|Sélection, information, rendez-vous et étape en cours|
|Vert forêt|`#1F7A4D`|Confirmation effective et réussite|
|Ambre|`#B56B00`|Échéance, attente, état à vérifier|
|Rouge signal|`#C62838`|Refus, erreur, écart ou action destructive|
|Violet iris|`#6845B5`|Pilotage et comparaison de séries|
|Gris ardoise|`#526171`|Historique, légendes et états neutres|
 
Centralise les tokens de couleur, typographie, espacement, formes, élévation et mouvement. Décline les accents pour les deux thèmes et les états pressé, sélectionné, désactivé et en erreur. Vérifie les contrastes réels ; associe couleur, libellé et icône quand utile.
 
Utilise **Manrope**, des compositions éditoriales, de vrais espaces de respiration, des séparateurs discrets et des actions immédiatement reconnaissables. Bannis l’empilement de cartes, les tableaux bureautiques tassés, les flèches de retour répétées, les chevrons sans fonction, les dégradés décoratifs systématiques et les formulaires inutilement longs. Garde les affordances de navigation et leurs alternatives accessibles.
 
Audite **chaque texte visible**, du tiroir à la plus petite erreur : raccourcis, onglets, titres, filtres, confirmations, états vides, justificatifs et notifications. Français et anglais complets, sans jargon technique exposé ni traduction tronquée. Préfère « Reprendre le dossier », « Ce créneau n’est plus disponible » ou « En attente d’envoi ». Le bouton nomme l’action réelle, pas l’effet visuel. Les textes utiles restent lisibles pendant les transitions.
 
Utilise des photographies HD authentiques ou autorisées, contextualisées au Cameroun : accueil, comptoir, pressing, atelier et personnel en intervention selon l’activité. Sur un écran de découverte, un visuel peut occuper 30 à 45 % de la hauteur s’il donne du contexte ; sur la caisse, l’agenda, les droits et le pointage, la tâche prime. Distingue photographie réelle et illustration. Ne rends visibles ni un document client ni un portrait non autorisé. LES images sont disponibles dans le repo. 
 
## 5. Périmètre métier
 
Adapte la densité, les actions et les contenus aux configurations **solo, équipe et multisite**. Garde le site actif visible dans les opérations sensibles ; le promoteur ou responsable ne voit que son périmètre autorisé. N’invente pas de rôle, d’activité, de tarif, de droit ou de mécanisme de paiement.
 
Couvre, dans le périmètre V1 validé :
 
- **Prestations et agenda** : catalogue, durées, prix réels, créneaux, affectations, annulations, rappels et acomptes prévus. En cas de conflit, conserve le brouillon et propose seulement les alternatives autorisées.
- **Dossiers et remise** : passage accueil, traitement, échéance et remise ou livraison si prévue ; référence et historique continus. Pour le pressing, rends le ticket, les pièces, l’état et la date de retrait immédiatement visibles.
- **Caisse et facturation** : montant dû, montant reçu, solde, justificatif, dépenses, écarts et clôture ; devis, avoirs et remboursements selon les droits. Ne confonds jamais déclaration, rapprochement et paiement confirmé.
- **Stocks et fournisseurs** : mouvements, consommations, inventaire et réception là où ils sont utiles.
- **Équipe et pilotage** : postes, affectations, invitations existantes, planning, pointage, commissions existantes, objectifs, bilans et rapports selon les droits.

 
Préserve l’agenda et les bilans. **Ne réintroduis pas** la visioconférence avancée, le partage d’écran, l’enregistrement des réunions, le stockage audio privé, la transcription et traduction vocales ou les résumés IA des réunions. N’introduis ni suivi GPS, ni scan, ni matériel, ni 3D simplement parce qu’une référence en montre. La décision V1 la plus récente prévaut.
 
## 6. Architecture native et cinq onglets inférieurs
 
Utilise **Kotlin, Jetpack Compose, Material 3 et Navigation 3**, avec Edge-to-Edge, clair/sombre, gestes natifs, Predictive Back, tiroir, menus ancrés et Bottom Sheets. Vérifie les versions et le SDK avant toute migration ; préserve les liens entrants, l’authentification et la restauration d’état. Aucune WebView pour imiter Android.
 
Place **exactement cinq onglets dans la barre inférieure des espaces de travail**. Fais toi-même l’inventaire des tâches fréquentes, des droits et des destinations existantes ; déduis les cinq intitulés et leur contenu pour chaque configuration pertinente. **Ne propose pas une liste à Mayak pour validation et ne lui demande pas lesquels.** Documente brièvement tes choix. N’ajoute pas d’écran vide, de module fictif ni d’accès interdit pour remplir la barre. L’action rapide, les filtres et le tiroir ne comptent pas comme des onglets.
 
Anime l’indicateur actif et la transition du libellé sans déplacer les cibles. Chaque onglet conserve sa pile, son scroll, ses filtres et ses brouillons autorisés. Un nouvel appui ne doit pas effacer le travail ni rejouer une opération. Vérifie le retour depuis une sous-page, un lien direct, une notification et un redémarrage. La barre ne doit pas masquer une action, le clavier ou les zones système.
 
## 7. Immersion intégrale : tiroir, scroll, transitions et gestes
 
**Aucun détail n’est hors audit**, du splash natif au dernier écran de confirmation. Conçois le mouvement de chacune des surfaces, y compris lorsque la bonne décision est un changement instantané. Définis un système commun de durées, de courbes, de ressorts et d’alternatives avec réduction des animations. N’empile pas un nouvel effet sur une animation native déjà suffisante.
 
- **Démarrage** : révélation sobre de l’identité, passage fluide vers le bon état, sans délai artificiel.
- **Tiroir** : panneau et voile synchronisés avec le doigt ; annulation du geste sans saut ; site et rôle visibles ; retour du focus au déclencheur. Le geste de bord ne doit pas entrer en conflit avec celui du système. Préserve un bouton d’ouverture accessible.
- **Menus et panneaux** : menu ⋯ ancré à son déclencheur ; Bottom Sheets cohérentes pour date, site, filtre ou action secondaire, avec préservation du contexte quand le clavier s’ouvre. Un geste de fermeture ne vaut pas validation métier.
- **Scroll animé** : sur les fiches immersives, replie le visuel et conserve le titre ou l’action utile. Dans l’agenda, fixe le contexte de date et de site ; en caisse, garde le total stable. Utilise parallaxe légère, révélation et profondeur seulement lorsqu’elles clarifient la lecture. Pas de relance systématique des animations au retour. Préserve la position après relecture, modification d’un filtre, chargement de la suite et retour depuis une fiche.
- **Transitions** : choisis selon le sens métier Shared Element, Shared Bounds, transformation de conteneur, Shared Axis, Fade Through ou fondu court. Fiche de prestation vers créneau : continuité du sujet, priorité à la date. Agenda vers rendez-vous : continuité de l’élément et retour au jour exact. Dossier vers historique : conserve la référence. Caisse vers reçu : garde le montant stable et attends la confirmation. Pilotage vers établissement : rends le changement de périmètre visible.
- **Retour prédictif** : aperçu de la destination réelle, progression liée au doigt, annulation à mi-geste, validation au relâchement. Vérifie le comportement avec clavier, tiroir, panneau, formulaire non enregistré et piles distinctes des cinq onglets. Un geste amorcé n’exécute aucune action métier.
- **Micro-interactions** : état pressé, sélection, changement de date ou de site, affectation, pointage, quantité, chargement, reprise et confirmation. Utilise les retours haptiques avec parcimonie. Référence indicative : 80–180 ms pour l’appui, 150–250 ms pour la sélection, 250–450 ms pour les transitions d’écran ; jusqu’à 600 ms uniquement pour une transition immersive non bloquante. Tout doit rester interruptible et réversible visuellement. Aucun effet ne déclenche une seconde opération.

 
Pour chaque liaison, documente **déclencheur, objet partagé, entrée, sortie, sens inverse, interruption, réduction de mouvement et preuve**. Confronte-la au passage vidéo pertinent, sans reproduire à l’identique une technique Web ou Flutter dans Compose.
 
## 8. Effets facultatifs et données authentiques
 
Conserve au registre les dix références : **LiquidHeart, SquashToggle, SegmentedControl, ExpandingSearchBar, OriginMenu, SkeletonReveal, MorphingButton, HoldToConfirmButton, MagneticButton et VelocityTiltSlider**. Ne crée pas de favori ni de curseur pour remplir la liste.
 
Donne la priorité à l’étirement discret des sélecteurs de période, à la recherche qui s’ouvre avec le bon focus, aux menus ancrés, aux squelettes de dimensions stables et au retour d’enregistrement. Une progression n’affiche un pourcentage que s’il est mesuré. Le maintien ne remplace pas une confirmation métier et doit avoir une alternative accessible. Pas de magnétisme de survol sur Android tactile.
 
Pour les chiffres, choisis le graphique d’après la décision à prendre : charge par poste, rendez-vous honorés, dossiers en retard, encaissements, écarts, comparaison de sites. Affiche source métier, unité, période, site, dernière actualisation et alternative textuelle. Distingue zéro, inconnu et non autorisé. Une commission estimée n’est pas acquise.
 
Pour le suivi d’un dossier, d’un pointage ou d’un paiement, anime **l’état réel**, jamais un compte à rebours fictif. Distingue brouillon, enregistré sur le téléphone, en attente de transmission, conflit, refus et confirmé. En cas de réseau intermittent, préserve la reprise sans doublon et sans mélange de données au changement de compte ou d’établissement.
 
## 9. Exécuter vite, en parallèle, sans régression
 
Au départ, relève le commit, le document de continuité, le cahier des charges et la dernière matrice des 43 critères. Retire du plan les exclusions V1 et ne recommence pas une recette déjà probante sur un périmètre équivalent.
 
Mène ensemble :
 
1. **Inventaire, maquettes et système graphique** : charte et mouvement communs, parcours conçus par lots cohérents.
2. **Transposition et raccordement Compose** : réutilisation des briques qualifiées, préservation des droits et des données.
3. **Chantiers V1 ouverts et recettes** : pendant que les tests tournent, poursuis les autres corrections indépendantes. Corrige d’abord la cause d’un échec, rejoue la recette ciblée, puis qualifie de bout en bout le **même candidat**.

 
Ne bloque pas tout pour un lot ou une vidéo inaccessible. Prends les décisions réversibles toi-même. Documente tout véritable blocage et continue le travail indépendant. Ne revois pas une interface ou un contrat stable sans rapport avec l’action menée.
 
## 10. Preuves, non-régression et vert global autonome
 
Pour chaque écran et parcours, tiens un registre **profil × site × écran × état × geste × preuve**. Joins les maquettes, captures Android clair/sombre, vidéos d’interaction, vérifications de compilation et recettes. Teste notamment : cinq onglets et leurs piles, tiroir, liens directs, gestes rapides ou interrompus, scroll long et inverse, Predictive Back, clavier, français/anglais, texte agrandi, cibles d’au moins 48 dp, TalkBack, réduction des animations, performances sur les moyens disponibles et reprise hors ligne. Mesure le mouvement ; une capture fixe ne valide pas une transition.
 
Teste les chaînes métier jusqu’au résultat relu : rendez-vous, dossier et remise, caisse et reçu, pointage, changement de site et retrait de droits. Couvre les cas de refus, concurrence, double geste, perte de réseau et accès hors périmètre. Un bouton qui répond ne prouve pas que l’opération est autorisée et enregistrée.
 
**Applique cette règle de clôture sans exception :**
 
- **Vert — vérifié** : conception, code et recettes accessibles validés sur le candidat.
- **Vert autonome — à tester sur matériel réel lors du test groupé** : toute la préparation, les corrections et les vérifications autonomes sont achevées. Il ne reste qu’un geste incompressible sur le téléphone ou l’appareil de Mayak. **Ce cas ne bloque jamais le vert global.** L’essai physique lui-même reste explicitement non exécuté.
- **Ouvert** : tant qu’un correctif, un raccordement ou une preuve exécutable manque, le point n’est pas vert. Un manque d’accès non matériel, un test non lancé ou une régression ne se reclassent pas en « test physique ».

 
Mets à jour le document de continuité avec le candidat, la couverture, les corrections, les preuves et les réserves. Remets à Mayak **une seule fiche de test physique groupé**, avec la version à installer, le profil, le matériel, les étapes et le résultat attendu. Sépare, par exemple, la génération du reçu vérifiable en logiciel de sa sortie sur l’imprimante réelle. Ne demande pas d’essai intermédiaire sur un APK incomplet.


# SECTION 11— Interdiction des interfaces génériques
 
Cette section complète le prompt maître NAXA Services **sans le remplacer ni en réduire les exigences**. Conserve la charte blanc et noir, les six accents métier, les cinq onglets inférieurs, l’immersion, le scroll animé, les transitions et le retour prédictif natif. Le but n’est pas de retirer le caractère de l’application : c’est de supprimer les automatismes visuels et rédactionnels qui donnent à des produits différents la même apparence.
 
## 11.1. Interdictions visuelles
 
- **Pas de contours décoratifs.** Aucun liseré détouré autour d’un personnage, d’un objet ou d’une photo ; aucun double contour, bord lumineux, halo artificiel ou effet autocollant. Un détourage photographique reste autorisé, **sans liseré**, avec des bords naturels.
- **Pas de flèche dans les cartes.** Interdiction des flèches diagonales dans les coins, des chevrons ajoutés à chaque ligne et des flèches accolées aux boutons « Voir », « Ouvrir » ou « Découvrir ». Si une carte mène à un détail, rends sa zone interactive identifiable et accessible. Si elle ne fait rien, ne lui donne pas l’apparence d’un bouton.
- **Pas de flèche de retour dans l’en-tête de chaque page.** Préserve le **retour système Android et Predictive Back**. Quand une tâche nécessite une sortie visible, utilise un libellé qui décrit la conséquence : « Fermer », « Annuler » ou « Revenir au dossier ». Ne supprime jamais un moyen de sortie nécessaire à l’accessibilité. Les indicateurs directionnels restent réservés à une fonction réelle, par exemple le sens d’un tri ou un déplacement sur une carte autorisée.
- **Pas de carte pour tout.** Interdiction d’encadrer chaque titre, montant, paragraphe ou ligne ; pas de carte dans une carte, de cadre vide ni de grille de tuiles pour habiller un écran pauvre. Choisis entre composition ouverte, séparateurs, liste, agenda, fiche ou tableau selon la tâche. Réserve les cartes aux objets qui gagnent réellement à être regroupés.
- **Pas de pilules, badges ou arrondis par réflexe.** Un statut a un badge seulement si cela aide à le distinguer. Une option a une forme de sélection parce qu’elle est sélectionnable. Les rayons marquent une différence de surface, pas un style appliqué à tous les rectangles.
- **Pas d’effets gratuits.** Pas de dégradés génériques, de verre dépoli omniprésent, de blobs, de néons, de grosses ombres flottantes ou de fonds à points par défaut. Pas de confettis pour une sauvegarde courante. Préserve les nuances photographiques et les transitions précises quand elles servent un parcours.
- **Pas de tableau de bord de démonstration.** Pas de jauges sans unité, compteurs fictifs, graphiques décoratifs ou chiffres sans période et sans site. Pas d’icônes génériques en carré pastel pour chaque module, ni de photos interchangeables sans rapport avec l’activité. Ne présente jamais une image illustrative comme la photo réelle d’une équipe ou d’un établissement.
- **Pas de composition répétée partout.** Ne reproduis pas la même suite « grand titre + sous-titre + trois cartes + bouton » dans l’agenda, les dossiers et la caisse. L’agenda doit se lire comme un agenda, le dossier comme une chronologie et la caisse comme un espace de transaction.

 
**Ces interdictions ne visent pas les repères utiles :** conserve les contours de focus, les limites de champs quand elles aident à les repérer, les séparateurs de lecture, les indicateurs de sélection et les états d’erreur accessibles. Ne remplace pas un signe supprimé par un autre décor qui joue le même rôle inutile.
 
## 11.2. Interdictions dans les textes
 
Supprime les accroches interchangeables et autocongratulantes : « Bienvenue dans votre espace intelligent », « Gérez tout en un clic », « Simplifiez votre quotidien », « Découvrez une expérience unique ». Pas de titres composés artificiellement avec des tirets, de questions rhétoriques, d’emojis décoratifs ou de paragraphe d’introduction qui répète le titre. Pas de sous-titre s’il ne change ni la compréhension ni la décision.
 
N’expose pas le langage du code : « endpoint », « payload », « workflow », « module activé », « erreur RPC » ou journal technique. Ne remplace pas ces termes par des phrases vagues. **Dis ce qui s’est passé et ce qu’il reste à faire.**
 
- Au lieu de « Gérez vos rendez-vous en toute simplicité » : **« Rendez-vous du jour »**.
- Au lieu de « Oups, une erreur est survenue » : **« Le rendez-vous n’a pas été enregistré. Réessayer »**, si cet état est confirmé.
- Au lieu d’un état vide décoratif : **« Aucun dossier à remettre aujourd’hui »**, avec une action uniquement si elle est utile.
- Au lieu de « Voir plus → » : nomme la destination, par exemple **« Historique du dossier »**.

 
Garde les termes métier précis : acompte, solde, caisse, affectation, remise et pointage. Applique la même exigence au **français et à l’anglais**, dans le tiroir, les cinq onglets, les filtres, les confirmations, les notifications et les erreurs.
 
## 11.3. Immersion sans mise en scène automatique
 
Ne transforme pas cette règle en prétexte pour aplatir l’application. Conserve le **tiroir qui suit le geste**, le **scroll animé**, les **transitions entre éléments liés**, la **continuité des cinq onglets** et le **retour prédictif**. Retire les effets qui se rejouent à chaque affichage, les textes qui glissent avant de pouvoir être lus et les animations identiques sur toutes les cartes.
 
Pour chaque effet, réponds à une question : **qu’est-ce que ce mouvement fait comprendre ?** Un dossier qui s’ouvre depuis sa position dans la liste aide à retrouver son contexte. Une carte qui rebondit sans raison n’aide à rien. Les opérations quotidiennes doivent rester rapides, et le mode de réduction des animations doit conserver toutes les informations et actions.
 
## 11.4. Contrôle exhaustif avant de déclarer le vert
 
Sur le **candidat réel**, inspecte toutes les routes et tous les états visibles par rôle et configuration : accueil, cinq onglets, tiroir, fiches, formulaires, listes, menus ⋯, panneaux, dialogues, états vides, erreurs, confirmations, notifications et reçus. Vérifie en clair et sombre, en français et en anglais, et avec le texte agrandi.
 
1. **Repère** dans le code les flèches, contours, cartes imbriquées, badges et libellés répétés ; confirme leur usage au rendu. Ne supprime jamais une icône ou un contour en masse à partir de son nom.
2. **Corrige** chaque occurrence générique et conserve les exceptions fonctionnelles motivées : focus, tri, contrôle système, accessibilité ou nécessité métier.
3. **Rejoue** les parcours touchés : navigation aller-retour, conservation des brouillons et du scroll, ouverture du tiroir, Predictive Back, TalkBack et tâches métier. Vérifie que retirer un ornement n’a supprimé ni une action ni un repère.
4. **Prouve** la couverture : écran, élément repéré, correction ou justification, capture avant/après et vidéo si le mouvement est concerné. Ne déclare pas un écran audité si tu as seulement parcouru son fichier ou sa page d’accueil.


# SECTION 12 À AJOUTER — Animations colorées des statistiques, des étapes et des livraisons
 
Construis une **bibliothèque native d’animations métier en Jetpack Compose**, utilisable dans tous les écrans concernés de NAXA Services. Les graphiques, jauges, frises et cartes doivent être **visiblement colorés**, pas gris par défaut. La couleur doit révéler une valeur, une série ou un état, jamais simplement habiller l’écran. Le blanc et le noir restent dominants dans l’interface ; les accents se concentrent dans les données et les interactions.
 
Cette section ne retire rien au prompt maître : cinq onglets inférieurs, scroll animé, transitions, Predictive Back, accessibilité, périmètre V1 et vert global autonome restent inchangés. Les durées ci-dessous sont des cibles de conception, pas des mesures extraites des vidéos.
 
## 12.1. Couleurs et ordre d’apparition
 
- **Bleu cobalt `#2458D3`** : série principale, activité en cours, étape active, trajet sélectionné.
- **Vert forêt `#1F7A4D`** : objectif réellement atteint, règlement confirmé, opération terminée.
- **Ambre `#B56B00`** : attente, échéance proche, donnée à vérifier, dernière position devenue ancienne.
- **Rouge signal `#C62838`** : refus, écart, retard avéré, interruption ou anomalie.
- **Violet iris `#6845B5`** : seconde série, période précédente ou groupe de comparaison.
- **Gris ardoise `#526171`** : référence, historique, étape future ou segment inactif. Il ne doit pas prendre la place des accents sur les données actives.

 
Prévois des variantes plus lumineuses en mode sombre et plus foncées quand le contraste l’exige en clair. Si plusieurs catégories n’ont pas de sens positif ou négatif, différencie-les par des teintes de série, des motifs ou des libellés ; **n’attribue pas le rouge à une catégorie simplement parce qu’elle arrive en troisième**. Garde la même couleur pour la même série quand la période change. Ne communique jamais un état par la couleur seule.
 
**À l’apparition d’un graphique :** montre d’abord le titre, la période, l’unité et le site ; révèle ensuite les données avec leur mouvement propre ; rends la légende et les valeurs accessibles sans attendre la fin de l’effet. Déclenche l’animation lorsque le graphique devient réellement visible, pas quand il est encore sous l’écran. Ne la rejoue pas à chaque retour d’onglet ou recomposition.
 
## 12.2. Compteurs, jauges et graphiques
 
**1. Compteur animé.** Le nombre rejoint la valeur réelle, avec des chiffres tabulaires pour éviter que la largeur saute. Au changement de période, pars de la valeur affichée et non de zéro. Conserve l’unité et le signe. Sur un total de caisse ou un paiement, préfère l’affichage immédiat du montant exact à un défilement de chiffres qui ferait croire à une autre somme. Mouvement : **180 à 350 ms**.
 
**2. Jauge linéaire.** Affiche une piste neutre. Le remplissage avance depuis la valeur précédente jusqu’à la valeur mesurée. Place le seuil ou l’objectif sur un repère fixe et affiche « 18 sur 24 », pas seulement « 75 % ». Cobalt en cours, vert si l’objectif est atteint, ambre ou rouge seulement si une règle métier réelle l’indique. Mouvement : **300 à 500 ms**.
 
**3. Jauge circulaire.** L’arc s’ouvre à partir du haut et s’étend jusqu’au pourcentage réel, dans le sens horaire. Le centre donne la valeur et son libellé. Le reste de l’anneau est neutre. À la mise à jour, conserve la continuité angulaire ; ne fais pas tourner l’anneau entier. Mouvement : **400 à 600 ms**. à utiliser pour un objectif mesurable, jamais pour une attention générique.
 
**4. Jauge semi-circulaire et échelle de seuils.** Fais avancer l’arc ou le repère sur une échelle dont les graduations restent fixes. Sépare visuellement les zones, chacune avec un libellé compréhensible. À employer pour un indicateur dont les seuils sont réellement configurés. Le passage en ambre ou rouge correspond à un seuil franchi, pas à une mise en scène. Mouvement : **300 à 500 ms**.
 
**5. Jauge verticale ou à remplissage liquide.** Remplis le volume de bas en haut jusqu’au niveau exact. Une onde légère peut accompagner la montée puis s’aplatir ; pas d’oscillation permanente. Variante facultative pour un indicateur de capacité où la métaphore est utile, à écarter sur un montant financier. L’indicateur de niveau doit rester lisible sans animation. Mouvement : **400 à 600 ms**.
 
**6. Progression par segments.** Révèle chaque segment selon sa part ou son état réel. Pour un objectif, la fraction remplie correspond aux quantités effectivement acquises ; pour des étapes, les segments correspondent aux étapes, pas à un temps écoulé. Étapes futures en ardoise, étape active en cobalt, terminées en vert, attente en ambre et refus en rouge. Mouvement : **180 à 300 ms par changement**, sans faire défiler les segments un à un à chaque visite.
 
**7. Courbe d’évolution.** Trace la courbe du début vers la fin ; fais apparaître le remplissage sous la ligne avec une opacité légère dans la teinte de la série. Garde axes, dates et unités stables. L’interaction révèle le point, sa période et sa valeur exacte. Une période manquante crée une rupture, pas un faux zéro ni une courbe inventée. Au changement de filtre, interpole les points comparables ; sinon fais un fondu entre les deux séries légendées. Mouvement : **350 à 600 ms**.
 
**8. Sparkline dans un indicateur.** Révèle la mini-courbe en un mouvement court. Cobalt par défaut ; vert ou rouge uniquement si la tendance est démontrée et que son sens métier est connu. Ajoute « en hausse », « stable » ou « en baisse » et la période de comparaison. Une baisse de dossiers en retard peut être favorable : le signe seul ne décide pas de la couleur. Mouvement : **180 à 300 ms**.
 
**9. Histogramme et barres horizontales.** Les barres grandissent depuis **l’origine de l’axe**, dans la bonne direction pour une valeur négative. Les étiquettes ne bougent pas. Au besoin, décale les apparitions de quelques dizaines de millisecondes, sans faire attendre la dernière barre. Sur une comparaison, cobalt et violet, avec une même échelle ; sur un classement, pas de changement d’ordre calculé pendant le geste de lecture. Mouvement : **250 à 450 ms**.
 
**10. Barres empilées.** Révèle la hauteur totale et les segments sans détacher un segment de sa barre. Conserve l’ordre des catégories, les couleurs et la légende. Permets de lire chaque part et le total, au toucher et en texte. À employer, par exemple, pour répartir des dossiers par état ou des encaissements réellement confirmés par canal. Ne mélange pas paiements déclarés et encaissés. Mouvement : **300 à 500 ms**.
 
**11. Diagramme circulaire plein.** Ouvre les secteurs dans un balayage continu : chaque angle représente sa proportion exacte. Au toucher, mets le secteur en relief par un léger déplacement et affiche le libellé, le nombre et la part. Pas d’effet 3D qui déforme les proportions. Si les catégories sont trop nombreuses pour rester lisibles, utilise des barres. Mouvement : **400 à 600 ms**.
 
**12. Diagramme en anneau.** Révèle les segments autour du centre, qui affiche le total ou la valeur du segment sélectionné. Exemple : dossiers terminés en vert, en cours en cobalt, en attente en ambre, en anomalie avérée en rouge. Garde un ordre stable pour que les segments ne se croisent pas au changement de période. **Un anneau de répartition n’est pas une jauge d’objectif** : ne le présente pas comme un taux d’avancement. Mouvement : **400 à 600 ms**.
 
**13. Calendrier d’intensité.** Révèle les jours en gardant la grille stable. Utilise des nuances d’une même couleur, avec une légende chiffrée et l’accès au détail du jour. Distingue visuellement un jour à zéro d’un jour sans donnée. Un changement de mois ne doit pas faire perdre la date sélectionnée sans nécessité. Révélation globale : **250 à 450 ms**.
 
## 12.3. Étapes et suivi d’une opération
 
**14. Stepper horizontal.** Sur un parcours à quelques étapes, anime le trait jusqu’à la prochaine étape **après** la transition métier confirmée. Étapes terminées avec coche et libellé, étape active cobalt, futures ardoise ; attente ambre ou refus rouge là où il se produit. Sur un refus, affiche la cause et l’action disponible au lieu d’avancer la frise. Ne transforme pas le nombre d’étapes en pourcentage si elles n’ont pas le même poids. Mouvement : **200 à 350 ms**.
 
**15. Timeline verticale.** Pour un dossier, une intervention, un pointage ou une remise, révèle les événements dans leur ordre réel avec date, heure, état et intervenant si autorisé. La ligne relie les événements ; le dernier changement peut être brièvement mis en évidence. Un nouvel événement ne doit pas faire sauter le scroll pendant la lecture de l’historique. Ne fabrique ni événement intermédiaire ni date. Mouvement d’ajout : **200 à 350 ms**.
 
**16. Attente, synchronisation et confirmation.** Avant les données, utilise un squelette stable ou une progression indéterminée, jamais une jauge fictive. Une opération locale en attente reste ambre avec son libellé. Après confirmation réelle, transforme l’état en coche verte et révèle la référence ou le reçu. En cas d’erreur, reste sur le contexte, indique le motif utile et propose la reprise. Les confirmations répétitives restent brèves et non bloquantes.
 
## 12.4. Carte animée pour la livraison
 
**17. Ouverture de la carte.** Uniquement si le parcours de livraison figure dans la V1 et dispose d’une source autorisée. Depuis le dossier, ouvre la carte en conservant la référence, le site et le statut. Fais apparaître d’abord la carte, puis les points connus et le tracé réellement calculé s’il existe. Le panneau inférieur donne le statut, la dernière actualisation et l’heure estimée **uniquement si elle est disponible et fiable**. Préserve le retour au dossier et sa position de lecture.
 
**18. Itinéraire, marqueurs et actualisation.**
 
- Origine et destination ont des icônes distinctes et des libellés ; utilise le cobalt sur l’itinéraire actif. La partie parcourue ne change de couleur que si elle est effectivement connue.
- Quand une nouvelle position fiable arrive, interpole brièvement le marqueur **entre les deux positions reçues**. Ne simule aucun déplacement entre les relevés. Si l’écart est important ou la position imprécise, mets le point à jour sans fabriquer de trajet.
- Une position ancienne passe en ambre avec « Dernière position connue » et son heure ; en l’absence de données, affiche la frise et une alternative textuelle. Ne dessine pas de ligne droite qui se ferait passer pour un itinéraire confirmé.
- Laisse la personne explorer la carte sans recentrage forcé. Propose un bouton « Recentrer » et une alternative accessible aux gestes de zoom. Pas de zoom, de rotation ou de poursuite caméra imposés ; en mouvement réduit, les positions s’actualisent directement.
- À la remise **confirmée par le parcours métier**, passe le statut au vert et affiche l’heure ou la preuve prévue. La présence du marqueur à destination ne prouve jamais la remise. Ne révèle pas une position à un compte ou un site non habilité.

 
## 12.5. Preuves de qualification
 
Pour chaque animation, enregistre **l’écran réel, la source de données, les couleurs, la valeur avant/après, le déclenchement et le repli**. Qualifie par vidéo : première apparition, changement de période ou de site, interruption, retour d’onglet, données absentes ou anciennes, réseau coupé et réduction des animations. Pour la carte, teste séparément : position reçue, arrêt des mises à jour, absence d’itinéraire et livraison confirmée.
 
Ne valide ni une fausse donnée, ni une animation qui masque un montant, ni une carte qui invente un mouvement. **Tous les contrôles réalisables sans Mayak doivent être verts.** Les seuls essais incompressibles sur téléphone ou appareil réel sont signalés dans la fiche du test groupé et ne bloquent pas le vert global autonome.

 
**Critère final :** le contenu, la composition et le mouvement doivent être reconnaissables comme ceux de **NAXA Services**, pas comme ceux d’un modèle réutilisable pour n’importe quelle application. Un défaut logiciel encore corrigeable bloque le vert global ; seuls les essais physiques incompressibles, regroupés et signalés, n’en empêchent pas la déclaration.
 
**Livraison attendue : une refonte cohérente dans chaque détail, cinq onglets inférieurs décidés et qualifiés sans solliciter Mayak, et le vert global pour tout ce qui peut être terminé de façon autonome.**

---
## ANNEXE EXISTANTE PRÉSERVÉE — docs/naxa-services/immersion/PROMPT_MAITRE_SERVICES_AUTHENTIFICATION.md
Source : https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b1e5300dfdf2ba82342bdcc756672d8b580af9e7/docs/naxa-services/immersion/PROMPT_MAITRE_SERVICES_AUTHENTIFICATION.md

# NAXA Services · Prompt maître de refonte, volet authentification

## Avenant du 28 décembre 2026 · Accès Android

1. Étendre la photographie d’authentification jusqu’aux bords latéraux et derrière la barre d’état native. Conserver l’heure, le réseau et la batterie du système. Sur la photographie, afficher le monogramme original, NAXA Services et la bascule Mode sombre ou Mode clair avec un contraste lisible. Garder tous les contrôles hors des découpes, des barres et du clavier.
2. Présenter « Rester connecté sur cet appareil » à gauche et « Mot de passe oublié ? » à droite dans la même rangée, avec un parcours réel de récupération par un responsable habilité. Inverser en RTL et autoriser le repli en largeur réduite ou à 200 %. Conserver les protections de session et le masquage.
3. Souligner « Besoin d’un compte ? ». Une action explicite ouvre la conversation WhatsApp NAXA +237681972237 avec un brouillon localisé demandant un compte NAXA Services. Ne transmettre aucune donnée de connexion. L’utilisateur seul peut envoyer le message. Prévoir un retour compréhensible si l’ouverture échoue.
4. Français par défaut, anglais et arabe intégral RTL pour l’accès, la récupération et le changement de mot de passe. Conserver le fulfulde et mémoriser le choix. Respecter l’ordre de lecture TalkBack, les zones tactiles de 48 dp et l’accès à toutes les commandes en compact, en paysage et à 200 %.
5. Vérifier la version cumulée claire et sombre, les deux sens de lecture et la sécurité avant signature. Distinguer les essais JVM, les captures sur appareil et les opérations réelles. Ne jamais simuler une preuve physique.

## Avenant consolidé du 28 décembre 2026 · Android, lot unique de recette physique

Conserver les versions et validations précédentes. Le tableau suit les retours Honor 0.3.4 code 9. Chaque ligne doit être qualifiée sur le même candidat. Aucun geste automatique sur téléphone ni changement du compte en cours.

1. Traiter les insets du clavier une seule fois, rendre l’éditeur, les confirmations et le bouton accessibles en mode compact. Tester changement de mot de passe, connexion, récupération et activation sur Android 8 et récent. Mesurer focus, éditeur, clavier et route sans texte saisi. Retour vise le clavier actif en premier. Ne pas intercepter le retour global quand l’éditeur a perdu le focus.
2. Pour les nouvelles créations My NAXA Services, délivrer en privé un code d’activation aléatoire de six chiffres, valide dix minutes, à usage unique. Lier l’accès au produit, à la création et au compte. Cinq échecs au maximum, révocation, audit sans secret et traitement explicite des résultats incertains. Ni mot de passe technique dans le reçu ni modification des créations historiques. Récupération distincte.
3. Proposer lors de l’activation ou de la première rotation un identifiant personnel facultatif de 3 à 48 caractères sans préfixe imposé. Normaliser en NFKC et majuscules, vérifier caractères, mots réservés, unicité et collision côté serveur avant rotation. Préserver l’identifiant NS interne et l’historique. Résoudre l’alias aussi pour la récupération.
4. Rendre le PIN local facultatif en ligne. L’activer dans les réglages uniquement sur choix explicite. Ne pas retirer les PIN déjà configurés. Protéger la reprise avec coffre, expiration et révocation. Ne pas affaiblir les règles hors connexion. La mémorisation est volontaire.
5. Avant l’action de connexion ou d’activation, afficher « En continuant, vous acceptez les Conditions générales d’utilisation et reconnaissez avoir pris connaissance de la Politique de confidentialité. » Proposer deux liens distincts, versionnés, avec retour sans perte. Aucun défilement de lecture imposé. Enregistrer sur action explicite et après authentification l’acteur, la date serveur et la version, sans prétendre vérifier la lecture ni accorder d’autres consentements. Si la preuve manque, la redemander avant l’entrée métier avec possibilité de quitter. Conserver les historiques et les autorisations spécifiques distinctes.
6. Traiter un profil d’activité absent ou JSON nul avant le tutoriel. Passer et Commencer déclenchent une seule sauvegarde vérifiée, suivie d’une destination métier autorisée. Rendre visibles erreur, progression et reprise. Afficher les démarches autorisées si aucun site ou poste n’est disponible, sans attribuer de droits.
7. Rester connecté à gauche, récupération réelle à droite, adaptation compacte sans chevauchement.
8. Logo officiel complet sur accès et accueil, icône originale distincte, photo derrière la barre native.
9. Logo et bascule du thème en haut sur l’image, préférence persistante.
10. « Besoin d’un compte ? » ouvre un brouillon Services pour WhatsApp +237681972237 sans envoi automatique ni identifiant.
11. FR par défaut, EN, AR RTL intégral et fulfulde conservé. Persistance des préférences, documents et retour.
12. TalkBack dès la connexion et dans les métiers, libellés, ordre de navigation, contrôle des secrets, contraste, annonces d’état et test à 200 %. Réserver le rouge aux erreurs. Ne jamais annoncer la réussite comme une erreur.

### Identité visuelle Android · retour Honor du 28 décembre 2026

Employer le logo complet de la ressource `apps/web/naxa-services/public/naxa-services-logo.svg` sur les écrans d’authentification et l’accueil uniquement. Conserver le dessin, le fond noir et les proportions. Le cadrage peut retirer le vide à droite. Garder le monogramme à gauche dans l’image même en arabe. Ne substituer ni du texte ni un monogramme redessiné au logo. Pour le lanceur Android, employer séparément `apps/web/naxa-services/public/naxa-services-icon.svg`. Vérifier le contraste dans les deux thèmes, le rendu RTL et la lisibilité du nom complet avant signature.

### TalkBack · exigences transversales

Rendre disponibles dès la connexion et dans le menu métier la consultation de l’état réel de TalkBack et l’ouverture volontaire des réglages d’accessibilité Android. Relire l’état au retour. Ne demander aucun privilège, ne jamais changer un service sans l’utilisateur. Si le lecteur n’est pas reconnu, indiquer cette limite.

Sur chaque parcours, y compris récupération, changement de secret, gestion hors ligne et tableaux de bord, contrôler l’ordre de lecture, le focus, les titres et actions, les icônes, les états, les alertes et les erreurs sans vocaliser de données secrètes. Prévoir une alternative accessible aux gestes seuls et des cibles d’au moins 48 dp. Préserver les contrastes clair et sombre, le texte à 200 %, les langues mémorisées dont FR, EN et AR RTL, le fulfulde et les préférences système de réduction d’animations. Conserver l’accès aux contrôles même avec clavier et barres visibles.

Consigner séparément la sémantique automatisée et l’écoute avec TalkBack réel, notamment la reprise au retour des réglages et l’absence de lecture des secrets. Ne pas déduire la seconde de la première.

## 28 décembre 2026 · Langue de l’application et remise du compte

Sur Android 8 configuré en français, sélectionner l’arabe dans Services, fermer le processus puis le relancer. Vérifier la connexion, le refus, le dialogue d’accessibilité, l’accueil et la navigation en arabe RTL. Vérifier aussi les ressources hors activité, les rappels, les dates et les montants. La langue locale explicite doit survivre à un profil serveur français. Afficher l’identifiant canonique et l’alias dans leur ordre logique. Écarter les caractères de contrôle de ces deux champs avant transport sans transformer le mot de passe. Maintenir les parcours FR, EN et fulfulde. Distinguer reconstruction du contexte en JVM, redémarrage réel du processus et écoute TalkBack sur Android.

Pour une nouvelle création issue du contrat My NAXA 42905eb0, préserver les six chiffres du code y compris les zéros initiaux, demander le mot de passe personnel et proposer l’alias séparément. Maintenir la rotation des anciens dossiers et la récupération habilitée. Une réponse incertaine requiert un rapprochement par la référence initiale, sans répétition automatique. La mention légale précède l’action volontaire et les deux liens restent consultables. Un projet de texte ne vaut pas version publiée. Conserver une autorisation distincte quand elle est nécessaire.

## Complément normatif du 28 décembre 2026 · Identité, entrée et accessibilité

Ces exigences s’ajoutent aux précédentes. Chaque référence est une obligation de conception et de preuve, sans présumer qu’elle est réalisée. Conserver les contrôles serveur, les rôles, les règles d’accès hors ligne et les choix existants. Le registre de recette associe à chaque observation le paquet, la version, l’empreinte, l’API, la langue et le scénario.

| Référence | Critère vérifiable pour Services |
|---|---|
| START-01 | Identifier la vidéo transversale de démarrage par fichier, provenance et SHA-256. Comparer les doublons et les variantes. Décomposer temps, lumière, trajectoires, profondeur et fin. À partir du splash Android, animer nativement les véritables logos NAXA puis NAXA Services en plans distincts, avec parallaxe subtile et convergence vers la première surface autorisée. Conserver les proportions et les teintes. Interrompre dès que l’interface est prête, sans écran vidéo, temporisation fictive ou reprise à chaque retour. Prévoir un fondu court ou une apparition immédiate en mouvement réduit et un focus stable. |
| ICON-LAUNCH | Distinguer l’icône installée du logo complet. Partir du SVG officiel apps/web/naxa-services/public/naxa-services-icon.svg. Préserver le N rouge #DD3A33 sur #111111. Prévoir les cinq densités, la zone sûre adaptative dès API 26 et la silhouette à teinte système dès API 33. Vérifier icon et roundIcon dans l’APK release, les variantes, l’activité MAIN/LAUNCHER, les masques rond et carré, la présence dans le tiroir puis le lancement après mise à niveau sans désinstallation. |
| AUTH-VIS-01 et AUTH-VIS-07 | Employer le logo complet officiel uniquement à la connexion et sur l’accueil, indépendamment de l’animation initiale. Le placer haut, net et suffisamment grand pour lire « Services ». Si nécessaire, retirer uniquement le fond technique extérieur, sans redessiner le logo ni supprimer son fond de marque. Vérifier les contrastes et le nom accessible. |
| AUTH-VIS-02 et AUTH-VIS-05 | Choisir une photographie immersive autorisée d’une activité de service réelle ou représentative, par exemple l’accueil d’un pressing ou un atelier avec matériel crédible. Justifier le sujet, le cadrage et le point focal. Conserver l’image utile dans les deux orientations et derrière la barre d’état. Aucun reçu, visage ou contact client identifiable. |
| AUTH-VIS-03 et AUTH-VIS-04 | En taille nominale, clavier fermé, afficher l’ensemble du formulaire compact et son action principale sans défilement inutile. Réduire les espaces décoratifs avant les cibles. Ancrer le formulaire en bas et autoriser un défilement contrôlé en fenêtre compacte, paysage, IME ouvert ou texte à 200 %. Ni bouton masqué ni espace fantôme. Sur Android 8, vérifier focus, éditeur actif, insets et destination avant et après soumission. Premier Retour avec IME actif ferme le clavier. Ensuite appliquer la navigation normale. |
| AUTH-VIS-06 | Sous le secret, « Rester connecté sur cet appareil » volontaire et décoché au début de ligne, « Mot de passe oublié ? » à la fin. Miroir RTL, repli sans perte à fort zoom. La récupération vérifie l’identité dans le circuit habilité et ne révèle pas l’existence d’un compte. Aucun PIN local imposé aux nouveaux arrivants. Respecter les verrouillages choisis, le Keystore, les expirations et la révocation. |
| AUTH-VIS-08 | Couvrir le haut et le bas derrière les vraies barres Android. Préserver heure, réseau, batterie et navigation gestuelle ou à trois boutons. Gérer contraste des symboles système, découpes et marges interactives exactement une fois. Interdire toute barre factice. |
| AUTH-VIS-09 et AUTH-VIS-12 | Œil indépendant et annoncé pour code temporaire, secret actuel, nouveau et confirmation. Masquage par défaut. Pendant la vérification conserver la valeur en mémoire, bloquer la double soumission, rendre le champ éditable après refus et effacer les secrets en fin de parcours. Aucune lecture vocale de secret, trace ni sauvegarde en clair. Erreurs lisibles en rouge avec texte explicite, succès distinct en vert ou ton neutre accessible. |
| AUTH-VIS-10 | Conserver l’identifiant NS- canonique et l’historique. Proposer un alias libre sans préfixe imposé, validé et normalisé par le serveur, unique dans Services. Contrôler collision, noms interdits, longueur, reconnexion et récupération. Préserver l’ordre logique des identifiants en RTL. Rejeter les contrôles invisibles. Distinguer activation, rotation historique et récupération. |
| AUTH-ACCESS-11 / AUTH-VIS-11 | Dès la connexion et dans l’application, l’action Accessibilité ouvre les réglages Android sur demande. Relire l’état au retour. TalkBack doit parcourir les titres, sélecteurs, liens, formulaires, tableaux, erreurs et résultats dans l’ordre logique. Prévoir cibles de 48 dp, libellés, focus restitué, résumé des graphiques et alternatives aux gestes. Séparer assertions sémantiques et écoute effective. |
| AUTH-VIS-13 | Sur une ligne, « Première connexion ? » puis « Besoin d’un compte ? » souligné. Repli accessible et miroir RTL. Ce dernier ouvre uniquement un brouillon WhatsApp localisé au +237681972237, sans champs saisis ni envoi automatique. En cas d’absence du gestionnaire, donner une explication exploitable. Avant l’action volontaire, afficher la mention légale et les liens séparés CGU et confidentialité, avec retour sans perte. Aucune acceptation simulée. |
| AUTH-PREF-01 et AUTH-PREF-02 | Premier lancement en français, anglais, arabe RTL intégral et fulfulde conservés. En haut à droite sous les vrais insets, capsule de langue avec globe, nom courant et menu ancré. À côté, soleil ou lune et libellé de mode. État sélectionné explicite, fermeture par Retour et restauration du focus. Mémoriser langue et thème, préserver la programmation horaire. Tester sur système français et Services arabe après relance, avec notifications, erreurs, dialogues, montants, dates et écran métier. |

Le [dossier maître Services](../../../7%20famille%20naxa/02-prompts/04-naxa-services.md) complète ces critères avec l’inventaire des familles métier, les dix gestes de référence, les graphiques et les preuves par rôle.

## 28 décembre 2026 · Transition entre formulaires Android

En complément de la ligne « Code & Chill · Liquid Login Form » du maître unifié, conserver un seul cadre Compose pour la connexion, l’activation d’un compte préexistant et la demande de récupération. Le retour inverse la vague. Limiter le dessin au panneau inférieur et changer de contenu quand celui-ci est couvert. Ne faire apparaître ni deuxième formulaire interactif ni nouvelle étape serveur. Conserver photo, géométrie, barres natives, logo et commandes supérieures à l’identique pendant le mouvement. Si une photographie devient animée, suspendre sa progression pendant la vague puis reprendre au même instant. N’embarquer ni vidéo ni son.

Sur la photographie uniquement, rendre transparent le fond technique du logo officiel en préservant le tracé et les couleurs. Garder l’original sur l’accueil et dans les ressources du lanceur. Afficher les commandes langue, mode et accessibilité dès l’accès. Préserver le français au premier lancement, la mémorisation FR/EN/AR/FF et le sens RTL. Prévoir une présentation compacte accessible quand les libellés complets ne tiennent plus. Conserver les liens légaux, l’action volontaire et la demande de compte par brouillon sans envoi.

En exploration tactile ou animations désactivées, basculer directement. Enlever le focus sortant, masquer les secrets et conserver en mémoire la saisie de connexion pour un aller-retour sans changement d’identité. À l’activation réussie, effacer le précédent secret. Respecter Retour, les insets clavier et les contrôles d’expiration existants. Ne modifier ni les habilitations, ni les conditions d’émission, ni les règles de mot de passe.

Sur API 26 et 35, comparer avant, pendant et après la transition les pixels au-dessus du panneau, la position du bandeau et les bornes du panneau. Contrôler les deux sens, le masquage et la soumission après retour. Identifier séparément le banc de rendu, l’APK installé et l’écoute TalkBack réelle.


---
# Mise à niveau exhaustive — NAXA-SERVICES

Sources conservées intégralement dans le présent document, sans réécriture de leur texte :
- apps/naxa-services/PROMPT_MAITRE_UNIFIE_UI_UX_ANDROID.md — https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f21e4115144efcd7f72799ec8345384b74bf57f2/apps/naxa-services/PROMPT_MAITRE_UNIFIE_UI_UX_ANDROID.md (blob c7c4e565513ef85007b3b3dffe4a6df31ff635f1)
- docs/naxa-services/immersion/PROMPT_MAITRE_SERVICES_AUTHENTIFICATION.md — https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b1e5300dfdf2ba82342bdcc756672d8b580af9e7/docs/naxa-services/immersion/PROMPT_MAITRE_SERVICES_AUTHENTIFICATION.md (blob aa41fd26153f2384c555c79b3a03f9a05f672c4b)

Référentiel : Kiosko, https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/afab2955e2b16879ce59dda0b93ca1e5d0902aa0/docs/apps/kiosko/PROMPT_MAITRE_UI_UX_ANDROID_KIOSKO.md ; règles transversales adaptées sans supprimer les dispositions spécifiques.

## AVENANT NORMATIF — socle transversal NAXA au niveau Kiosko, 28 décembre 2026

### A. Ordre de priorité et obligation d'exhaustivité
Ce document ajoute un niveau d'exigence au texte original, ne le raccourcit ni ne le remplace. Les décisions métier, droits, plans, identité, palette, routes et preuves originales demeurent normatifs. Au moindre conflit, appliquer la décision explicite la plus récente du propriétaire sur le périmètre concerné ; documenter le conflit et sa résolution, jamais le masquer. Ne pas importer une fonctionnalité propre à Kiosko si elle n'est pas prévue ici. Les registres de continuité, CDC, dépôt, bibliothèque et nouveaux acquis effectivement vérifiés font autorité sur le périmètre. Réconcilier la révision postérieure éventuelle avant exécution. Conserver les règles d'accès professionnelles, de confidentialité et les clés historiques. Aucun changement de visibilité, frais, communications réelles, transactions ou droits nouveaux par ce mandat documentaire.

### B. Architecture et expérience de bout en bout
Android réellement natif Kotlin, Jetpack Compose/Material 3, Jetpack Navigation 3, sans wrapper Web. Vraies routes et piles de navigation par onglet, back prédictif système avec gestes confirmés ou annulés, même continuité inverse, restauration sûre d'état, interruption/reprise, double appui sans duplication, clavier/IME, deep links réellement supportés. Edge-to-edge haut et bas : fond/photo jusque derrière barres Android réelles (heure/réseau/batterie et navigation), ne jamais imiter ni masquer les informations système ; contrastes et insets protègent éléments interactifs. Petits/grands écrans, découpes/rotation, clavier et texte 200 %, cibles tactiles au moins 48dp et alternatives accessibles.

Refondre l'expérience et le parcours autant que l'interface, conserver tous les moteurs et résultats métier existants. Pas de dashboard uniforme, de grilles sans logique, de titres génériques, de superposition sans sens, de textes techniques ou traces d'IA : /unslop partout, une direction propre au métier, hiérarchie claire, compacité et respiration maîtrisées, iconographie métier, illustration originale utile. Préserver charte spécifique et palettes historiques. Titres neutres et lisibles, noir en clair/blanc en sombre lorsque validé ; couleurs de marque réservées aux éléments pertinents et non à la décoration envahissante ; erreurs rouges lisibles avec libellé, succès seulement après résultat vérifié. Pictogrammes originaux colorés sur tuiles pastel arrondies, pictogramme maison reconnaissable et rempli/capsule active pour Accueil si navigation correspondante, pas de nouvelle barre flottante imposée. Garder nombre et fonction des onglets propres au produit.

### C. AUTH-01 à 13 et START-01 — expérience d'accès commune avec adaptations métier
- Vrai logo officiel préservé, non régénéré, détouré sans fond opaque et proportions intactes ; PNG/vecteur transparent, légèrement agrandi si nécessaire, aucun halo ni cartouche. Nom/logo sur authentification et accueil seulement, sauf usages institutionnels ou contractuels nécessaires déjà prévus. Vérifier icône launcher et apparence après installation.
- Photo ou séquence immersive originale adaptée au métier et rôle. Fond bord à bord derrière les barres natives, commandes et logo superposés lisiblement dans les insets. Pas de fausse date/heure. Formulaire inférieur compact et structuré, pas de défilement de l'accueil en taille normale sauf nécessité réelle de contenu ; permettre défilement accessible lorsque petit écran, clavier ou texte agrandi l'exigent. Garder fond/logo/commandes immobiles pendant transition du formulaire.
- START-01 : retrouver la vidéo transversale de démarrage exacte dans dépôt/bibliothèque ; inventorier minutages/mouvements et reproduire ses principes natifs, deux logos authentiques NAXA + produit, révélation cinématographique, profondeur, transition naturelle vers route réelle, pas d'attente fictive ni gêne redémarrage. Pas de musique protégée copiée, pas de lecture vidéo lourde obligatoire si animation native reproduit intention ; variante mouvement réduit.
- Liquid Login : transition/morphing du seul panneau formulaire connexion→inscription→OTP→récupération et inverse ; tout le reste fixe pendant transition ; continuité focus, valeurs utiles, validation, back et clavier, annulation. Pas de réinitialisation de carrousel. Rôle sélectionné mémorisé si plusieurs publics légitimes, photo/accroche/CTA contextualisés, couleur selon identité de chaque rôle seulement si validée. Le sélecteur n'accorde jamais un droit.
- Français par défaut, anglais, arabe RTL et langues supplémentaires déjà validées conservées. Globe/langue en haut à droite, menu ancré et valeur claire, à côté mode clair/sombre et accès TalkBack ; dernier choix mémorisé et synchronisé avec réglages connectés ; changement effectif de l'interface, pas d'apparence trompeuse. RTL réel texte/navigation, chiffres et codes correctement isolés. TalkBack activable via affordance menant au réglage système, avant/après accès, retour cohérent, annonce réellement vérifiée, rôles sémantiques, focus, contraste et mouvement réduit.
- Mot de passe ou code temporaire : œil afficher/masquer, saisie et erreur accessible, pas d'effacement visuel lors de la validation temporaire (ne jamais retenir le secret non protégé ni le journaliser) ; identifiant personnalisé libre lorsqu'autorisé, conserver préfixe uniquement pour identifiant émis. Authentification classique et Google/OTP/sécurité uniquement selon contrat, vrais callback/expiration/revocation, jamais parcours fictif. Ne jamais affaiblir la sécurité pour adapter un téléphone.
- Rester connecté opt-in, récupération « Mot de passe oublié ? » réellement raccordée et placée à droite si espace, « Première connexion ? » si activation réelle et « Besoin d'un compte ? » cliquable si compte géré par My NAXA, contact WhatsApp NAXA https://wa.me/237681972237 avec message prérempli générique sans secret ; compte libre seulement pour public explicitement autorisé. Pour STAFF ou parcours particuliers, adapter libellé et consentement au contrat, pas d’accès inventé. « En continuant, vous acceptez les conditions générales d'utilisation » avec lien cliquable conforme au mécanisme de consentement requis ; pas d'écran juridique imposé qui bloque sans raison, ne supprimer aucune obligation réglementaire. Ne pas superposer options, aucune reprise hors connexion publique non approuvée ; reprise locale sécurisée après connexion selon droits. Messages d'erreur précis sans données sensibles, et accès assistance.

### D. Motion Design — tout le geste et toutes les références
Impératif : auditer chaque vidéo du corpus historique + toutes vidéos dépôt et bibliothèque nouvelles, ouvrir les séquences intégrales avant réalisation. Le référentiel Kiosko comporte 24 références initiales, 95 MP4 bibliothèque et 40 familles distinctes après rapprochement ; ne pas supposer que cet inventaire remplace les références spécifiques plus nombreuses. Dédupliquer par SHA mais conserver correspondance de chaque nom, provenance, durée, séquences, effets, écran et état ; distinguer planche de lecture et essai réel. Pas de simple démo ou imitation du métier de la vidéo. Pour chaque mouvement pertinent : geste initial, anticipation, réponse, attente vraie, résultat confirmé, retour inverse, interruption, variante réduite. Scroll/effets obligatoires sur toutes surfaces longues : hero collapse continu, en-tête et total contextuel, listes fluides, navigation stable, shared element/bounds, shared axis, fade-through, morph, menus ancrés, bottom sheets, parallaxe et profondeur ajustées, pas de scroll forcé. Appuis 80–180ms, sélection 150–250ms, transitions 250–450ms, jusqu'à 600ms non bloquantes selon contexte ; mesurer et adapter sans régression. Haptique sobre, réduction de mouvement conserve données/fonctions et accessibilité. Jamais mutation par navigation, aucune fausse progression.

| 10 micro-interactions à couvrir | Application requise | Garde vérifiable |
|---|---|---|
| LiquidHeart | vrai favori ou état de sélection équivalent | ajout/retrait relu, consentement si applicable |
| SquashToggle | préférences, commandes binaires réelles | état confirmé/refus, pas de consentement précoché |
| SegmentedControl | profils légitimes, filtres, périodes | cibles fixes, retour réversible et mémoire |
| ExpandingSearchBar | recherche métier réelle et catalogue | clavier/focus, filtre conservé, aucune fuite |
| OriginMenu | actions contextuelles ⋮, menu ancré | permissions, fermeture inverse |
| SkeletonReveal | chargement nécessitant attente réelle | dimensions finales stables, Reflet Origin, erreur/retry |
| MorphingButton | action confirmée vers progression puis résultat | résultat serveur réel, erreur réversible, accessible |
| HoldToConfirmButton | action sensible si prévue | annulation et alternative accessible, jamais seul mode |
| MagneticButton | press/focus tactile borné ; hover seulement pointeur | cible stationnaire, jamais déplacement surprise |
| VelocityTiltSlider | vrai curseur quantitatif/filtre ou équivalent stable | exactitude, RTL, mouvement réduit et valeur accessible |

Distinguer les non-applicabilités légitimes avec preuve et alternative concrète ; aucune obligation d'introduire le métier d'un autre produit ou un curseur fictif. Ajouter raccourcis/édition directe/checklists/undo inspirés Cléa si opérations réellement réversibles. Chaque interaction est qualifiée sur routes et états réels et non juste sur une planche.

### E. 18 motifs statistiques — expressivité, vérité des chiffres et accessibilité
Toutes les surfaces de données concernées doivent être colorées, lisibles et animées à partir des données exactes. 1 compteur tabulaire valeur précédente→valeur vraie ; 2 jauge linéaire seuil/unité ; 3 cercle depuis sommet avec angle exact ; 4 demi-jauge et seuils ; 5 vertical/liquide seulement si pertinent ; 6 segments réels proportionnels ; 7 courbe avec axes et trous si donnée manquante ; 8 sparkline avec sens favorable vérifié ; 9 histogramme/barres positives et négatives depuis origine ; 10 barres empilées et ordre stable ; 11 diagramme circulaire aux angles exacts sans 3D trompeuse ; 12 anneau de répartition distinct jauge ; 13 calendrier intensité zéro/inconnu distincts ; 14 stepper par états conclus ; 15 chronologie horodatée ; 16 chargement indéterminé / synchronisation / réussite validée ; 17 carte uniquement sur données et droits réels ; 18 positions/trajets reçus, jamais inventés. Transition douce 180–600ms, changement filtre/période depuis valeur actuelle, retour d'onglet sans remise à zéro artificielle, valeur numérique réelle disponible immédiatement, focus/drill-down et légende stable, sources, fraîcheur, période, unités/signes, valeur manquante explicitée, droits et alternatives textuelles. Couleurs multiples différenciées par label/forme/texture, pas seulement couleur. Pas de 3D pour fausser angles/quantités, pas de graphes générés comme preuve. Toute non-applicabilité motivée et motif transposé ailleurs où pertinent.

### F. Images, vidéos, profil et identité : registre R/G/D
Inventorier tous actifs par écran: R ressources existantes autorisées/récupérer ; G créer images originales nouvelles si utile ; D visuel métier réel, composant natif, données autorisées. Agent libre d'apprécier, décider et justifier après comparaison et validation. Séparer photos immersives et graphiques calculés, ne pas mettre de montage IA générique. Vérifier vrai logo, droits/licences, provenance, personnes/consentement, dimensions/cadrage, contraste, mode nuit, poids, fallback et alternative accessible ; aucun achat ou génération facturée non autorisé. Portrait de profil avec fond/profondeur/effet contextuel seulement pour portrait volontairement fourni ou autorisé, détourage local et retour à l'original si masque mauvais, aucune identité fictive présentée comme client. Photo HD métier ; pas de copie de photogramme, musique, assets ou marques non autorisés. Registre ASSET-ID × écran × R/G/D × source/licence × dimensions/poids × raison esthétique × contraste/fallback × statut de validation. Revoir chaque image et vidéo au regard du parcours, non répétée sans raison.

### G. Grille finale 10/10 — preuves et méthode
Décomposer les dix familles contextualisées ci-dessous en registre atomique EV-ID × parcours × route/état/sous-vue × rôle/droit/site/plan × langue × thème × geste aller/retour/interruption × référence vidéo et asset × preuve × statut. Établir inventaire exhaustif CDC et évolution, mapper chaque vidéo et animation, maquette haute fidélité puis code réellement servi, preuves visuelles clair/sombre/RTL, gestes réels, temps de trame/jank, clavier, 200 %, TalkBack avec preuve d'usage et mouvement réduit, tests métier résultats relus, refus/hors ligne/stale/erreur/annulation/concurrence, autorisations et non régression. 1/1 uniquement si toutes lignes applicables de la famille prouvées ; sinon réserve explicite. Aucun score 10/10 de produit avant qualification complète. Anciennes preuves conservées sur périmètre inchangé, corriger famille de bug transversal et comparer autres apps, ne pas rejouer tests acquis sans raison. Contradictoire indépendant, rapport avant/après lié au candidat SHA, aucun écran absent ni bouton factice, préserver accessibilité et sécurité. Signature historique, même application ID, versionCode supérieur et SHA contrôlé, update depuis version existante sans perte, notification des nouveautés et installation volontaire via système si fonction prévue. Pas de fausse preuve production, externe, matériel ou paiement. Distinguer qualification documentaire, implémentation et APK, et essai physique final. Priorité Android et travaux Web/PWA prévus, sans régression ; ne pas déployer ou recompiler au titre de seul mandat de mise à jour du prompt.


### H. Exigences propres à NAXA-SERVICES et évolution métier
Photo adaptée prestations, vrai logo PNG détouré et icône launcher, FR/EN/AR et langues historiques approuvées. Activation My NAXA code court, identifiant personnalisé ; CGU sur Connexion, pas de lecture forcée ni tutoriel figé. Carte fidélité complète et facultative : identification QR/client, rattacher prestation/vente, cumul après résultat éligible, usage, annulation/remboursement transactionnels, historique et reporting promoteur, hors ligne idempotent, droits et consentement sans CRM imposé.

### I. Familles EV de qualification 10/10 propres au produit
- EV01 — Accès et activation : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV02 — Accueil et profil : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV03 — Catalogue prestations : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV04 — Rendez-vous et agenda : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV05 — Dossiers et remise : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV06 — Caisse et facturation : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV07 — Stocks/fournisseurs : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV08 — Fidélité et clients : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV09 — Équipe et pilotage : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV10 — Support, notifications et réglages : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.

Ce document est une consolidation documentaire, pas une preuve de réalisation. Vérifier les nouvelles révisions et compléter les matrices détaillées sans modifier les originaux.


---
# Avenant RET-360 — fidélisation et développement commercial intégré (29 décembre 2026)
Mandat propriétaire : déployer le moteur de rétention décrit dans [Cahier RET-360](../retention/CAHIER_MOTEUR_FIDELITE_360.md), annexé intégralement ci-dessous ; appliquer exclusivement les recommandations pertinentes selon métier et contrats historiques. QR de comptoir/reçu et carte légère facultative, rattachement prestation/dossier/vente/caisse existants, cumul post-confirmation, cadence du service et créneaux, relance/feedback/parrainage, historique et compensation. Pas de fiche CRM imposée.

# NAXA — Moteur de rétention et de développement commercial 360°
## Cahier des charges transversal additif — 29 décembre 2026
Mandat de Mayak : s'inspirer de Revoilà, Fidélia, FideleFlow, Panthera Cards et Wueprey pour concevoir le moteur intégré de NAXA, en priorité ZippLe, NAXA Services, GrillaD et BootiK. Conserver tous acquis et parcours, sans introduire d'outil séparé qui ralentit le commerçant. Le développeur choisit la meilleure architecture compatible avec moteurs historiques. Les modèles ci-dessous sont de nouvelles prescriptions, pas des fonctionnalités déjà prouvées. Les points, récompenses ou plafonds des exemples sont configurables et ne constituent pas un tarif imposé. Aucun abonnement tiers, fournisseur payant, envoi de SMS/WhatsApp, achat, paiement, publication ou collecte réelle sans autorisation appropriée. Respecter droits, droits d'usage des références et confidentialité. Pas de promesse de croissance non mesurée.

## 1. Références auditées et transposition
Lecture visuelle du corpus fourni par le propriétaire, 5 vidéos originales en bibliothèque, durée cumulée 263,67 s, 106 images extraites à intervalles de 2,5 s ; textes incrustés observés, non transcription exhaustive de l'audio. Les valeurs et marques des vidéos sont des démonstrations, non preuves de résultats commerciaux. Les originaux demeurent privés.
- RET-V01 Revoilà, 46,33 s, libfile_a6cdee28400881918961baeb64e86031 : 10–30 s carte de fidélité au format téléphone/Wallet, QR comptoir, acquisition sans téléchargement obligatoire, tampon ; 32–37 s composition de notification et offre horaire. Transposer adhésion par browser et carte, rappel des avantages, essai de compatibilité Wallet séparé. Ne pas recopier logo, contenu, graphisme ou coordonnées excessives de formulaire.
- RET-V02 Fidélia, 46,56 s, libfile_4b22dd0e6c408191b2876f70139a2cda : 12–20 s scan au comptoir, dix tampons, récompense ; 22–25 s rappel lié au service ; 27–33 s parrainage avec bonus pour les deux. Transposer progression réelle, cadence par service et parrainage encadré après événement éligible confirmé.
- RET-V03 FideleFlow, 61,17 s, libfile_ca1001d96b608191bc2dbf57ba0e3547 : 7–20 s rappel proximité et carte ; 22–32 s parrainage et heures creuses ; 35–43 s cadence habituelle et relance après retard. Transposer rappel de renouvellement et occupation des créneaux, campagnes ciblées facultatives. Ne jamais suivre la localisation de l'utilisateur sans consentement explicite distinct ni radar en arrière-plan imposé ; alternative sans localisation prioritaire.
- RET-V04 Panthera Cards, 84,59 s, libfile_aae605e7fde08191a97dd9a5bc43d92c : 20–30 s cartes points/tampons, notification offre ; 50–75 s automatisation de la relation et lien d'avis. Transposer configuration des campagnes, retour client neutre, lien d'avis facultatif sans récompense pour avis positif, pas de promesse CA.
- RET-V05 Wueprey, 25,03 s, libfile_b76d034e95248191bc9ed74bfdd30de8 : 0–9 s QR/tap table, menu/Wi-Fi/carte/feedback ; 12–16 s commande vérifiée vers cuisine ; 20–23 s suivi de branches. Transposer QR contextualisé de l'établissement ou table, page d'accueil légère, un seul point d'entrée, commande autorisée et consolidation multi-sites avec droits. NFC optionnel seulement si disponible, pas de matériel obligatoire.

## 2. Architecture métier : socle commun, données séparées
Construire un moteur NAXA 360 réutilisable par composants, contrats et tests, sans imposer fusion de bases ni imposer une carte universelle globale. Isolation `app_id × organization_id × programme_id × site_id` selon abonnement et droits ; séparation des clients/transactions entre organisations et apps par défaut. Toute mutualisation ZippLe↔GrillaD, BootiK Détaillant↔Distributeur ou programme multisite doit être contractualisée et expressément activée par un promoteur habilité sur le périmètre réel ; pas de transfert implicite des données/contacts. My NAXA gère les liaisons d'identité et droits d'abonnement selon contrats existants, sans accès aux données clients brutes non nécessaire. Ne pas modifier les accès des utilisateurs existants.
- Entités minimales conceptuelles (adapter aux structures existantes) : programmes/version/règles, cartes (jeton opaque), membres et préférences facultatives, sites/configuration des QR, ledger append-only opérations et contre-opérations, projection de solde, offres, récompenses, réservations de récompense si nécessaire, parrainages, segments/rappels, consentement/opt-out, événements/outbox et suivi d'envoi. Provenance, horodatage UTC/site local, acteur, idempotence, source et révision de règle. Données personnelles facultatives et séparées, possibilité carte anonyme/pseudonyme et récupération volontaire. Pas d'aspiration contacts, géolocalisation ni PII dans QR, notification écran verrouillé, URL publique/journaux.
- Serveur source de vérité : appliquer version de règle validée à une opération métier réellement confirmée, avec unicité opération+programme+cycle, isolation stricte, anti-rejeu, pas de solde calculé côté client seul, aucune mutation au seul scan. Opposer soldes aux événements/contre-écritures ; annuler une attribution lors d'annulation/remboursement sans effacer historique. Si récompense déjà consommée, traiter selon procédure métier explicite et journal contrôlé, jamais prélever de fonds ni créer un solde d'argent. Les points sont fidélité et ne constituent ni monnaie électronique ni transfert de fonds. Ne pas inventer le statut paiement ou prestation.
- Contrats backend privés et migrations additives qualifiées; pas de migration perdant des données, pas d'accès RLS public aux programmes administratifs ni au ledger. QR inscription public peut afficher uniquement page marque/site/description/règles/consentement et créer une carte dans son périmètre sous quotas anti-abus. Token d'identification et token de récompense ne sont pas des autorisations d'administration. Utiliser URL HTTPS first-party, identifiants non séquentiels, validation serveur, possibilité rotation/revocation, anti-scraping/rate limits. QR imprimé d'inscription stable (pas de PII), QR personne opaque distinct, preuve d'achat et scan caisse authentifié pour cumul. Contrôler opération, droits, site, programme, montant, et état. QR dynamique court pour action sensible si nécessaire, alternative identifiant court accessible. Jamais QR statique seul pour dépenser des avantages.

## 3. Parcours promoteur : création et configuration
Activation du module selon droits et abonnement existants, pas de demande d'abonnement supplémentaire imposée. Depuis outils de développement commercial, créer un programme par établissement/périmètre : nom, identité visuelle du commerce autorisée, type (tampons/points/par visite/par montant ou prestation éligible), seuil, règles de cumul et conditions exclusions (produit, activité, jour, site, groupe, plafond, dates), récompenses non financières clairement décrites, durée/expiration, conditions de restitution et de cumul avec autres offres, vérification de marge. Versionner les règles, pas de modification rétroactive punitive. Publier seulement après aperçu, confirmation de l'habilité et validation du contenu; audit de statut actif/suspendu/archivé. Mettre en pause sans retirer l'historique ni l'accès aux droits acquis selon conditions. Retirer offre ou QR en cas de fraude; sauvegarde et réconciliation.
Gestion site/poste : choisir programme disponible par site, droits caissier et manager, limites de ristourne, personnes chargées campagne. Imprimer/télécharger affichichette QR personnalisée (logo commerce autorisé, URL lisible, instructions et conditions) et associer au ticket ou à la table si permis. Ne pas afficher données d'un autre établissement. Le promoteur configure librement les services/produits éligibles, sans contourner les droits de son abonnement, avec simulation de coût et aperçu de carte. 
Tableau d'administration : membres, segments autorisés, activités confirmées, points acquis et consommés, anomalies/retraits, campagnes et parrainages; recherche membre par identifiant volontaire / QR / libellé permis; résultats masqués si besoin; filtre site/période/canal/statut, export restreint et journal. L'IA peut suggérer, jamais envoyer, appliquer un avantage ou modifier des conditions sans autorisation prévue.

## 4. Parcours client de bout en bout
1. Découverte : scanner le QR inscription au comptoir, sur ticket ou table, ouvrir page Web/PWA légère mobile first, marque et site exacts, conditions et avantages transparents, pas de téléchargement ni compte obligatoire. Si NFC matériel autorisé, même URL ; QR imprimable et alternative texte. Créer une carte anonyme/pseudonyme si autorisé ou associer compte existant volontairement. L'adhésion n'est pas consentement marketing.
2. Carte : design personnalisé fidèle à la marque métier/commerce, solde points, tampons remplis avec mouvement, objectif, récompenses disponibles/verrouillées/utilisées/expirées, QR client opaque et identifiant court, conditions et date de fraîcheur, dernières opérations et accès aux avantages en sécurité, état offline/stale explicitement. Sauvegarde légère (page installable/raccourci, QR imprimé si voulu). Apple/Google Wallet en intégration optionnelle après vérification des comptes, conditions et autorisations officielles, ne jamais promettre Wallet ou push système avant raccordement. Conserver fallback Web/PWA de première génération.
3. Utilisation : présenter QR client ou identifiant à l'employé authentifié ; UI scanneur et recherche manuelle accessible. Dans commande/prestation/vente réelle, associer carte à événement et afficher aperçu du cumul en attente. Calcul serveur après opération éligible confirmée ; notification visuelle carte/receipt réelle, mouvement du tampon et progression (pas de faux points). Rejeter double scan, QR expiré/révoqué, autre site non habilité, duplication multi-caisses et mêmes opérations rejouées.
4. Récompense : catalogue d'avantages éligibles et règles, sélectionner puis validation par employé/serveur au moment autorisé; réservation/expiration et validation atomique, prévenir double consommation et course multi-sites, révocation/compensation journalisée si opération annulée. Aucun argent, remboursement fictif ou échange de points contre cash. Rendu accessible des étapes, alternative confirmation, reçu fidélité distinct d'un paiement.
5. Cycle relation : préférences de contact, opt-out accessible, programme et historique, mise à jour carte, suppression/désactivation selon règles de conservation, récupération/rotation sécurisée sans exposition d'identité. Le client n'est pas obligé de donner de téléphone, email ni localisation pour acheter; la vente normale fonctionne sans adhésion. Pas de nouvelle fiche CRM obligatoire.
6. Parrainage facultatif : lien/code unique opaque, partage volontaire, condition versionnée après première action éligible réellement confirmée (pas adoption seule), bonus pour parrain/filleul si prévu et limites, anti-fraude auto-parrainage/multi-comptes, annulation si événement révoqué. Aucun carnet d'adresses lu, aucun message automatique à un tiers non autorisé, ne pas détourner avis ou réclamations.
7. Avis/feedback : accès facultatif à questionnaire bref, lien public d'avis si URL autorisée, pas de filtrage qui ne sollicite que les clients satisfaits, pas de récompense conditionnée à la positivité; routage interne vers assistance si souhaité.

## 5. CRM discret et automatisation des relances
Le moteur collecte en arrière-plan uniquement les données légitimement acquises pendant le parcours métier, sans imposer fiche client ou ressaisie. Enregistrement de profil facultatif à la demande. Séparer rétention basée sur événements de l'identification et des coordonnées. Typologie segments et déclencheurs réels : premier retour, membre proche d'un avantage, récompense disponible, délai depuis dernière prestation/visite comparé à cadence habituelle, client inactif, anniversaire uniquement renseigné/autorisé, renouvellement prévisible lié service/produit, heures creuses (créneaux réels sous-remplis), nouveautés et campagnes locales si droit. Calcul selon événements observés et seuils réglés, absence de donnée = aucun signal fictif. Recommandation en brouillon, choix et validation promoteur; automatisation facultative seulement si règle explicite approuvée, active et consentement canal/objectif attesté. Pas de campagne réelle par ce mandat de développement. Canal carte Web/Wallet/notification interne d'abord, SMS/WhatsApp/email uniquement si route, droits et consentement disponibles. Pour accord verbal du client, attestation commerçant unique du canal, date, acteur et version du consentement, pas de répétition ni de formulaire forcé ; jamais présumer le consentement marketing à partir de l'adhésion. Révocation stoppe immédiatement le ciblage et supprime/revoit coordonnées selon règle de conservation ; pas de renvoi au même événement, plafonds de fréquence, heures silencieuses, créneau local, outbox/anti-doublon, historique préparé/envoyé/livré/échec réellement observé (pas de fausse réception). Expéditeur identifié, texte pertinent, pas de donnée confidentielle dans notifications verrouillées. Approche locale première (un espace ou un site) et consolidation autorisée, définir les contrôles par abonnement.

## 6. Pilotage de la croissance et économie des avantages
Promoteur : tableau de bord avec membres inscrits, activations, clients revenus et rétention par cohorte (30/60/90 jours si données disponibles), fréquence, panier/CA des membres vs non-membres sans causalité supposée, points émis/consommés/retirés/expirés, nombre d'avantages utilisés, coût réel des récompenses, montant/remise/marge estimée explicitement selon sources, conversion par canal, désinscriptions, heures creuses remplies et résultat par site. Rapprochement CA basé sur commandes/prestations confirmées ; pas de double comptage multi-sites, pas de collecte/paiement réel présumé. Exemples d'analyse : augmentation observée de fréquence, ratio coût avantage ÷ marge additionnelle (données avant/après comparables), campagne témoin si approprié. Ne jamais afficher une promesse « +X % de CA » issue de vidéos promotionnelles. Filtres période/site/programme/campagne, drilldown selon droit, graphiques colorés et compteurs animés vers valeur exacte, labels/source/unité/fraîcheur et état vide. Encadrer coûts, abus, seuils et plafonds.

## 7. Motion UI/UX : un parcours réellement vivant
Concevoir carte commerce attractive et lisible, logo original autorisé, photographie/illustration propre au métier, QR contrasté et accessible, vraie animation de tampon avec empreinte et progression, état récompense et historique; jamais de confettis avant résultat. Enrôlement scan→carte avec transition native et Web légère, carte→détail shared element/bounds, aperçu offre et confirmation morphing, scanner visée et retour haptique, progression de cumul et graphiques natifs en couleurs, sections compactes et tuiles pastorales/propres à chaque charte. 10 micro-interactions et 18 motifs statistiques du prompt d'application applicables, Nav3/Compose, edge-to-edge, barres natives, réduction de mouvement, langues approuvées FR/EN/AR et RTL, thème persistant, TalkBack, contraste/200%/48dp, réseau faible, mode hors ligne et reprise exacts. Pas d'effet qui masque prix, allergènes, montant, statut, caisse ou consentement. R/G/D registre actif, sources/licences, aucune image personnelle ou carte d'une vraie personne de démonstration. Chaque écran, chaque geste et son état réel, retour inverse/interrompu, preuve avant/après sur même candidat.

## 8. Déclinaisons métier (annexes spécifiques aux quatre applications)
- ZippLe : QR de table ou comptoir par établissement, carte fidélité à chaque commande volontairement associée, menu/commande et retour client, options Wi-Fi si service prévu et sûr, workflow cuisine/caisse et sortie/retrait, récompenses adaptées plats/boissons éligibles, annulation/remboursement; ciblage heures creuses et parrainage, client table identifié seulement si souhaité. Conserver univers Snack-Bar/Restaurant-Bar et composition commande WAOUH, aucune opération de livraison fictive.
- NAXA Services : carte QR au comptoir ou sur reçu et lien, prestation/agenda/dossier/caisse, cumul sur prestation réellement éligible et confirmée, cadence entretien/réabonnement/visite, créneaux libres réellement observés; rappel/expert, invitation, vente complémentaire si service réel, retour qualité après remise. Ne pas obliger fiche CRM ni dupliquer les saisies.
- GrillaD : QR comptoir/table si prévu, cartes/tampons par achat grillades ou panier éligible, service/production/vente et annulation, offres heures calmes, rétention habitués et parrainage, visibilité par site/équipe. Liaison ZippLe Connect seulement si programme partagé contractuellement activé, identifiants, anti-doublon inter-app, aucun rapprochement implicite.
- BootiK : détaillant fidélité clients réguliers et ventes récurrentes, QR comptoir/receipt, promotions selon marge ; distributeur gestion commerciale B2B par client professionnel et commandes confirmées, remises/avantages selon conditions habilitées, distinct du paiement/crédit/ristourne comptable et sans imposition de carte B2C. Enrôlement compatible rôles et My NAXA, société/site, entité facturante séparés. Vérifier conformité prix, stock, annulation, retours et documents, points jamais convertis en argent. Le programme peut être décliné sur gammes/services et réseau si autorisé.

## 9. Recette contradictoire : dix familles RET
RET01 programme versionné/permissions, RET02 QR adhésion et carte pseudonyme + opt-out, RET03 reconnaissance QR/identifiant et caisse/prestation complète, RET04 cumul correct et réconciliation double soumission/hors-ligne, RET05 récompense/annulation/refus/révocation, RET06 CRM capture silencieuse facultative/segmentation/cadence, RET07 campagne/brouillon et dispatch simulé consentement/fréquence/opt-out, RET08 parrainage anti-abus et avis facultatif, RET09 multisite/app isolation/rapports et métriques exactes, RET10 UI/UX et accessibilité/intégrité/signature. Pour chaque famille décomposer tous écrans, états, rôles, site et pays, filtres, langues, thèmes, source vidéo, preuve de persistance, captures et vidéo de gestes, mesures API26/API35, erreurs/retry, redémarrage, concurrence et mode hors connexion, rollback par contre-écritures. Vérifier ledger/solde des deux côtés, historique réel vs fixture, absence de fuite PII dans logs/QR/notifications et échec inter-organisation/inter-site/inter-app. Rejouer uniquement ce qui change; preuve cumulative sur candidat exact. Toute indisponibilité externe (Wallet, service officiel, matériel, réception de notification) est distincte de la recette interne et ne doit pas être présentée comme livrée. Mise à jour CDC/prompt/continuité et kit APK versionné. Aucun test physique final avant APK officiel signé et refonte UI/UX intégrale prouvée sur même candidat.



## START-01 · Mandat coordonné du 29 décembre 2026 pour NAXA Services

Appliquer l’[addendum transversal START-01](../ADDENDUM_START01.md) à ce produit avec la clé `focus` = `naxa-services`. La décision du propriétaire à 07 h 21 valide la composition et les gestes de la référence 01. Utiliser les 23 calques alpha corrigés de la référence 02, sans fond de logo ni plaque ajoutée. La référence est identifiée. Toute mention antérieure de recherche du film ou d’attente de diffusion est ainsi résolue.

L’adaptation du standard de [Kiosko `fb0df3e9`](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/fb0df3e9444d60040b1b999cf3c91d03ced23cec) est désormais autorisée pour les 21 autres applications Android. Intégrer sur le candidat distinct de NAXA Services. Adapter le premier plan, la charte, la photo métier et l’ancrage réel d’accès. Conserver droits, langues, parcours et acquis spécifiques. Respecter le splash système, l’accès immédiat dès disponibilité, le mouvement réduit et l’absence de rejeu à la reprise. Plafonds de 464 ms sous Android 8 et 592 ms ensuite. Aucun délai imposé, aucune vidéo ni piste audio embarquée. Vérifier sur le même candidat les critères de l’addendum. Le succès de Kiosko ne qualifie pas les autres produits.

[Kit pilote privé](https://chatgpt.com/api/library/files/libfile_2a17a011da308191960ba8756381e8af/download) · SHA-256 `d6db7e97e261641737fda2fcae227558bbaa8f73bd2014d85620bc4c3e8504b9`.


### Décision de 08 h 01 · START-01 · 29 décembre 2026

**Le plafond et le tempo nominal passent à 1 500 ms pour toutes les versions Android.** Cette décision remplace uniquement les valeurs historiques de 464 et 592 ms de START-01. Conserver tous les autres gestes, la composition 01 et les calques alpha 02. Aucun délai minimal. L’accès reste immédiat dès que la session ou la destination est prête. Interrompre dès interaction, exploration tactile TalkBack, mouvement réduit, interruption ou rotation. Aucun rejeu à la reprise. Mesurer séparément le temps de démarrage du processus.

[Addendum canonique actualisé](../ADDENDUM_START01.md) · [Kit privé 1 500 ms](https://chatgpt.com/api/library/files/libfile_e3f34848ce48819198cd3841d5d4ecbd/download) · SHA-256 `67be40f1fd67a273fabfe492254b9fbc4a4bab35c0060ad903a1f5d44e3ccae6`. Vérifier sur chaque candidat la progression à l’horloge contrôlée et l’ouverture anticipée sur API 26 et 35.
