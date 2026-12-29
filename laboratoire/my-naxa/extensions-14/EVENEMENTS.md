# Notifications Android · 14 applications · 399 événements proposés

Seules les 14 lignes suivantes entrent dans cette extension. La version est celle de la lignée examinée. Le manifeste, la dépendance Gradle et les variantes pertinentes ont été rapprochés sans modifier les sources. Les paquets et ressources graphiques sont des repères de source à rapprocher de la variante distribuée. Une icône de lancement ne remplace pas le pictogramme monochrome de notification.

| Produit et code | Référence Android | Permission observée | Canal existant à préserver | État conservé | Déclencheurs |
|---|---|---|---|---|---|
| [Agricolte 12](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/bc9e5935a67157bbc7a9ab2784d32fd46813b04e/docs/apps/kultiva/CAHIER_DES_CHARGES_360.md) | [cm.naxa.kultiva](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/bc9e5935a67157bbc7a9ab2784d32fd46813b04e/apps/android/kultiva/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/bc9e5935a67157bbc7a9ab2784d32fd46813b04e/apps/android/kultiva/build.gradle.kts) · @drawable/kultiva_mark | oui | field-tasks | Rappels terrain, publication Android locale. Aucun transport FCM natif attesté. | 23 |
| [Cotiz 9](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f2a4f76e67122d6b4890a98ad0a7d3b32b2818f9/docs/cahiers-des-charges/COTIZ_360_V2_1.md) | [cm.naxa.cotiz](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f2a4f76e67122d6b4890a98ad0a7d3b32b2818f9/apps/android/cotiz/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f2a4f76e67122d6b4890a98ad0a7d3b32b2818f9/apps/android/cotiz/build.gradle.kts) · @mipmap/cotiz_launcher | oui | cotiz.activity.v1 | Boîte synchronisée. Affichage système puis effacement au retrait sur banc forcé. | 27 |
| [My NAXA 12](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/11a5fa004ae467fb04f9516f2188c8d3fb9b4f83/docs/naxa-control/CAHIER_DES_CHARGES_MY_NAXA.md) | [cm.naxa.mynaxa.nativeqa](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/11a5fa004ae467fb04f9516f2188c8d3fb9b4f83/apps/android/my-naxa/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/11a5fa004ae467fb04f9516f2188c8d3fb9b4f83/apps/android/my-naxa/build.gradle.kts) · @mipmap/my_naxa | non attestée | à confirmer | Centre interne. Pas de réception FCM ni de permission système trouvée. L’administration future ne transforme pas le hub en destinataire. | 22 |
| [NAXA 360 21](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/eb01c49f32a1aedf2e6343c5818f21f599113b81/docs/cahiers-des-charges/NAXA_360_V1_0.md) | [cm.naxa.naxa360.nativeqa](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/eb01c49f32a1aedf2e6343c5818f21f599113b81/apps/android/naxa360/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/eb01c49f32a1aedf2e6343c5818f21f599113b81/apps/android/naxa360/build.gradle.kts) · @mipmap/ic_launcher | non attestée | à confirmer | Rappels internes et boîte métier, pas de notification Android démontrée. | 23 |
| [NAXA BTP 28](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/307aab227fd110116c0485dfc72500fb168ff69a/docs/apps/naxa-btp/CAHIER_DES_CHARGES_NAXA_BTP.md) | [cm.naxa.btp](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/307aab227fd110116c0485dfc72500fb168ff69a/apps/android/naxa-btp/app/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/307aab227fd110116c0485dfc72500fb168ff69a/apps/android/naxa-btp/app/build.gradle.kts) · @mipmap/ic_launcher | oui | btp.guest.due | Alertes locales dédupliquées, retour à la pièce. Aucun FCM attesté. | 49 |
| [NAXA Collect 36](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b2e42c1192b8cc64457aa351f4f2d102549907cb/docs/apps/naxa-collect/CAHIER_DES_CHARGES_NAXA_COLLECT_V1.md) | [cm.naxa.collect](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b2e42c1192b8cc64457aa351f4f2d102549907cb/apps/android/naxa-collect/app/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b2e42c1192b8cc64457aa351f4f2d102549907cb/apps/android/naxa-collect/app/build.gradle.kts) · @drawable/brand | oui | collect.releases | Avis de mise à jour, permission déclarée en release. Adhésion et boîte applicative distinctes du push distant. | 23 |
| [NAXA Edu 22](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/8e93656ec6e71a8dcaa017dd563c2297e67b4295/docs/apps/campus237/CONTINUITE_CAMPUS237.md) | [cm.naxa.campus237](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/8e93656ec6e71a8dcaa017dd563c2297e67b4295/apps/android/campus237/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/8e93656ec6e71a8dcaa017dd563c2297e67b4295/apps/android/campus237/build.gradle.kts) · @mipmap/edu_launcher | oui | edu_private_v1 | Avis et réveil locaux sous le paquet historique Campus237. Aucune preuve FCM. | 55 |
| [NAXA Finance 36](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/265edcd6535e5eb9da6ac189521b6147933fb2b8/docs/apps/naxa-finance/CAHIER_DES_CHARGES_NAXA_FINANCE_V0_1.md) | [cm.naxa.finance](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/265edcd6535e5eb9da6ac189521b6147933fb2b8/apps/android/naxa-finance/app/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/265edcd6535e5eb9da6ac189521b6147933fb2b8/apps/android/naxa-finance/app/build.gradle.kts) · @drawable/brand | oui | finance-release-v1 | Notification de version en release. Le calendrier interne n’atteste aucun transport distant. | 24 |
| [NAXA Logistics 44](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/8948ce871aeaa507be970adabde3605fc4ce7fdd/docs/apps/naxa-logistics/CAHIER_DES_CHARGES_NAXA_LOGISTICS_V0_1.md) | [cm.naxa.logistics](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/8948ce871aeaa507be970adabde3605fc4ce7fdd/apps/android/naxa-logistics/app/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/8948ce871aeaa507be970adabde3605fc4ce7fdd/apps/android/naxa-logistics/app/build.gradle.kts) · @drawable/brand | oui | site-receipts-v1 | Avis de trajet et de reçus limités à la session. Pas de service Firebase enregistré. | 28 |
| [NAXA RH 22](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/09e98dc62c039e38d1989259bd60975f9d075579/docs/naxa-rh/NAXA_RH_CAHIER_DES_CHARGES_V1.md) | [cm.naxa.rh](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/09e98dc62c039e38d1989259bd60975f9d075579/apps/android/naxa-rh/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/09e98dc62c039e38d1989259bd60975f9d075579/apps/android/naxa-rh/build.gradle.kts) · @mipmap/rh_launcher | non attestée | à confirmer | Boîte et agenda internes, affichage système non établi. | 29 |
| [NAXA TV 27](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/eee6097ce749912511f7ae86fb921e45e3a88bc6/docs/apps/naxa-tv/CAHIER_DES_CHARGES_NAXA_TV_V1.md) | [cm.naxa.tv](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/eee6097ce749912511f7ae86fb921e45e3a88bc6/apps/naxa-tv/app/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/eee6097ce749912511f7ae86fb921e45e3a88bc6/apps/naxa-tv/app/build.gradle.kts) · @mipmap/naxa_tv | oui | release | Alertes Android et relais local. Une recette Web Push ne prouve pas un FCM Android. | 16 |
| [SUITE by Naxa 10](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b68b3bc118bd147eac696c8e9dbd512182012aeb/docs/apps/naxa-hotel/CONTINUITE_NAXA_HOTEL.md) | [cm.naxa.naxahotel](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b68b3bc118bd147eac696c8e9dbd512182012aeb/apps/android/naxa-hotel/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/b68b3bc118bd147eac696c8e9dbd512182012aeb/apps/android/naxa-hotel/build.gradle.kts) · @mipmap/suite_launcher | oui | suite_training | Notification locale de démonstration par site et rôle, sans transport externe. | 27 |
| [VIGIL by Naxa 5](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/d457c4d17ec500f8a1cdc25e76c1500a872b0a37/docs/naxa-security/NAXA_SECURITY_CAHIER_DES_CHARGES_V1.1.md) | [cm.naxa.naxasecurity](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/d457c4d17ec500f8a1cdc25e76c1500a872b0a37/apps/android/naxa-security/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/d457c4d17ec500f8a1cdc25e76c1500a872b0a37/apps/android/naxa-security/build.gradle.kts) · @drawable/vigil_official | non attestée | à confirmer | Avis internes et alarmes métier, sans preuve de notification système ou Firebase. | 24 |
| [ZippLe 12](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/219bd40f00fe1c913fdf2e9dffaa4251075aed79/docs/cahiers-des-charges/ZIPPLE_V2_0.md) | [cm.naxa.zipple](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/219bd40f00fe1c913fdf2e9dffaa4251075aed79/apps/android/zipple/src/main/AndroidManifest.xml) · [Gradle](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/219bd40f00fe1c913fdf2e9dffaa4251075aed79/apps/android/zipple/build.gradle.kts) · @mipmap/ic_zipple | non attestée | à confirmer | Validation HTTP v1 historique sans distribution. SDK et service absents de la lignée Android examinée. Ne pas confondre pilote séparé et application intégrée. | 29 |

**ZippLe.** Le [pilote Firebase distinct](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/fb097d8b87c194c55b3e4284fec77b1172b9b5a5/apps/android/zipple/src/main/java/cm/naxa/zipple/ZippleFirebasePilot.kt) déclare un service FirebaseMessagingService et un canal. La lignée Android 12 examinée ne les reprend pas. Rapprocher le projet visible dans le compte Audrey de l’enregistrement et du certificat Android avant décision. Ne pas créer de doublon.

Les liens de chaque produit renvoient au cahier ou à la continuité de la révision examinée. Pour Edu et SUITE, la continuité fait référence. Pour Edu, le mandat école-famille complète les sources. Le registre exprime les transitions à raccorder si elles sont approuvées et disponibles. Un événement proposé ne crée ni module, ni profil, ni permission. Un circuit non relié reste fermé. Les intitulés d’audience sont des critères fonctionnels à vérifier dans les droits existants. Les destinations sont des clés internes à résoudre par le client après autorisation. Les contrôles métier restent dans le produit.

Les événements précédés de ! ont une priorité de transport élevée, plafonnée à quinze minutes. Les autres ont une priorité normale et expirent dans douze heures au plus. La proximité du bus expire dans deux minutes. Ces plafonds sont des propositions de laboratoire, le premier retrait d’accès, la substitution de l’événement et l’échéance métier doivent primer. Aucune notification ne remplace un dispositif de sécurité.

## Agricolte

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| parcelles | exploitant | travaux | semis planifie · traitement du · recolte a confirmer · irrigation requise · tache attribuee |
| production | responsable culture | suivi | !risque climatique publie · !alerte phytosanitaire confirmee · analyse disponible · baisse rendement validee |
| elevage | eleveur | cheptel | vaccination due · intervention confirmee · !incident sanitaire confirme · controle bassin du |
| marches | producteur | commandes | offre recue · commande acceptee · collecte programmee · livraison confirmee · reglement rapproche |
| cooperative | membre | operations | lot trace · intrants attribues · echeance proche · materiel reserve · mission attribuee |

## Cotiz

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| groupe | membre | adhesions | invitation valide · adhesion decidee · mandat modifie · cycle ouvert · cloture validee |
| cotisations | cotisant | echeancier | appel publie · echeance proche · versement confirme · paiement conteste · recu emis |
| tours | membre | tirages | tirage programme · resultat publie · attribution validee · remise confirmee · recours clos |
| solidarite | ayant droit | dossiers | aide decidee · pret decide · remboursement du · garantie liberee |
| gouvernance | electeur | assemblees | convocation publiee · vote ouvert · scrutin clos · pv publie · passation validee |
| controle | controleur | rapprochement | !ecart caisse confirme · justificatif requis · operation a valider |

## My NAXA

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| mandats | operateur habilite | affectations | mandat attribue · mandat expire bientot · revue perimetre due · delegation modifiee |
| dossiers | instructeur | demandes | dossier attribue · piece attendue · instruction autorisee · decision en attente · retrait confirme |
| pilotage | responsable produit | indicateurs | !anomalie source confirmee · seuil franchi · rapport publie · integration retournee |
| support | agent affecte | tickets | ticket attribue · reponse recue · !incident qualifie · echeance sla proche |
| commercial | charge compte | contrats | offre a revoir · contrat echeance · activation confirmee |
| finances | mandataire finance | rapprochements | rapprochement requis · anomalie reglement confirmee |

## NAXA 360

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| performance | collaborateur | objectifs | objectif publie · score publie · evaluation disponible · coaching programme |
| crm | commercial | prospects | prospect attribue · rdv confirme · relance due · opportunite reaffectee · offre decidee |
| terrain | agent | tournees | tournee modifiee · visite programmee · rapport retourne · encaissement rapproche |
| supervision | superviseur | rapports | rapport soumis · derogation a valider · !ecart confirme · absence signalee |
| revenus | gestionnaire | factures | facture echue · reglement confirme · litige ouvert |
| assistance | agent support | tickets | priorite modifiee · dossier transmis · resolution confirmee |

## NAXA BTP

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| chantier | intervenant | planning | affectation confirmee · planning publie · planning modifie · !interruption validee · reprise autorisee · jalon proche |
| approbations | approbateur | validations | metre a valider · devis soumis · avenant soumis · sous traitance a valider · journal a signer · situation a valider |
| execution | chef chantier | journal | plan revise · tache retardee · journal retourne · controle qualite du · non conformite ouverte |
| securite | referent hse | hse | !danger confirme · !incident declare · !arret ordonne · mesure corrective due · inspection planifiee |
| achats | acheteur | commandes | commande approuvee · commande refusee · livraison attendue · livraison partielle · ecart reception |
| stock | magasinier | mouvements | seuil atteint · !rupture constatee · transfert annonce · inventaire du |
| materiel | gestionnaire parc | engins | engin affecte · entretien du · !panne confirmee |
| equipe | conducteur travaux | equipes | pointage a revoir · remplacement confirme · sous traitant affecte |
| budget | controleur | couts | budget revise · !depassement valide · facture echeance · paiement rapproche · retenue a liberer |
| livraison | responsable reception | reception | reception programmee · pv soumis · travaux receptionnes · reserve ouverte · levee confirmee · garantie echeance · cloture actee |

## NAXA Collect

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| admission | titulaire | adhesion | demande recue · decision signee · affectation signee · retrait signe |
| conformite | instructeur | revues | controle requis · reclamation affectee · dossier a revoir |
| terrain | collecteur | tournee | mission attribuee · portefeuille modifie · collecte a rapprocher · synchronisation refusee |
| clients | client | justificatifs | collecte comptabilisee · recu disponible · reclamation resolue · credit decide · echeance due |
| caisse | caissier | remises | remise attendue · cloture a valider · !ecart rapprochement confirme |
| supervision | responsable agence | controles | recouvrement attribue · ecriture a revoir · !incident integration confirme · mandat a revoir |

## NAXA Edu

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| presence | responsable legal | assiduite | !arrivee confirmee · !absence confirmee · !retard confirme · correction validee · justification decidee |
| pedagogie | responsable legal | resultats | note publiee · note rectifiee publiee · bulletin publie · recours decide |
| classe | responsable legal | devoirs | devoir publie · devoir modifie · devoir du · devoir corrige |
| calendrier | responsable legal | emploi du temps | horaire publie · horaire modifie · cours annule · examen programme · !fermeture confirmee |
| sortie | responsable legal | remises | autorisation modifiee · !sortie confirmee · !remise autorisee confirmee · !remise refusee |
| transport | responsable legal | transport | bus proche observe · !montee confirmee · !descente confirmee · !remise transport confirmee · !incident transport confirme · circuit modifie |
| cantine | responsable legal | cantine | menu publie · reservation confirmee · repas servi confirme · solde seuil atteint |
| vie_scolaire | responsable legal | vie scolaire | evenement publie · evenement annule · accord sortie requis · convocation emise · !incident confirme · rdv confirme |
| scolarite | responsable legal | inscriptions | admission decidee · transfert demande · transfert accepte · transfert refuse · transfert effectif · document disponible · echeance frais · recu emis |
| enseignants | enseignant | classe | affectation classe confirmee · appel a completer · validation note requise · justification recue · remplacement valide |
| direction | direction | arbitrages | transfert a instruire · recours recu · !incident escalade · validation bulletin requise |

## NAXA Finance

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| tenue | comptable | journal | ouverture a valider · piece deposee · ecriture rejetee · mapping requis · import termine |
| tiers | gestionnaire | echeances | facture client echue · facture fournisseur due · avoir valide · reglement rapproche |
| tresorerie | tresorier | rapprochements | !ecart caisse confirme · releve disponible · virement a valider |
| controle | controleur | budget | budget a revoir · seuil franchi · inventaire du · amortissement du |
| conformite | mandataire | declarations | cloture a valider · echeance fiscale · dsf a revoir · declaration accusee · mandat cabinet modifie |
| continuite | administrateur | reprises | !echec sauvegarde confirme · conflit a resoudre · mise a jour verifiee |

## NAXA Logistics

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| dispatch | conducteur | missions | mission attribuee · ordre modifie · heure depart revisee · consigne publiee |
| expedition | ayant droit | suivi | prise en charge confirmee · passage confirme · livraison attestee · echec livraison confirme · retour confirme |
| operations | exploitant | incidents | !incident signale · retard constate · anomalie preuve · litige attribue |
| parc | gestionnaire parc | maintenance | entretien du · document vehicule echeance · !immobilisation confirmee · controle carburant requis |
| entrepot | magasinier | stock | reception attendue · preparation attribuee · ecart stock · rupture constatee |
| international | mandataire | douane | piece manquante · dedouanement confirme · blocage confirme |
| gestion | responsable | facturation | recu disponible · rapprochement requis · facture due · demande acces decidee |

## NAXA RH

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| candidature | candidat | recrutement | entretien planifie · decision publiee · dossier a completer |
| personnel | salarie | dossier | contrat a signer · integration planifiee · affectation modifiee · document disponible |
| temps | salarie | planning | service modifie · conge decide · correction pointage · absence a justifier |
| paie | salarie | bulletins | bulletin publie · bulletin rectifie · avance decidee |
| parcours | salarie | developpement | evaluation ouverte · entretien confirme · formation programmee · habilitation echeance |
| interne | salarie | annonces | annonce ciblee · accusereception du · consultation ouverte |
| management | responsable | validations | demande recue · pointage a valider · objectif a evaluer · remplacement requis |
| controle | gestionnaire rh | conformite | contrat echeance · paie a valider · !incident confirme · recours attribue |

## NAXA TV

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| programmes | abonne | guide | programme favori proche · direct commence · horaire revise · diffusion annulee |
| contenus | abonne | bibliotheque | episode disponible · replay disponible · droit expire bientot · telechargement autorise |
| participation | participant | participations | contribution decidee · reponse moderation · evenement confirme |
| annonces | abonne opt in | annonces | annonce suivie publiee |
| diffusion | editeur | exploitation | publication a valider · droit diffusion echeance · !source indisponible confirmee · signalement attribue |

## SUITE by Naxa

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| sejour | receptionniste | reservations | reservation confirmee · reservation modifiee · annulation confirmee · arrivee attendue · depart du |
| chambres | gouvernante | menage | chambre liberee · intervention attribuee · inspection requise · chambre prete |
| service | agent affecte | services | demande client recue · linge a livrer · !incident sejour confirme |
| restauration | poste affecte | commandes | commande validee · plat pret · service confirme · commande annulee |
| caisse | caissier | caisse | addition demandee · cloture a valider · !ecart confirme · paiement rapproche |
| maintenance | technicien | interventions | panne declaree · equipement indisponible · intervention due |
| pilotage | gestionnaire | etablissement | groupe a confirmer · tarif a valider · stock bas · audit disponible |

## VIGIL by Naxa

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| protection | operateur | alarmes | !sos confirme · !alarme confirmee · !detecteur declenche · test planifie |
| intervention | agent affecte | incidents | !intervention attribuee · renfort demande · incident clos |
| rondes | superviseur | rondes | ronde due · !point manque confirme · releve absente · pointage a revoir |
| acces | responsable site | acces | visite attendue · !intrusion confirmee · acces refuse confirme · vehicule signale |
| parc | technicien | appareils | camera indisponible · capteur hors ligne · passerelle indisponible · maintenance due |
| perimetre | superviseur | suivi | !sortie zone confirmee · balise indisponible |
| controle | approbateur | actions | action a valider · action refusee · rapport disponible |

## ZippLe

| Catégorie | Destinataire à vérifier | Écran après authentification | Faits du registre métier |
|---|---|---|---|
| salle | serveur | tables | commande validee · appel table · service requis · addition demandee |
| production | poste cuisine | preparation | ticket attribue · ligne modifiee · ticket annule · delai depasse |
| bar | poste bar | bar | commande bar validee · boisson prete · retour consigne |
| service | responsable salle | service | plat pret · retrait confirme · !incident confirme |
| snack | agent snack | vente rapide | vente a preparer · commande prete · commande retiree |
| stock | magasinier | inventaire | rupture confirmee · peremption proche · livraison attendue · ecart confirme · transfert attendu |
| caisse | caissier | reglements | paiement rapproche · annulation a valider · cloture requise |
| direction | responsable site | supervision | remise a valider · parrainage a revoir · !ecart caisse confirme · rapport disponible |

La source canonique machine est [registry.json](registry.json). Le destinataire final, la langue, la catégorie, l’objet, son état et son écran ne sont jamais fournis par un message FCM entrant. 
