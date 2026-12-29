# Collect 0.30 code 30 · dossier privé d'examen

[TalkBack 16.2 sur API 35](TALKBACK-35.md) · [Mesures ciblées à 200 %](talkback-35.tsv) · [Décisions d'admission et onze dépendances](ADMISSION-CONTRATS.md)

Le [contrôle Jobly 52462254432](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52462254432/job/162293699792) complète la campagne antérieure avec quatre scénarios sous lecteur réel et synthèse silencieuse. Aucun changement du candidat ni de l'archive de revue.


**Inactif.** Aucun APK, aucune signature et aucune autorisation de publication dans cette archive. La source est f6ed55e45e44d4845092cb9296234720b30a0f5f et l'arbre est f4971d46875b01f6b70c2e7db68a6e5fa72a9301. L'ancienne révision reste conservée au parent bd07b139070b9dcfcde0fd16435d96abce663cbe. L'administrateur doit écarter le présent dossier en cas de nouvelle révision du candidat.

## Vérifier la provenance

1. Vérifier SHA256SUMS et la taille de 578 802 octets. Le lot de revue est reproductible, sans horodatage variable. Son empreinte ne peut servir à autoriser une diffusion. sources-review.json énumère les 357 objets Android avec modes et identifiants Git. Reconstituer les 354 textes UTF-8 seulement après vérification et lire les trois images par leurs objets Git à la base Collect indiquée. Refuser tout écart de chemin, de mode, d'empreinte ou d'arbre.
2. Vérifier la matrice, les deux scripts et les blobs épinglés dans admission.json avant tout examen du diff. La proposition modifie la seule provenance de Collect et les vérifications spécifiques à cette entrée. Le champ partagé SOURCE doit conserver sa valeur. La liaison de la révision propre à Collect au consommateur et au vérificateur de provenance dépend du mainteneur. Si le lecteur reste global, arrêter. Aucun événement de signature ne peut être émis par ce dossier.
3. Garder profile.json inactif. Les valeurs de l'organisation et du canal sont absentes. check_profile.py vérifie les octets d'un document futur avec une empreinte, un site, un projet, un hôte et une empreinte de clé reçus indépendamment par voie protégée. Le banc Jobly [52433508688](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52433508688/job/162198716755) a vérifié un vecteur recevable et quatorze refus. Le validateur vérifie des contraintes de structure et de liaison, sans qualifier un émetteur ou prouver l'autorité des valeurs. Ne jamais employer les valeurs de test.
4. Après autorisation, projeter en mémoire uniquement les cinq valeurs ci-dessous vers une copie de profil éphémère, propre à Collect, et contrôler l'égalité avec les entrées approuvées. Ne modifier aucun profil commun. Les valeurs attendues COLLECT_APPROVED_NOTICE_DOMAIN et COLLECT_APPROVED_NOTICE_SPKI_SHA256 du diff doivent provenir du contrôle indépendant. Ne jamais rendre leurs valeurs dans les diagnostics.

| Chemin dans le contrat | Champ de travail isolé | Propriété préfixée |
|---|---|---|
| organization.project | project | NAXA_COLLECT_ORG_PROJECT |
| organization.publishable | publishable | NAXA_COLLECT_ORG_PUBLISHABLE_KEY |
| organization.bootstrap | bootstrap | NAXA_COLLECT_ORG_SITE |
| channel.host | notice_host | NAXA_COLLECT_NOTICE_HOST |
| channel.spki_der_base64 | notice_spki | NAXA_COLLECT_NOTICE_SPKI |

La projection dépend d'une approbation externe authentifiée. Ne pas substituer un hôte existant au canal d'annonces ni le certificat Android à sa clé RSA. Vérifier la compatibilité du canal privé sans accès anonyme, redirection ni jeton embarqué. Après revue complète du profil, du code et des preuves, calculer le digest du véritable lot au format attendu par le circuit officiel. Conserver l'environnement protégé, le certificat, la provenance et les droits. Le diff ne modifie pas le workflow. Aucune exécution du diff de production ou de signature n'est comprise dans les tests du parseur.

## Contrat serveur

Les deux scripts adapter.py et adapter_test.py sont des pièces de qualification, exclusivement sur un banc GitHub Actions Jobly éphémère isolé. L'adaptation exige le blob 044 exact et une base temporaire vierge 001–043 sans création de compte. La table des mandats demeure vide. Aucun rédacteur institutionnel n'est fourni. Le test utilise une transaction annulée, sans accès applicatif attribué. [Étape Contrat sans autorisation](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52429721841/job/162185872387) réussie sur 48 lignes adaptées, 14 déclencheurs et deux refus. L'étape Android de ce même job a échoué sur le contrôle de débordement en arabe. Garder cette distinction lors de la revue des résultats.

## Continuité de la preuve

Le seul delta applicatif est le libellé journalier sur FieldCharts. Les 52 objets de database sont identiques. Le prototype isolé de 0.29, les mesures historiques et l'échec initial de bornes ne sont pas réexécutés en bloc. Le profil 0.30 exige la nouvelle source, le nouvel arbre et le code 30. Seule la construction réelle du lot complet homologué permettra d'admettre une empreinte de signature. Vérifier l'autorisation auprès du mainteneur avant toute substitution. La branche de revue ne déclenche aucune signature.

Le fichier sonde-code30.py fournit l'instrumentation jetable. Les identifiants de télémétrie Render29, Tree29 et RTL29 désignent le format hérité des observations, et le garde-fou interne exige le code 30. La source vérifiée par git write-tree et le journal du job font foi. Les résultats de mesure contiennent seulement des compteurs et empreintes. La présence d'un arbre de libellés ne démontre pas la restitution par TalkBack. L'outil de revue est sans accès au téléphone physique.

[Jobly 52433508688](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52433508688/job/162198716755) a vérifié le commit `f6ed55e45e44d4845092cb9296234720b30a0f5f` et l'arbre `f4971d46875b01f6b70c2e7db68a6e5fa72a9301` avant application de la sonde. Android 35, émulateur isolé, compilation debug. CalendarProbeTest, ArabicFieldTest et SurfaceTest ont réussi. La ligne S147 conserve le mois et la date attendus, les chiffres alignés sur une seule ligne dans l'ordre de lecture, sans troncature ni dépassement du paragraphe. Le retour prédictif interrompu, la comparaison, les indicateurs et la conservation des données synthétiques ont été contrôlés. Le test de navigation confirme le libellé accessible du bouton central au format compact, les cibles, le tiroir, le titre de synchronisation S078, le contraste des paires de couleurs et la protection de la fenêtre.

| Thème et texte | Largeur du composant avant et après | Largeur du paragraphe après | Hauteur après | Débordement après |
|---|---|---|---|---|
| Clair 100 % | 163 → 280 px | 280.0 px | 48 px | non |
| Sombre 100 % | 163 → 280 px | 280.0 px | 48 px | non |
| Clair 200 % | 280 → 280 px | 280.0 px | 126 px | non |
| Sombre 200 % | 280 → 280 px | 280.0 px | 126 px | non |

Les cinq mesures de la révision corrigée sont distinctes du relevé 0.29. TalkBack n'est pas détecté sur cette image. Aucune synthèse vocale ni validation physique n'est revendiquée.

## Banc isolé du code 30

[Source f6ed55e4](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/f6ed55e45e44d4845092cb9296234720b30a0f5f) · arbre `f4971d46875b01f6b70c2e7db68a6e5fa72a9301` · `cm.naxa.collect` 0.30, code 30.

Le rapprochement porte exclusivement sur les repères restés ouverts faute de session. Chaque runner Jobly a recomposé l'arbre de l'application et comparé son identifiant Git avant d'ajouter la sonde d'instrumentation. Les profils, appareils et rôles de test proviennent des contrats de recette sur une instance locale jetable. Le client debug utilise la boucle locale de l'émulateur, reliée au service local du runner. Aucun compte hébergé ni autorisation de production n'a été utilisé.

**47 repères sur 47 observés sur le candidat.** Le [registre](sessions-47.tsv) conserve les identifiants et les références de la campagne antérieure. Les [54 mesures validées](mesures-sessions-47.tsv) comprennent 50 associations entre repères et scénarios ainsi que quatre relevés en arabe sur S020.

| Jobly | Conclusion du job | Classes retenues | Source | Nettoyage |
|---|---|---|---|---|
| [52456961588](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52456961588/job/162276403408) | failure | 16 / 17 | vérifiée | vérifié |
| [52458850867](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52458850867/job/162282581265) | success | 1 / 1 | vérifiée | vérifié |

Les 16 scénarios sous session et le contrôle complémentaire de clavier ont abouti sur la même révision en deux exécutions. Les mesures sont conservées uniquement si la classe se termine avec succès, les repères attendus correspondent exactement aux relevés, la provenance est vérifiée et le banc est supprimé. Les trois repères S077, S081 et S133 nécessitent chacun deux scénarios. Les 134 autres repères conservent leur preuve antérieure.

### Échec initial et périmètre de la reprise

Le premier passage a validé 41 repères et la variante arabe de S020. Les trois premières captures du scénario LedgerScreensTest sont exclues de la synthèse, car la classe a échoué ensuite. L'appel FILE a renvoyé HTTP 404 sur le banc limité aux contrats 001–043. Le [client de laboratoire](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6ed55e45e44d4845092cb9296234720b30a0f5f/apps/android/naxa-collect/app/src/main/java/DraftSession.kt#L267) demande collect_checked_file. La fonction est déclarée par [047_collect_docket.sql](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6ed55e45e44d4845092cb9296234720b30a0f5f/apps/android/naxa-collect/database/047_collect_docket.sql), objet `a6f13d10e35c101604e5faaa0f754237cd8e5b21`. La reprise réserve une base distincte au seul scénario LedgerScreensTest, avec 047 en complément du socle 001–043. Elle vérifie la disponibilité de la fonction et l'absence du journal 044 avant compilation. La reprise a validé S044, S046, S053, S064, S068 et S070. Deux votes distincts ont été vérifiés dans le dossier fictif. Le dernier état indique une préparation sans transmission. Aucun changement de l'application ni du contrat SQL. Les lots 044–046 et le prototype de raccordement sont restés hors de cette passe.

### Contrôles observés

- S016 et S017 couvrent l'annulation puis la confirmation du retrait. Le contrôle de la session retirée renvoie 403. Après reconnexion, la tentative d'enregistrement d'un autre appareil puis la vérification d'accès renvoient également 403. La session administrateur indépendante reste valide.
- S012, S013, S019, S020, S024 et S028 vérifient l'acteur et le rôle attendus, le second facteur sur le profil dédié, le périmètre et le rattachement du dossier synthétique à l'agence. Un dossier en attente ne constitue pas une décision réelle.
- S077 et S081 comprennent les deux scénarios de tournée et de relève, dont la coupure de la liaison locale, le refus après changement d'affectation et la poursuite par la relève. S133 comprend la revue indépendante et le contrôle de période. L'accès hors périmètre est testé sous un profil distinct.
- Sur S020 en arabe, le test compare la position du logo et de la commande d'accessibilité et contrôle le sélecteur de site. En clair puis en sombre, les champs de connexion et de mot de passe reçoivent une touche de l'IME puis un collage de deux caractères arabes. La sonde vérifie le focus, la présence d'une fenêtre IME, la fermeture au premier Retour, l'activité toujours ouverte et le contenu conservé. La comparaison du texte arabe en clair est faite sur l'identifiant. La disposition linguistique des touches du clavier système n'est pas certifiée.

### Portée

L'émulateur est sous Android 35, au facteur de texte 100 %. Les relevés sont des mesures de dimensions, de diversité de couleurs échantillonnées, d'empreintes du rendu en mémoire et de nœuds visibles de la fenêtre active. La sonde compte les nœuds qui ont un texte, une description ou un indice, ainsi que les feuilles cliquables actives qui n'en ont aucun. Les images et les chaînes affichées ne sont pas archivées. Chacun des 54 relevés comporte au moins un nœud libellé. Aucune feuille cliquable active sans libellé n'a été signalée. Les 47 empreintes distinctes comprennent sept paires de repères au rendu identique dans leurs scénarios, S003/S019, S024/S028, S160/S162, S153/S152, S026/S031, S133/S145 en revue et S181/S142. Un repère fonctionnel ne désigne donc pas nécessairement un écran distinct. Ces contrôles ne démontrent pas la conformité intégrale des maquettes. TalkBack n'a pas été détecté sur l'image du banc. Aucune verbalisation n'est attestée.

Chaque lot est transféré sous chiffrement éphémère, puis la capsule est retirée. La fermeture du banc impose l'arrêt sans sauvegarde et le contrôle d'absence des conteneurs et volumes du projet de test. Les fichiers de travail temporaires de cette application sont supprimés. Aucun mouvement de fonds, décaissement, envoi externe ou acte institutionnel réel. Le profil de diffusion reste inactif.

## Conditions des 47 repères sous session

*État antérieur à la mise à disposition du banc jetable. Les résultats ci-dessus actualisent ce constat.*

Le [registre des 47 repères](sessions-47.tsv) ne comprend que les variantes encore absentes du candidat 0.30, code 30, source `f6ed55e45e44d4845092cb9296234720b30a0f5f`. Les 16 classes utilisent des profils locaux éphémères. S077 et S081 demandent chacune le parcours de tournée et celui de relève. S133 demande le contrôle indépendant et celui de période. Les 50 associations scénario–repère ne valent que 47 repères distincts.

Les bases des [premiers scénarios](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52414539180/job/162134624159) et du [complément ciblé](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52417058790/job/162143242273) ont toutes deux terminé leur étape de fermeture. Les artefacts de ces exécutions ne contiennent que la clé publique de transfert. Aucun banc local réutilisable avec identités, droits et sessions préexistants n'a été identifié. Le [générateur de recette](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6ed55e45e44d4845092cb9296234720b30a0f5f/apps/android/naxa-collect/tests/seed.py#L3-L17) créerait de nouveaux comptes. Il n'a pas été exécuté.

Pour mesurer ces variantes, il faut un banc Jobly isolé contenant déjà les profils synthétiques et affectations indiqués, sans appel à un établissement hébergé. Pour la verbalisation, il faut aussi un émulateur disposant de TalkBack actif et une observation effective du texte prononcé, du focus et de l'ordre de parcours. Le [contrôle du code 30](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52433508688/job/162198716755) n'a pas détecté TalkBack sur l'image API 35. L'arbre des libellés ne prouve pas la restitution vocale.

Aucune nouvelle exécution. Aucun compte, droit, migration, changement du candidat ni signature. Les observations antérieures conservent leur version et leur verdict.
