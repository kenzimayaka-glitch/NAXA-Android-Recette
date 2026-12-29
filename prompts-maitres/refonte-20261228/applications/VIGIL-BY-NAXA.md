# PROMPT MAÎTRE — Refonte immersive UI/UX Android VIGIL by Naxa

**Décision de marque du 24/12/2026 :** nom affiché et lanceur **VIGIL by Naxa** ; logo graphique **VIGIL** exclusivement. Aucun « by Naxa » dans le logo. Préserver les identifiants, les fonctionnalités, les droits, les tarifs et les preuves existantes. Référence graphique : [logo VIGIL officiel déposé](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b0933c715deb4664e193e6bb7d006a165cd7db57/docs/naxa-security/IMG-20261224-WA2248.jpg) (JPEG, blob 0dc9bafffe125d8bab4621e745cec8f0e6c3683b), monogramme V, œil et bouclier, bleu nuit et jaune ; charte à harmoniser avec le graphisme validé au moment de la refonte, sans régression de contraste.
22/12/2026 — Direction documentaire de référence pour le CDC V1.1. Aucun développement lancé.
## Audit de départ et réalité du candidat
Sources : [CDC V1.1](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/5109cc24c668072a7f7e4ed9c24f8410193f4bb2/docs/naxa-security/NAXA_SECURITY_CAHIER_DES_CHARGES_V1.1.md), [registre 181](REGISTRE_ECRANS_B1_B6.md), [registre 35 modules](GLOBAL_CLOSURE_REGISTER.md), [continuité](NAXA_SECURITY_CONTINUITE_2026-11-22.md), [code natif](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/tree/5109cc24c668072a7f7e4ed9c24f8410193f4bb2/apps/android/naxa-security/src/main).
Branche cumulative qa/security-patrol-readback-20261221, candidat exact 5109cc24c668072a7f7e4ed9c24f8410193f4bb2. [Run 50895588357](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/actions/runs/50895588357), job 157102617750 réussi : compilation et trois assertions de relecture de ronde. Ne prouve ni gestes, ni service hébergé ni équipement réel. Ancêtre 1baa4297dd75387bcbcc7dd2a505c38507e09b0e : [run 50849541956](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/actions/runs/50849541956), job 156942630667 compilation/3 fixtures notes incident, rendu/switch Compose sur émulateur ; B7 paramètres B1.15, recherche et navigation. 4 commits en avance, delta concerne SecurityNativeApi/Field, test patrol et workflow. Ne pas requalifier preuve antérieure si dépendance modifiée. Pas de mesure nouvelle ni exécution aujourd'hui.
Lecture statique de l'intégralité de 41 sources Kotlin : SecurityScreens possède 181 IDs uniques (Accueil 7, Surveillance 31, Alertes 35, Gestion 53, Profil 55). MainActivity : palette sombre fixe, cinq libellés avec initiales, sélection unique effacée au changement d'onglet, BackHandler ordinaire, listes catalogue et champs non raccordés ; pas cinq piles, Predictive Back, tiroir deux traits, ⋮ ou Edge-to-Edge prouvés. BusinessPanel superpose champs génériques, brouillons et composants métier. 118 destinations référencées par au moins un panneau hors catalogue (incluant formulaires déclaratifs/saisie locale), 63 sans référence supplémentaire trouvée ; ces chiffres ne sont PAS une couverture fonctionnelle. La session/site sont requis par composants natifs. Chaque route et sous-état est inventorié ci-dessous ; stocker ID même si design reconçu. Ne pas annoncer 181 rendus ou 181 routes autonomes fonctionnelles.
## Mandat métier et architecture des intentions
Posture Product Designer, architecte ERP/sécurité des personnes et locaux, Motion Designer, Android senior, accessibilité, privacy, QA indépendante. Priorité en situation réelle : information critique et action explicite immédiate, source et fraîcheur, périmètre, équipe et état de traitement. Jamais de preuve, de disponibilité, d'alerte, de contrôle d'accès ou de mise en sécurité artificiels. 35 modules du CDC V1.1 restent intacts, 181 entrées B1–B6 et chaque variante d'administration/terrain. V1.1 prime sans modifier tarifs ou quotas ; formulaires existants Essentiel/Business/Professional ne prouvent pas droit ni paiement. Conserver FR, EN et Fulfulde ff-CM complets et relus par personnes compétentes (urgence messages préapprouvés, aucun texte IA dynamique utilisé comme alarme).
Charte proposée : blanc #FFFFFF, bleu nuit #0B1426 (dominant en sombre), cyan pétrole #197B8C (variante sombre #69D1DC). Cinq secondaires : vert #23744F confirmé, ambre #A96008 attente, rouge #C32C3D urgence avérée/refus, violet #6956AF comparaison, gris ardoise #526171 neutre/ancien. Variantes accessibles, rouge réservé état critique réel et différencié du refus, couleur + libellé + icône. Conserver emblème officiel s'il est disponible ; apps/web/naxa-security/public/icon.svg repéré, vérifier provenance et contenu avant adaptation Android sans modification de logo. Photos complémentaires HD : poste de contrôle non sensible, agent en uniforme autorisé, écran fictif anonymisé non présenté comme réel, parking/site générique, travailleur en ronde, checkpoint/badge, appareils et installation autorisée, maintenance, accueil visiteurs, équipe professionnelle. Ne jamais publier matériel réel/configuration confidentielle/plan d'accès comme visuel.
5 onglets existants validés pour organisation : Accueil (supervision et indicateurs, sites), Surveillance (vidéo, carte actifs autorisés, appareils et EDGE), Alertes (incidents, SOS, incendie, anomalies), Gestion (présence/rondes/visiteurs/ERP/maintenance), Profil (IAM, support, offre, paramètres, intégrations et preuves selon droit). Reconcevoir chaque onglet par rôle et abonnement, aucun accès interdit pour remplir grille, accès publics et écran verrouillé hors barre. Agent terrain : ronde affectée, prochain checkpoint, situation et brouillon ; opérateur : alertes et source ; chef site : planning/présence/revue ; installateur : uniquement équipements et opérations confiées ; responsable ERP : contrat/budget/équipe/rapports ; admin et auditeur séparation ; promoteur/multisite : contexte site et consolidation autorisés. Aucun chevauchement de droits entre tenants.
## Parcours sensibles et maquettes cibles
IAM : splash → connexion → création/récupération selon droit → PIN local si prévu → site autorisé → rôle/droits/profil → expiration/revocation et retour. Liste/tablette → fiche claire ; aucune donnée ancien site. Vidéo/média : wall → filtre → flux autorisé → détail → historique/export/consentement ; état non configuré, refus, hors ligne, source dégradée, lecture/revocation. Ne jamais enregistrer, capturer, diffuser ou partager implicitement. Conserver protections de capture et médias privés. Commandes PTZ, porte, sirène, incendie, diffusion et commande distante selon CDC : seulement existence d'action autorisée et statut; aucune recette en commande réelle sans installateur, procédure approuvée, double validation si requise et preuve exacte autoritative. Ne pas simuler issue physique, ne pas inventer de fonctionnalité de neutralisation protection. Système local indépendant, alarme jamais retardée par motion, escalade et acquittement distincts de résolution. Les écrans de feu/fumée/environnement distinguent alarme réelle, préalerte, défaut, inconnu et test ; source horodatée, rôle, limites de données ; plan privé et alternative texte. IA Security : signalement expliqué, source, confiance, revue humaine, aucun statut critique inventé ni action autonome. 
Rondes : planifier → affecter → checkpoints ordonnés → exécuter/checkpoint selon canal approuvé → anomalie/retour → rapport → relecture et revue. Trois assertions existantes à préserver ; séparer checkpoint déclaré, reçu et vérification matérielle. Carte et présence : GPS uniquement autorisé/consenti, précision/ancienneté, hors ligne et permissions ; aucune trajectoire extrapolée ni identité diffusée. Présence QR/GPS/NFC/RFID/BLE/manuelle selon contrat, rapprochement atomique, horaires, absence, overtime et revue séparés. Visiteurs : arrivée/autorisation → preuve badge/QR exact → sortie/annulation/relecture; pas d'ouverture sur scan seul ; véhicules analogues ; SOS : bouton explicite et voie de secours indépendante du réseau, réception réelle distincte de déclaration, protocole approuvé. 
ERP : portefeuille → client → contrat, planning/vacations, affectation/remplacement, heures, intervention et maintenance, inventaires et pièces, fournisseurs/partenaires et licences, coûts engagement budget vs paiement, révisions et journal. Aucun montant fictif : reçu unique et réel, facture vs engagement, droits pro. Pilotage : disponibilité, retard, rondes réalisées, présence, alertes et incidents, occupation, entretien, coûts réels, périodes/sites et drill-down, courbe historique, anneau répartition et jauge objectifs définis. Support : accès réel, dossier et pièces, ticket, SLA, consentement livecare audio/vidéo/partage écran ; paramètres et règles provider non configurés signalés. Audit/preuves : consultation/partage sécurisé, empreinte, rétention, legal hold, droits, restauration et conflit, pas d'accès interdit aux documents. 
## Matrice exhaustive — obligations CDC conservées et réserve existante
La table ci-dessous est reprise du registre de fermeture, état historique non requalifié, et gouverne tous écrans cibles.
| Module | Bulk | Socle / preuve disponible | Conditions de sortie encore ouvertes | Dépendances |
|---|---:|---|---|---|
| NS-01 Core IAM | 3 | Organisation/site/roles et RLS existants | Identity V2 : alias unique, code initial, rotation, révocation, session Web/native et comptes QA distincts | IAM, hébergement |
| NS-02 Vidéo | 4 | Grant média scoped et révocation, pas de transport | Flux réel, enregistrement, recherche, lecture et export autorisé, expiration/retrait | Transport média, matériel |
| NS-03 Audio | 4 | Média autorisé et consentement partiels | Interphonie, écoute/parole avec consentement, interruption et audit réel | Transport média, matériel |
| NS-04 GPS | 4 | Historique actifs, zones et suspension | Consentement personnes, précision, perte signal, permission, géofence, native/offline | Matériel GPS, politique données |
| NS-05 Présence | 1 | QR, pointeur guidé, revue, overtime et bilan collectif | Convergence QR/GPS/manuels atomique, règles RH et calculs validés, badge/NFC/BLE, recette native et distante | Matériel, règles RH, hébergement |
| NS-06 Rondes | 1 | Séquence, remplacement, anomalies, revue administrative | Checkpoint QR/NFC/BLE/GPS réel, déviation/assistance, offline, preuve liée et rapport signé | Matériel, identité, stockage |
| NS-07 Accès | 4 | Registre et autorisations déclaratives | Contrôleur certifié, droit effectif révocable, preuve d'état, sortie de secours indépendante | Matériel, installateur |
| NS-08 Alarmes | 4 | Cycle incident/alarme, ack et escalade logique | Alarme locale autonome, sirène, panne réseau et sabotage, état réel sans désactivation de protection | Matériel, installateur |
| NS-09 Commandes distantes | 4 | Contrats et diagnostic autorisé | Double validation, anti-rejeu, expiration et preuve d'exécution réelle, fail-safe indépendant | Matériel, EDGE, installateur |
| NS-10 IA sécurité | 4 | Corrélation et revue humaine candidates | Modèle validé sur corpus autorisé, métriques erreurs, supervision humaine et limites | Corpus, modèle, budget IA |
| NS-11 Incendie | 4 | Accusés et données de source, pas de certification | Centrale compatible, détection réelle et autonomie locale, essais par technicien qualifié | Centrale, installateur, sécurité incendie |
| NS-12 Environnement | 4 | Seuils et instantanés | Capteurs calibrés, qualité mesure, alerte réelle, pertes de signal et historique | Capteurs, installateur |
| NS-13 Visiteurs | 1 | Passage, code unique, annulation/sortie et occupation E2E | Hôte/zone/badge, expiration, registre natif, contrôle matériel autorisé | Identité, matériel |
| NS-14 Véhicules | 1 | Entrée/sortie, annulation et reporting E2E | Flotte autorisée, parking/zone, alertes inconnus, matériel et GPS | Matériel, GPS |
| NS-15 SOS | 4 | Déclarations internes et journal | Escalade et accusés réels, homme à terre, procédure de secours et essais | Notification, matériel, protocole secours |
| NS-16 Incidents | 1 | Cycle non-P1, notes/preuves, accusé administratif P1 | Qualification/escalade P1 selon protocole approuvé, notifications et preuve de résolution, sources liées | Protocole P1, notifications |
| NS-17 Control 360 | 4 | Instantané multisite et agrégats | Flux supervisés, cohérence multi-org, fraîcheur, dégradations et charge réelle | EDGE, flux, hébergement |
| NS-18 EDGE | 4 | Spool et vérification virtuelle | Identité gateway, transport authentifié, panne/reconnexion, matériel et autonomie locale | Matériel, certificats, hébergement |
| NS-19 Compatibilité | 4 | Inventaire et provision déclarative | Matrice modèles/firmware, essais réels et preuve par configuration, aucun badge certifié sans test | Catalogue, appareils, installateurs |
| NS-20 Maintenance | 1 | Ordre, revue, coûts, catalogue, prochain entretien | Récurrence configurée, déduplication, licences/fin support, disponibilité équipements | Catalogue matériel, politique entretien |
| NS-21 ERP | 1 | Registres, planning, remplacement, affectation, lien contractuel | Recettes budgets/engagements, équipe multi-agent, coûts réels, remplacement lié atomique, droits Professional | Entitlements, My NAXA, hébergement |
| NS-22 Reporting | 1 | Site/org, CSV, occupation et bilan RH | Recette consolidation overtime, sources exhaustives, exports et native, contrôle de charge | Hébergement, sources, formats |
| NS-23 Abonnements | 3 | Plans et allocation selon reçu, rapprochement local | Quotas et droits effectifs par plan, extensions, expiration et cas de renouvellement réels | Arbitrages tarifs/quotas, My NAXA |
| NS-24 Paiements | 3 | Reçu fournisseur requis, allocation isolée | Orange/MTN/banque, rapprochement et déduplication réels, factures et litiges | Fournisseurs, comptes receveurs |
| NS-25 Livecare | 3 | Tickets, agent, pièces et FAQ E2E | Agent réel connecté, notification, audio/vidéo/écran consentis, SLA | Support, transport, hébergement |
| NS-26 Notifications | 3 | Intentions et consentement | Réception réelle push/SMS/mail/WhatsApp, désabonnement et suivi erreurs | Fournisseurs, configuration |
| NS-27 Assistant IA | 3 | Aide/FAQ et parcours partiels | Modèle et corpus autorisé, réponses fondées, refus hors périmètre, évaluation qualité | Corpus, fournisseur, budget |
| NS-28 Langues | 3 | Navigation FR/EN et Fulfulde partiel | Toutes chaînes Web/native, formulaires/erreurs, revue humaine Fulfulde | Traducteurs, corpus |
| NS-29 Administration | 2 | Administration site et délégation partielle | Configuration centrale versionnée, révocation et contrôles de séparation des tâches | IAM, My NAXA |
| NS-30 Audit | 2 | Journaux, accès, export et rétention | Traçabilité exhaustive, détection altération, rétention légale et export distant testé | Stockage, politique rétention |
| NS-31 Stockage/preuves | 2 | Intégrité, partage/retrait et legal hold E2E | Stockage privé hébergé, contrôle octets, clés, conservation/effacement et accès réel | Stockage, politique données |
| NS-32 Offline/sync | 3 | Outbox et validation de préférences, EDGE spool | Queue native/Web durable et chiffrée, conflits, dédoublonnage, sync réelle sans action physique fictive | IAM, hébergement, matériel |
| NS-33 Intégrations | 3 | Frontières et révocation candidates | API famille authentifiée, scope, révocation et preuve aller-retour My NAXA | Identité, autres apps |
| NS-34 Backup/recovery | 2 | Restauration synthétique historique PASS | Corriger dernier écart fingerprint, preuve upgrade courant, restauration hébergée isolée, RPO/RTO et stockage | Environnement QA, politique reprise |
| NS-35 Partenaires | 2 | Registre, validité et révision | Rôles tiers réels, cycle contrat/fin de droits, accès limité, preuves habilitations | IAM, partenaires, arbitrages |

## Registre intégral des destinations existantes / futures cibles
| ID | Destination (libellé source, à éditorialiser) | Onglet | Présence statique de panneau, pas de preuve |
|---|---|---|---|
| B1.01 | Splash Screen | Profil | Catalogue/champs seulement |
| B1.02 | Bienvenue | Profil | Catalogue/champs seulement |
| B1.03 | Connexion | Profil | Catalogue/champs seulement |
| B1.04 | Création de compte | Profil | Catalogue/champs seulement |
| B1.05 | Récupération de compte | Profil | Catalogue/champs seulement |
| B1.06 | Configuration PIN | Profil | Catalogue/champs seulement |
| B1.07 | Déverrouillage | Profil | Catalogue/champs seulement |
| B1.08 | Configuration initiale | Profil | Catalogue/champs seulement |
| B1.09 | Sélection d’espace | Profil | Catalogue/champs seulement |
| B1.10 | Organisations | Profil | Catalogue/champs seulement |
| B1.11 | Sites et bâtiments | Profil | Catalogue/champs seulement |
| B1.12 | Utilisateurs | Profil | Catalogue/champs seulement |
| B1.13 | Rôles et permissions | Profil | Catalogue/champs seulement |
| B1.14 | Profil | Profil | Catalogue/champs seulement |
| B1.15 | Paramètres | Profil | Catalogue/champs seulement |
| B1.16 | Langues | Profil | ModuleRules |
| B1.17 | Abonnements | Profil | BusinessPanel, OperationalPanel, NativeBilling |
| B1.18 | Comparateur d’offres | Profil | BusinessPanel, OperationalPanel, NativeBilling |
| B1.19 | Extensions | Profil | Catalogue/champs seulement |
| B1.20 | Paiements | Profil | ModuleRules, NativeBilling |
| B1.21 | Historique financier | Profil | NativeBilling |
| B1.22 | Renouvellement | Profil | NativeBilling |
| B1.23 | Sessions et appareils | Profil | Catalogue/champs seulement |
| B1.24 | Synchronisation | Profil | Catalogue/champs seulement |
| B1.25 | CGU et confidentialité | Profil | Catalogue/champs seulement |
| B2.01 | Video Wall | Surveillance | NativeMedia |
| B2.02 | Direct caméra | Surveillance | ModuleRules, NativeMedia |
| B2.03 | Contrôle PTZ | Surveillance | Catalogue/champs seulement |
| B2.04 | Enregistrements | Surveillance | NativeMedia |
| B2.05 | Chronologie vidéo | Surveillance | NativeMedia |
| B2.06 | Clips vidéo | Surveillance | Catalogue/champs seulement |
| B2.07 | Export vidéo | Surveillance | Catalogue/champs seulement |
| B2.08 | Favoris | Surveillance | Catalogue/champs seulement |
| B2.09 | Programmation | Surveillance | Catalogue/champs seulement |
| B2.10 | Centre audio | Surveillance | ModuleRules, NativeMedia |
| B2.11 | Écoute audio | Surveillance | NativeMedia |
| B2.12 | Interphonie | Surveillance | Catalogue/champs seulement |
| B2.13 | Diffusion sonore | Surveillance | Catalogue/champs seulement |
| B2.14 | Inventaire des appareils | Surveillance | NativeProvision |
| B2.15 | Ajout d’équipement | Surveillance | NativeProvision |
| B2.16 | Découverte réseau | Surveillance | Catalogue/champs seulement |
| B2.17 | Fiche équipement | Surveillance | NativeProvision |
| B2.18 | Configuration des connecteurs | Surveillance | NativeProvision |
| B2.19 | Catalogue de compatibilité | Surveillance | Catalogue/champs seulement |
| B2.20 | Vérification de compatibilité | Surveillance | ModuleRules |
| B2.21 | Centre NAXA EDGE | Surveillance | ModuleRules, NativeProvision |
| B2.22 | Installation EDGE | Surveillance | NativeProvision |
| B2.23 | Diagnostic réseau | Surveillance | Catalogue/champs seulement |
| B2.24 | Configuration du stockage vidéo | Surveillance | Catalogue/champs seulement |
| B2.25 | Santé des flux | Surveillance | NativeControl |
| B3.01 | Accueil Control 360 | Accueil | NativeCaseReport, NativeControl |
| B3.02 | Supervision multisite | Accueil | ModuleRules, NativeCaseReport, NativeControl |
| B3.03 | Centre d’alertes | Alertes | NativeAlarm, NativeControl |
| B3.04 | Détail d’alerte | Alertes | NativeAlarm |
| B3.05 | Alertes critiques | Alertes | NativeAlarm |
| B3.06 | Escalade | Alertes | NativeAlarm |
| B3.07 | Intrusion | Alertes | ModuleRules, NativeAlarm |
| B3.08 | Sabotage | Alertes | NativeAlarm |
| B3.09 | Centre des alarmes | Alertes | NativeAlarm |
| B3.10 | Actions distantes | Alertes | Catalogue/champs seulement |
| B3.11 | Confirmation de commande | Alertes | Catalogue/champs seulement |
| B3.12 | Historique des commandes | Alertes | Catalogue/champs seulement |
| B3.13 | Centre fumée | Alertes | Catalogue/champs seulement |
| B3.14 | Centre incendie | Alertes | Catalogue/champs seulement |
| B3.15 | Zones incendie | Alertes | Catalogue/champs seulement |
| B3.16 | Fiche détecteur | Alertes | Catalogue/champs seulement |
| B3.17 | Préalertes fumée | Alertes | Catalogue/champs seulement |
| B3.18 | Alarmes incendie | Alertes | Catalogue/champs seulement |
| B3.19 | Plan de bâtiment | Alertes | Catalogue/champs seulement |
| B3.20 | Chronologie incendie | Alertes | Catalogue/champs seulement |
| B3.21 | Tests et maintenance incendie | Alertes | Catalogue/champs seulement |
| B3.22 | Centre environnemental | Alertes | ModuleRules, NativeControl |
| B3.23 | IA Security | Alertes | ModuleRules |
| B3.24 | Zones intelligentes | Alertes | Catalogue/champs seulement |
| B3.25 | Corrélation des événements | Alertes | Catalogue/champs seulement |
| B3.26 | Analyse des alertes IA | Alertes | Catalogue/champs seulement |
| B3.27 | Centre des incidents | Alertes | OperationalPanel |
| B3.28 | Dossier incident | Alertes | OperationalPanel, NativeCaseReport |
| B3.29 | Intervention | Alertes | NativeCaseReport |
| B3.30 | Clôture d’incident | Alertes | NativeCaseReport |
| B4.01 | Carte générale GPS | Surveillance | NativeTracker |
| B4.02 | Localisation individuelle | Surveillance | NativeTracker |
| B4.03 | Historique des déplacements | Surveillance | NativeTracker |
| B4.04 | Geofencing | Surveillance | NativeTracker |
| B4.05 | Alertes GPS | Surveillance | NativeTracker |
| B4.06 | Gestion des traceurs | Surveillance | NativeTracker |
| B4.07 | Centre de présence | Gestion | NativePresence |
| B4.08 | Pointage | Gestion | BusinessPanel, NativePresenceExceptions |
| B4.09 | Pointage QR | Gestion | NativePresenceQr |
| B4.10 | Pointage GPS | Gestion | BusinessPanel |
| B4.11 | Pointage NFC/RFID/BLE | Gestion | Catalogue/champs seulement |
| B4.12 | Historique de présence | Gestion | NativePresence, NativePresenceExceptions |
| B4.13 | Anomalies de pointage | Gestion | NativePresence, NativePresenceExceptions, NativeField |
| B4.14 | Centre des rondes | Gestion | NativeField |
| B4.15 | Création de ronde | Gestion | NativeField |
| B4.16 | Checkpoints | Gestion | NativeField |
| B4.17 | Exécution d’une ronde | Gestion | NativeField |
| B4.18 | Anomalies de ronde | Gestion | NativeField |
| B4.19 | Rapport de ronde | Gestion | NativeField |
| B4.20 | Centre de contrôle d’accès | Gestion | NativeVisitorPass |
| B4.21 | Profils d’accès | Gestion | ModuleRules, NativeCatalog |
| B4.22 | Badges et identifiants | Gestion | NativeCatalog, NativeVisitorPass |
| B4.23 | Journal des accès | Gestion | NativeField |
| B4.24 | Centre des visiteurs | Gestion | NativeVisitorLifecycle, NativeField |
| B4.25 | Enregistrement visiteur | Gestion | ModuleRules, NativeVisitorLifecycle, NativeField, NativeVisitorPass |
| B4.26 | QR visiteur | Gestion | NativeVisitorLifecycle, NativeVisitorPass |
| B4.27 | Centre des véhicules | Gestion | NativeVisitorLifecycle, NativeField |
| B4.28 | Fiche véhicule | Gestion | ModuleRules, NativeVisitorLifecycle, NativeField, NativeVisitorPass |
| B4.29 | Accès véhicules | Gestion | NativeVisitorLifecycle, NativeField, NativeVisitorPass |
| B4.30 | Centre SOS | Alertes | ModuleRules, NativeField |
| B4.31 | Travailleur isolé | Alertes | Catalogue/champs seulement |
| B4.32 | Sécurité personnelle | Alertes | Catalogue/champs seulement |
| B4.33 | Historique SOS | Alertes | NativeField |
| B5.01 | Dashboard ERP | Gestion | NativeCaseReport |
| B5.02 | Portefeuille clients | Gestion | NativeCatalog |
| B5.03 | Fiche client | Gestion | NativeCatalog |
| B5.04 | Gestion des contrats | Gestion | NativeCatalog |
| B5.05 | Gestion des équipes | Gestion | NativeCatalog |
| B5.06 | Fiche collaborateur | Gestion | NativeCatalog |
| B5.07 | Planning | Gestion | NativeField |
| B5.08 | Affectations | Gestion | ModuleRules, NativeField |
| B5.09 | Permutations et remplacements | Gestion | NativeField |
| B5.10 | Suivi des heures | Gestion | NativePresence, NativePresenceExceptions, NativeField |
| B5.11 | Centre des interventions | Gestion | OperationalPanel, NativeField |
| B5.12 | Ordres de travail | Gestion | OperationalPanel, NativeField |
| B5.13 | Calendrier des interventions | Gestion | NativeField |
| B5.14 | Inventaire des actifs | Gestion | NativeCatalog |
| B5.15 | Fiche actif | Gestion | NativeCatalog |
| B5.16 | Maintenance préventive | Gestion | OperationalPanel, NativeField |
| B5.17 | Maintenance corrective | Gestion | OperationalPanel, NativeField |
| B5.18 | Diagnostic des appareils | Gestion | NativeField |
| B5.19 | Garanties et licences | Gestion | NativeCatalog |
| B5.20 | Pièces et consommables | Gestion | NativeCatalog |
| B5.21 | Fournisseurs | Gestion | NativeCatalog |
| B5.22 | Installateurs | Gestion | NativeCatalog |
| B5.23 | Partenaires | Gestion | ModuleRules, NativeCatalog |
| B5.24 | Contrats de maintenance | Gestion | NativeCatalog |
| B5.25 | Documents | Gestion | Catalogue/champs seulement |
| B5.26 | Coûts opérationnels | Gestion | Catalogue/champs seulement |
| B5.27 | Budgets et engagements | Gestion | Catalogue/champs seulement |
| B5.28 | Rapports de sécurité | Gestion | ModuleRules, NativeCaseReport |
| B5.29 | Rapports de présence | Gestion | NativePresence, NativeCaseReport |
| B5.30 | Rapports techniques | Gestion | NativeCaseReport |
| B5.31 | Analyse multisite | Accueil | NativeCaseReport |
| B5.32 | Indicateurs de pilotage | Accueil | NativeCaseReport |
| B5.33 | Centre des exports | Accueil | NativePresence, NativeCaseReport |
| B5.34 | Assistant IA | Accueil | ModuleRules |
| B5.35 | Recommandations IA | Accueil | Catalogue/champs seulement |
| B6.01 | Centre de notifications | Alertes | ActivityInbox |
| B6.02 | Préférences de notifications | Alertes | ModuleRules, ActivityInbox |
| B6.03 | Configuration des escalades | Alertes | Catalogue/champs seulement |
| B6.04 | Centre Livecare | Profil | NativeCaseReport |
| B6.05 | FAQ | Profil | Help |
| B6.06 | Chatbot | Profil | Help |
| B6.07 | Livechat humain | Profil | NativeCaseReport |
| B6.08 | Appel audio | Profil | Catalogue/champs seulement |
| B6.09 | Appel vidéo | Profil | Catalogue/champs seulement |
| B6.10 | Partage d’écran | Profil | Catalogue/champs seulement |
| B6.11 | Création de ticket | Profil | ModuleRules |
| B6.12 | Suivi des tickets | Profil | NativeCaseReport, NativeSupportAttachments |
| B6.13 | Historique support | Profil | NativeCaseReport, NativeSupportAttachments |
| B6.14 | Satisfaction client | Profil | NativeCaseReport, NativeSupportAttachments |
| B6.15 | Administration centrale | Profil | NativeSupportRoster |
| B6.16 | Administration des comptes | Profil | ModuleRules, NativeSupportRoster |
| B6.17 | Administration commerciale | Profil | NativeBilling |
| B6.18 | Administration technique | Profil | Catalogue/champs seulement |
| B6.19 | Journal d’audit | Profil | ModuleRules, NativeAudit |
| B6.20 | Historique des consultations | Profil | NativeAudit |
| B6.21 | Sécurité des sessions | Profil | Catalogue/champs seulement |
| B6.22 | Centre des preuves | Profil | ModuleRules, NativeEvidenceInventory |
| B6.23 | Partage sécurisé | Profil | NativeEvidenceShare |
| B6.24 | Politique de conservation | Profil | Catalogue/champs seulement |
| B6.25 | Gestion du stockage | Profil | NativeEvidenceInventory, NativeEvidencePolicy |
| B6.26 | Centre de sauvegarde | Profil | Catalogue/champs seulement |
| B6.27 | Restauration | Profil | ModuleRules |
| B6.28 | Applications connectées | Profil | NativeProvision |
| B6.29 | Autorisations d’intégration | Profil | NativeProvision |
| B6.30 | Journal des intégrations | Profil | NativeAudit |
| B6.31 | Confidentialité des données | Profil | Catalogue/champs seulement |
| B6.32 | Diagnostic système | Profil | Catalogue/champs seulement |
| B6.33 | Versions et mises à jour | Profil | Catalogue/champs seulement |

Chaque ID nécessite maquettes individuelles, toutes variantes selon le parcours et les droits; les 63 entrées purement génériques sont des constructions UX métier à qualifier, pas un crédit de preuve. Les 118 autres doivent auditer le service effectif puis préserver ou compléter. Toute nouvelle destination découverte ajouter un ID stable sans retirer les 181 ni les 35 modules. 

## Mandat de reprise et non-régression
Document directeur gelé, aucun code, recette, déploiement, dépense ni migration pendant cette passe. À l'ordre de reprendre : repartir du dernier candidat vérifié, ne jamais utiliser l'ancienne interface comme référence esthétique, ergonomique ou organisationnelle ; préserver contrats métier, droits, moteur, stockage, composants qualifiés et preuves équivalentes. Auditer avant de réutiliser ; adapter les briques compatibles de NAXA+, Loyable, GrillaD, ZippLe, Services et BootiK (filiation précise [Campus §58.1](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b781a20b/docs/apps/campus237/PROMPT_MAITRE_UI_UX_ANDROID_CAMPUS237.md)). Un fichier ou test de compilation ne prouve pas le métier. Android Kotlin, Compose, Material 3, Navigation 3 compatible SDK, vrais gestes système, Edge-to-Edge, thème clair/sombre, état collecté par cycle de vie, liens entrants protégés, pas WebView/PWA ni Web retouché. Conserver exclusion, paramètres et contrats validés. Maquetter toutes les destinations et leurs états, storyboards avant code, répartir conception/raccordement/recettes parallèles sur une seule branche QA sans main, production, services payants ni action réelle. Contrôler, analyser famille de causes, corriger, relancer, avancer sur autres lots pendant tests, jusqu'à une seule livraison cumulée avec preuves, pas un APK partiel.

## Système visuel, navigation et mouvement
Manrope si compatible avec tous glyphes, fallback testé sans perte d'accents ni ligatures, échelle hiérarchique, nombres tabulaires et unités. Tokens de typographie, espacements, couleur, contraste, élévation, radius, motion : 80–180 ms pressé, 150–250 ms sélection, 250–450 ms changement d'écran, maximum 600 ms pour geste non bloquant. Réduction d'animations conserve données/actions; cibles 48 dp, TalkBack ordonné, texte 200 % sans troncature, clavier/IME, rotation et restauration, contraste AA vérifié; tables à alternative linéaire. Tiroir natif deux traits asymétriques (supérieur plus long), menu ⋮ vertical ancré en haut à droite si actions disponibles, authentique barre d'état Android heure/réseau/batterie/pourcentage si activé, contenu et scroll derrière celle-ci avec insets de sécurité; jamais de faux statut système. Icônes fonctionnelles accessibles et libellés stables. Exactement cinq onglets inférieurs métier autorisés sans demander Mayak ; une pile par onglet, filtre/scroll/brouillon conservés, double appui sans mutation, auto-resélection déterminée. Predictive Back système : aperçu destination réelle suit geste, annulation à mi-geste, validation au relâchement, clavier/tiroir/panneau/dialogue et brouillon non enregistré, aucun effet métier avant validation. Formulaires et actions secondaires en sheets/dialogues ancrés ; gestures sans conflit système, focus retour. Splash identitaire rapide sans délai artificiel, tiroir lié au doigt et voile progressif, scroll fluide avec effacement/repli d'un hero ou barre contextuelle utile ; parallaxe légère uniquement éditoriale. Transitions Shared Element/Bounds pour objet commun, Shared Axis si progression, container transform si fiche née d'une ligne, Fade Through si changement de contexte. Retours réversibles, interruption sans saut, orientation et états au retour. Aucun retard artificiel pour animer une alerte.
### UNSLOP exhaustif
Appliquer [UNSLOP transversal](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b781a20b/docs/PROMPT_MAITRE_TRANSVERSAL_UNSLOP_ANDROID.md) et toute la section anti-générique des prompts sources. Interdire contours détourés/halos/autocollants, flèches décoratives en cartes, chevrons de parcours sans fonction, flèche retour systématique (sortie explicite si nécessaire et retour système), cartes imbriquées, mosaïque de tuiles/icônes carrés pastel, badges et arrondis automatiques, dégradés/blobs/verre/néon/ombres gratuites, fausses statistiques, confettis, bannières commerciales et textes IA interchangeables (« Gérez tout en un clic »), sous-titres redondants, jargon API et ID brut au premier plan, formes répétés « grand titre + trois cartes ». Conserver focus, limites de champs nécessaires, icônes tri/accès/action réelle, alerte importante, photos naturelles et contours fonctionnels. Un écran technique ne doit pas révéler secrets. Écriture courte : motif exact et action réelle, « Connexion requise », « Lecture indisponible », « En attente d'envoi », « Refusé : site non autorisé » selon le fait établi ; jamais « succès » sur simulation. Contrôle chaque langue, état, action et notification.
### Statistiques animées et colorées, uniquement valeurs authentiques
Titre, unité, période, périmètre, source/fraîcheur d'abord, valeur et légende accessibles immédiatement. 1 compteur chiffres tabulaires 180–350ms ; 2 jauge linéaire depuis valeur précédente avec seuil 300–500ms ; 3 arc circulaire horaire depuis haut 400–600ms ; 4 semi-cercle/échelle à seuils stables 300–500ms ; 5 volume/liquide facultatif 400–600ms, vague s'arrête ; 6 segments réels 180–300ms ; 7 courbes tracées et données manquantes en rupture 350–600ms ; 8 sparkline avec sens métier 180–300ms ; 9 histogramme depuis origine fixe 250–450ms ; 10 barres empilées avec parts et total 300–500ms ; 11 secteurs balayés, pas 3D 400–600ms ; 12 anneaux avec total/segment 400–600ms (pas confondre répartition/objectif) ; 13 calendrier heatmap avec zéro vs inconnu 250–450ms ; 14 stepper progresse seulement après fait relu 200–350ms ; 15 timeline chronologique horodatée, scroll stable 200–350ms ; 16 attente avec skeleton taille fixe, reprise, confirmation réelle ; 17 ouverture carte, statut et légende puis tracés connus ; 18 marqueurs réels, interpolation seulement entre deux points fiables sans trajet fictif, signaler position ancienne, recentrage explicite, pas de caméra forcée et alternative texte. Ne pas utiliser tous les effets sur toute page : registre des raisons. Valeurs immédiates pour montants, urgence, sécurité et états critiques. Mouvement à visibilité, pas à chaque recomposition; conservation de la valeur précédente, légendes, filtres et historique; zéro/inconnu/non autorisé/non applicable distincts. Couleur+texte+icône, série stable, pas de rouge arbitraire.
### Images HD
Utiliser prioritairement les photos autorisées du compte ChatGPT et ressources compatibles de FAMILLE-NAXA, avec manifeste asset, source, hachage/licence, qualité et affectation de destination. Ne pas attribuer une photo stock à un vrai client; aucune photo identifiable d'une personne protégée, preuve, plan, badge, écran de surveillance, site ou document confidentiel. Images authentiques au Cameroun : éditorial seulement si utile, 30–45 % hero si découverte; tâche terrain/données sensibles priment. Décliner clair/sombre et recadrage sans détourage artificiel. Images manquantes : demander un pack HD groupé, proposer illustration explicitement signalée ou surface native; ne pas bloquer conception indépendante. Aucun téléchargement ou création payante.
### Qualification et vert autonome
Registre destination × route × rôle/site × état × langue × thème × geste × donnée × autorité × vidéo/asset × maquette × candidat × recette × preuve. États initiaux, session restaurée, vide, loading, ancien, erreur, refus, conflit, hors ligne, reprise, annulation et succès relu ; rôle absent, changement site/session, réponse tardive, rotation, restart, langue et texte agrandi, TalkBack, réduction mouvement, contrôles tactiles, insets, liens directs et notifications, 5 piles et Predictive Back, anti-slop; vidéo d'interaction obligatoire pour motion, captures clair/sombre, mesure réelle vitesse/frames; actions doivent se persister et être relues. Contre-audit contradiction : test négatif doit échouer si critère absent ; ne pas promouvoir une fixture, un rendu statique ou un endpoint / une liste en couverture exhaustive. Vert vérifié = tout exécuté sur candidat identifié. Vert autonome physique = tout logiciel et preuves accessibles complets, seule vérification matériel réelle est explicitement à faire en fiche groupée; pas d'extension à manque d'accès, de compte, service, source métier ou preuve. Ouvert tant qu'un travail accessible manque ; préserver statuts de qualification et réserver test physique réel après construction complète. Ne jamais autoriser commande matérielle, paiement réel, export sensible, mutation hébergée ou diffusion extérieure comme effet de maquette.

## 24 références de finalité — observations vérifiables
[Campus §58.2](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b781a20b/docs/apps/campus237/PROMPT_MAITRE_UI_UX_ANDROID_CAMPUS237.md) : 91 fichiers (79 bibliothèque +12 GitHub), 24 contenus uniques, planches horodatées, PDF Campus237-Preuves-references-video-20261222 SHA256 7ea1f12006b200086db44cbfcd14e6ff44685b7cefe197683cab1ff712e671aa. Preuves antérieures de visualisation, non qualification Security. 
| Référence / empreinte | Durée s | Passage observé | Finalité et interdiction |
|---|---:|---|---|
| 01 Build the Pizza, G, 2eda44aa93de | 13,539 | 0–2 grille/options/prix; 2–9,5 composition progressive; 10,5–13 anneau/fin | Composer fiche intervention, checkpoint, pièces de preuve, récapitulatif réel; pas de 3D ni flamme. |
| 02 Clic Droit (10 animations), G, caf1325dd357 | 43,818 | 4–6 cœur; 7–9 toggle; 10–13 segment; 14–16 recherche; 17–20 menu; 21–24 skeleton; 25–28 morph progression; 29–34 maintien; 35–38 hover magnétique; 39–41 slider incliné | Favori caméra si autorisé; toggle préférences, segments site/période, recherche alerte, menu ancré, skeleton; morph upload réel, maintien facultatif sur brouillon seulement, aucun hover tactile, slider seulement pour valeur non critique. |
| 03 Code & Chill OTP, G+L, 002723cfc6c5 | 5,412 | 0,45–2,25 saisie; 2,71–4,06 anneau; 4,51–4,96 convergence | Code d'accès/OTP uniquement si IAM l'autorise, feedback après réponse, aucun anneau de validation avant autorité. |
| 04 Liquid Login, G+L, 35ea669fda52 | 5,226 | 0,44 connexion; 1,74–3,05 passage inscription; 4,36 inverse | Connexion/création/récupération avec clavier et retour, aucun raccourci d'identité. |
| 05 Delete, G+L, c48e7be84cca | 9,081 | 1,51–3,78 lettres vers corbeille; 5,3–7,57 variante | Suppression d'un brouillon local après validation; jamais preuve, historique, incident ou enregistrement supprimé décorativement. |
| 06 Dark Mode, G+L, 3466a38679cc | 18,554 | 0–4,64 splash; 7,73 compte; 9,28–10,82 transition; 12,37–15,46 inverse | Clair/sombre et écran de contrôle; alerte reste lisible, sécurité non interrompue. |
| 07 Live Tracking, G+L, bc4a220f3790 | 20,412 | 1,7 liste; 3,4 chargement; 5,1 carte/frise; 11,91–17,01 progression | Carte site/rondes/vehicules et frise checkpoint réellement relue; jamais recenser position fictive, surveiller personne sans mandat. |
| 08 Design with Azhar Navigation, L, 387e29dd9964 | 51,666 | 7,95 barre; 11,92 tiroir; 15,90 onglets haut; 19,87 panneau carte; 23,85 hub; 27,82 geste; 33,78 pile | Navigation cinq piles, tiroir, menus et retour prédictif; pas de navigation marketing. |
| 09 Divan Raj, L, aa9fd14895a3 | 7,033 | 0–3,52 dashboard adaptatif; 5,27–6,45 retour | Tablette/mosaïque caméra et supervision adaptatives sans faux flux. |
| 10 FideleFlow, L, 7328d1df825c | 61,167 | 7,89–21,70 proximité/notification; 25,65–33,54 périodes; 37,49–43,41 historique | Rappels planning/maintenance et historique selon consentement; pas de fidélité ni ciblage de proximité ajouté. |
| 11 Fidélia, L, 3911056cf37e | 46,558 | 13,58–19,40 QR/Wallet/tampons; 25,22–27,16 rappel; 31,04–32,98 récompense | Badge/QR visiteur et étapes de présence relues; pas de carte fidélité ou accès physique sur simple scan. |
| 12 Flutter Billing POS, G+L, a25cdc77c9fb | 19,065 | 0–9,53 scan panier/quantités; 11,12 résumé; 12,71 QR; 14,3–15,89 impression | Scan checkpoint/badge/inventaire autorisé et reçu facture réellement produit; pas de paiement confirmé par QR, impression distincte. |
| 13 Ilias Miah, L, 41b30457bc4a | 22 | 1,83–5,5 compteurs/anneau; 7,33 validation attente; 9,17–11 graphes; 14,67–16,5 contrôle | Indicateurs état équipements, alertes et dossier de validation; pas de crypto ni commande automatique. |
| 14 Kree8 Beauty Cream, G+L, 36ca79d273a4 | 10,102 | 0–1,68 plans; 2,53–3,37 objet; 5,05–6,73 contexte; 8,42–9,26 action | Photos dispositifs ou accueil, plans naturels; pas de preuve réelle fabriquée ni caméra fictive. |
| 15 Maxence, L, 8e9dcd638e92 | 29,974 | 9,99–13,99 reçu QR; 15,99–17,98 étapes Wallet; 23,98 validation | Récépissé visiteur/rapport signé, QR seulement si contractuel, pas d'usage Wallet marketing. |
| 16 MINT Digital Studio, L, 1d4c2298cc0f | 27,5 | 1,96–3,93 titre; 5,89–7,86 sections; 9,82–13,75 photo; 19,64 galerie | Rythme éditorial équipement/société, galerie autorisée; pas de site web imité. |
| 17 Panthera, L, 4ff01ef2c802 | 84,592 | 23,61 tampon; 27,54 points; 31,48 rappel; 57,05–68,85 déclencheur SMS | Relance maintenance/support et escalade configurées, consentement; pas de promo SMS. |
| 18 Revoila, L, ca0198ef5211 | 46,325 | 21,23–28,95 QR/formulaire; 30,88 étape; 32,81–36,67 rédaction/revue; 38,60 verrouillage | Invitation et partage sécurisé preuves avec prévisualisation et masquage; pas d'aperçu sensible lockscreen. |
| 19 Sabir Doctor App, G+L, 524ee596c366 | 73,633 | 1,99–5,97 splash; 7,96–13,93 tabs/filtres; 19,90–25,87 profil/créneau; 29,85 confirmation; 33,83–37,81 agenda; 41,79–45,77 jauges; 47,76–59,70 radial/barres | Agenda vacations/maintenance, planification, profils et jauges de présence/temps; pas de données médicales. |
| 20 Flutter Lover SkillU, L, cf8e024fea48 | 13,771 | 0–3,44 logo; 4,59 onboarding photo; 5,74–9,18 instructeur/progression; 10,33–11,48 connexion; 12,62 recherche/cours | Onboarding agent et aide/formation prévue, guide d'utilisation; pas de LMS supplémentaire. |
| 21 Web Designer, L, d2fc3569c1c2 | 27,1 | 1,94 hero; 5,81 services; 7,74–9,68 photo; 11,61–17,42 étapes; 19,36–25,16 compositions | Présentation compatibilité/partenaire et progression; pas de landing Web ni page marketing à chaque usage. |
| 22 Wueprey, G+L, 1b8afcb94ddd | 25,025 | 0–5,77 QR/NFC; 9,62 jalons; 11,55–13,47 retours; 15,40 présence; 19,25–21,17 succursales | QR/NFC visiteurs/checkpoints selon matériel autorisé, multi-sites et revue; jamais de fidélité ni autorisation d'accès supposée. |
| 23 Zee Palm Booking App, G+L, 9c4bea52281b | 18,044 | 1,5–7,52 filtres; 9,02–10,53 détail photo; 15,04–16,54 retour | Recherche équipements/partenaires et rendez-vous maintenance, retour au filtre; pas de réservation fictive. |
| 24 Zee Uber Eats, L, 00f9d5af46d5 | 18,044 | 1,5–4,51 recherche/détail; 6,01–9,02 quantité; 10,53–16,54 carte/ETA | Carte intervention/tournées et pièces demandées, source et dernière actualisation; pas d'ETA inventée. |

Comparer par référence passage exact et résultat Android : fidélité du principe, pertinence métier, lisibilité, accessibilité, qualité, aller-retour, interruption et performance; justifier exclusions. Réinventorier ajouts, montrer captures et vidéo réelle, pas seulement présence de code. 

## Contre-audit documentaire avant gel
181/181 IDs reproduits et comparés SecurityScreens/registre; aucun ID déclaré vert. 35/35 modules du registre repris; les réserves matériel, hébergement, identité, autorité, notifications, langues, IA et données restent distinctes. Les 24 références transposées, cinq onglets restent explicitement conservés, palette 3+5 et photos vérifiées au moment de la sélection, UNSLOP, vrais gestes et tableaux authentiques inclus. Rectification : 118 références statiques ne prouvent pas contenu natif; 63 autres ne sont pas une preuve d'absence définitive de tout service. Le test de ronde n'est ni preuve écran final ni confirmation physique. Aucun engagement nouveau, aucune modification de code. Exiger validation finale du registre et des maquettes avant exécution puis boucle autonome. 

### Impératif complémentaire — barre inférieure et troisième onglet central (décision Mayak, 22/12/2026)
Exactement cinq onglets inférieurs, le troisième, central, visuellement mis en avant. Il reste une vraie destination métier (ici Alertes), accessible selon les droits, avec son libellé, sa pile et les mêmes règles de navigation que les quatre autres. Ce n'est ni un FAB, ni une action rapide, ni un sixième onglet. Donner une importance visuelle spécifique par forme d'indicateur, taille ou accent de la charte, sans altérer contraste, lisibilité, cibles tactiles ≥ 48 dp, ordre et repères TalkBack ; état sélectionné distinct et accessible, clair/sombre. Animation brève et interruptible du changement de sélection, sans déplacer les cibles ni les autres onglets ; réduction du mouvement respectée. Conserver l'ordre et les cinq destinations déjà prévus ici tant qu'ils sont compatibles avec les droits réels. Vérifier rendu, focus, aller-retour, piles et interaction sur candidat lors de la reprise. Cette exigence ne retire aucune obligation ni preuve du prompt.


---
# Mise à niveau exhaustive — VIGIL-BY-NAXA

Sources conservées intégralement dans le présent document, sans réécriture de leur texte :
- docs/naxa-security/PROMPT_MAITRE_UI_UX_ANDROID_NAXA_SECURITY.md — https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/9c9f763d88dbb4d27c29210fd35bb691de4d6ff2/docs/naxa-security/PROMPT_MAITRE_UI_UX_ANDROID_NAXA_SECURITY.md (blob 6f09bc9492c7feae86b4423b1d2a4bad78cb6f9d)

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


### H. Exigences propres à VIGIL-BY-NAXA et évolution métier
Univers sécurité, non interface d'ERP générique. Flux caméra/événements uniquement autorisés réels ou mire explicitement de recette ; pas de fausse alarme ni faux flux. Gestes lecteur, incidents et interventions, contrôle accès/consentement, rôle et site.

### I. Familles EV de qualification 10/10 propres au produit
- EV01 — Accès et habilitations : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV02 — Accueil et sites : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV03 — Caméras/lecteur : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV04 — Alertes et incident : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV05 — Interventions et patrouilles : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV06 — Pointage/équipe : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV07 — Maintenance équipement : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV08 — Rapports de sécurité : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV09 — Notifications et escalade : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.
- EV10 — Préférences et support : inventorier toutes routes et états correspondants, mapper les motifs applicables, produire les preuves G.

Ce document est une consolidation documentaire, pas une preuve de réalisation. Vérifier les nouvelles révisions et compléter les matrices détaillées sans modifier les originaux.


## START-01 · Mandat coordonné du 29 décembre 2026 pour Vigil by Naxa

Appliquer l’[addendum transversal START-01](../ADDENDUM_START01.md) à ce produit avec la clé `focus` = `vigil`. La décision du propriétaire à 07 h 21 valide la composition et les gestes de la référence 01. Utiliser les 23 calques alpha corrigés de la référence 02, sans fond de logo ni plaque ajoutée. La référence est identifiée. Toute mention antérieure de recherche du film ou d’attente de diffusion est ainsi résolue.

L’adaptation du standard de [Kiosko `fb0df3e9`](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/fb0df3e9444d60040b1b999cf3c91d03ced23cec) est désormais autorisée pour les 21 autres applications Android. Intégrer sur le candidat distinct de Vigil by Naxa. Adapter le premier plan, la charte, la photo métier et l’ancrage réel d’accès. Conserver droits, langues, parcours et acquis spécifiques. Respecter le splash système, l’accès immédiat dès disponibilité, le mouvement réduit et l’absence de rejeu à la reprise. Plafonds de 464 ms sous Android 8 et 592 ms ensuite. Aucun délai imposé, aucune vidéo ni piste audio embarquée. Vérifier sur le même candidat les critères de l’addendum. Le succès de Kiosko ne qualifie pas les autres produits.

[Kit pilote privé](https://chatgpt.com/api/library/files/libfile_2a17a011da308191960ba8756381e8af/download) · SHA-256 `d6db7e97e261641737fda2fcae227558bbaa8f73bd2014d85620bc4c3e8504b9`.


### Décision de 08 h 01 · START-01 · 29 décembre 2026

**Le plafond et le tempo nominal passent à 1 500 ms pour toutes les versions Android.** Cette décision remplace uniquement les valeurs historiques de 464 et 592 ms de START-01. Conserver tous les autres gestes, la composition 01 et les calques alpha 02. Aucun délai minimal. L’accès reste immédiat dès que la session ou la destination est prête. Interrompre dès interaction, exploration tactile TalkBack, mouvement réduit, interruption ou rotation. Aucun rejeu à la reprise. Mesurer séparément le temps de démarrage du processus.

[Addendum canonique actualisé](../ADDENDUM_START01.md) · [Kit privé 1 500 ms](https://chatgpt.com/api/library/files/libfile_e3f34848ce48819198cd3841d5d4ecbd/download) · SHA-256 `67be40f1fd67a273fabfe492254b9fbc4a4bab35c0060ad903a1f5d44e3ccae6`. Vérifier sur chaque candidat la progression à l’horloge contrôlée et l’ouverture anticipée sur API 26 et 35.
