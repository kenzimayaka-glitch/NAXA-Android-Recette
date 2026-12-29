# Vigil by Naxa 0.1.4 · code 5 · dossier de clôture

**Source candidate gelée. Aucune signature ni diffusion.** [Audrey a633f173](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/a633f1737eaddad6d260a40672b423b6c50e9293) · [manifeste](manifest.json) · [preuve Release](release-evidence.json) · [gabarit inactif](handoff.inactive.json) · [registre détaillé](routes.json).

[Admission du 29 décembre](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/3aabc92e17f161addb741d380876a590e257f0f0/prompts-maitres/refonte-20261228/REGLES_ADMISSION_SIGNATURE_ANDROID_20261229.md) · [prompt maître](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/applications/VIGIL-BY-NAXA.md).

## Deux révisions cumulatives

Les périodes ont été corrigées et éprouvées sur [c5ceca7a](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/c5ceca7a54c27558a18cffbab8dd5bea3b0a5eda). Le guide a ensuite été corrigé sur a633f173. Les deux seuls fichiers de l'application modifiés depuis 90149e68 sont VigilArabic.kt et SecurityBusinessPanel.kt. Les références antérieures restent des preuves ciblées sur parties inchangées. Le manifeste du candidat final est gelé à `29d75cd604184bc1b10c710fd510ca96478ea3b3`.

## Changement prouvé sur B5.28

Le composant de rapport intégré sur 90149e68 localisait les légendes. L'appel de SecurityNativeCaseReport au sélecteur de durée produisait encore les clés anglaises « 7 days », « 30 days », « 90 days » et « 365 days ». Le dictionnaire ne les contenait pas et le choix arabe renvoyait le préfixe EN. Cette observation antérieure est issue du code. Le correctif ajoute uniquement ces quatre entrées à VigilArabic.kt. Le libellé pour un jour existait déjà. Les 104 autres fichiers de reconstruction, la gestion de session, les appels, les durées, l'identité Android et les droits restent inchangés.

[Recette Jobly 52519515213](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52519515213/job/162485089611) · [sources de test](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/7e850bc3a953762683e4bdae97f3f1fbd7d4e2e3/kits/vigil/lab-periods-90149e68/androidTest) · [marqueurs](report-evidence.json). Les trois tests ont réussi sur chaque API 26 et 35 à 200 %, 480 × 1530 dp. Le composant SecurityBusinessPanel ouvre le véritable panneau B5.28 dans l'hôte instrumenté avec session et deux sites synthétiques et FLAG_SECURE actif. Le transport Debug ne contacte aucun service réel.

* En arabe RTL, clair et sombre, chaque sélection 1, 7, 30, 90 ou 365 jours a modifié la fenêtre demandée. Le rapport localisé, l'absence d'activité et le bouton d'export apparaissent. Une réponse d'un autre site de la même organisation est refusée. Le rapport et l'export disparaissent, la reprise sur le site actif réussit et le changement de site efface le résultat. La vérification porte sur le bouton d'export et ne crée aucun document CSV.
* Une mire hors écran reproduit le fragment de dessin sur bitmap vierge, 100 × 7 pixels. La ligne centrale est vérifiée pixel par pixel pour 0, 25, 75 et 100 % en LTR et RTL sur chaque API. Aucun pixel de la fenêtre sécurisée capturé. Cette preuve ne certifie pas l'ensemble du rendu graphique.
* Quatre tests supplémentaires sur API 35 avec mouvement réduit, TalkBack 16.2 et moteur silencieux. Service actif, exploration tactile, focus et transmission vérifiée de la période de sept jours en FR, EN, FF-CM et AR. Ni évaluation de prononciation ni écoute humaine.


## Guide de référence et navigation associée

[Premier passage](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52520117566) · [première sonde](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/d5095312b2c4cad47612674403e0db7d0d9e2d32/kits/vigil/lab-periods-90149e68/routes). Sur c5ceca7a, 103 parcours validés avant arrêt sur B4.24. Le test retrouvait « Visiteurs » sans distinguer la ligne du guide du panneau métier de même nom. Il n'a pas retrouvé le bouton de fermeture. Le composant utilisait un état remember perdu si l'item sortait de la composition. La trace ne permet pas de départager les deux causes.

[Contre-essai Jobly 52522375529](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52522375529/job/162494787569) · [sonde corrigée](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/111407e16df7444326c6f1ae67336ed6bf877046/kits/vigil/lab-periods-90149e68/restore). Le guide conserve uniquement le booléen d'ouverture avec rememberSaveable. Aucune saisie personnelle ajoutée au stockage. Chaque ligne reçoit un identifiant lié à la fiche et à son index. Le test retrouve la première ligne exacte avant et après un retour au sommet de la liste, puis referme le guide. Il vérifie aussi le dernier écran associé, la cible du rappel de navigation et la fermeture de la liste associée pour les 78 fiches restantes, sans recommencer les 103 réussites.

* API 35, 420 × 1200 dp, texte 200 %, mouvement réduit, arabe RTL. Thème sombre sur 91 destinations et clair sur 90, en alternance. Session de test et site fictif, aucune requête du transport de recette pendant le contre-essai. FLAG_SECURE préservé.
* 181 guides sur a633f173. 343 champs recensés par le modèle, sans clé de repli EN dans les listes vérifiées. La première ligne de chaque guide est contrôlée à l'écran. Les 181 cibles associées sont distinctes par fiche de départ, 103 sur c5ceca7a et 78 sur a633f173. Les 181 intitulés et onglets concordent avec le prompt. Les titres FR, EN, FF et AR du registre proviennent du code.
* Le registre associe les 35 entrées NS, les dix familles EV et les 24 références de finalité à leurs sources documentaires. Le volet métier rapproche chaque NS d'une fiche. Un rappel de navigation réussi ne vaut pas validation de toutes les opérations métier ni de chaque interaction visuelle. Les références vidéo sont celles du registre existant, sans nouveau visionnage revendiqué.

## Provenance Release

[Jobly 52522516213](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52522516213/job/162495275023) · 105 fichiers, 1579495 octets, SHA-256 du manifeste compact trié `cefed607d073e27f256ad578caabbc2390c1f265d374015a47f8ffea9b69ebb5`. Vérification du projet historique, de la configuration publiable active, de l'origine HTTPS identique à HOST et des deux champs générés et compilés. ZIP, manifeste Android, absence des marqueurs de test recherchés, présence du guide et du rapport dans le DEX. Aucun accès de production ou de diffusion. Les valeurs de configuration ne sont pas conservées ici.

**Release non signée** de 12158914 octets, SHA-256 `bfbb6d36d05be5d3ca41126bf10186144dc854405f4eeac1445365d4013efb62`. L'APK temporaire a été supprimé. Ne jamais signer les références antérieures 1fede339 ou 67703293. Les capsules chiffrées ont été retirées après récupération. [Retrait du banc](https://github.com/kenzimayaka-glitch/NAXA/commit/6518cebbb38b75ecd33884ef84ed4f8c44866651), branche `ci/vigil-android-22b01305`, zéro fichier différent depuis `e7e5f22dd8ee2cebaa3c4a1bda8da10754d9f8f6`. Aucun changement de main.

## Admission

| Porte | Conclusion sur les preuves |
| --- | --- |
| M | Les deux corrections sont éprouvées. Le registre distingue ouverture de fiche, données simulées et opération métier. Pas de preuve de réception FCM réelle. |
| U | Corrections requalifiées et couverture de navigation ci-dessus. Les tests ne permettent pas de certifier indistinctement chaque variante graphique et état métier de toutes les familles. Seule la mesure GPU indépendante est reportée. |
| I | Configuration officielle du client vérifiée. [Activation après raccordement](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/a633f1737eaddad6d260a40672b423b6c50e9293/docs/naxa-security/CAHIER_ACTIVATION_VIGIL.md). Notifications internes et consentement distincts de la réception push. La mise en service FCM nécessite encore contrat client, intégration et fournisseur. Aucun flux de caméra ou envoi réel. |
| P | Source, empreinte de référence, version et certificat attendu consignés. Liaison du destinataire en attente. |
| S | Suspendue, aucune signature autorisée sur ce dossier en l'état. |

**Responsable du prérequis externe** — pilote central de distribution avec une autorité déjà habilitée, indépendante de la connexion Library d'écriture. Faire attester le lien propriétaire et destinataire historique, les droits de partage effectifs et la création exclusive pour le défi et le run approuvés. La [réservation de laboratoire](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/b1a2a5aded044195bc635580919241a149c3122f/kits/vigil/lab-once-90149e68/README.md), les 199 contrôles conservés et les deux relectures d'une sonde depuis la même connexion ne fournissent pas cette identité. Maintenir le relais 410 fermé. Aucun chemin indépendant autorisé n'a été identifié dans le dossier de signature.

Après admission et attribution centrale, reconstruire le même paquet sur les trois étapes protégées build, sign et install, exiger l'empreinte configurée exacte avant signature et le certificat historique SHA-256 DER `364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c`. Exiger le même APK signé en installation neuve et mise à niveau 4 vers 5 sur API 26 et 35, conservation UID, date initiale et préférences, puis confirmation unique après relecture intégrale et indépendante de l'archive. Aucune preuve de ces étapes n'est attribuée au binaire de précontrôle.
