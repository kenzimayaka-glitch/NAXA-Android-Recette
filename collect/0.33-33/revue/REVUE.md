# Collect 0.33 · Examen Release sans signature

**Paquet inactif, exclusivement destiné à la revue.** Aucun certificat de distribution, aucun profil d’organisation, aucune annonce hébergée. Aucune publication commerciale. Le code 32 conserve ses preuves START-01 et TalkBack, sans les attribuer au nouveau paquet.

| Objet vérifié | Valeur |
|---|---|
| Source Audrey | [9001011be90eedae65e0feb31532b08b3703d987](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/9001011be90eedae65e0feb31532b08b3703d987) |
| Arbre Android | `ba80a97002eb41a2ac7a7d0999ea7fc46236fded` |
| Paquet | `Collect-0.33-33-unsigned.apk`, 10695917 octets |
| Application | `cm.naxa.collect`, version 0.33, code 33, API 26 à cible 36 |
| SHA-256 de l’APK non signé | `71320e812a1de06c9e8101ee41930a7a4b735eed4feb4e04bab9069406eee3a3` |
| SHA-256 du manifeste binaire extrait de l’APK | `b70e53d74290e23845256a25e8863e552595df727b9de123b443dea870e1b996` |
| Compilation et examen Jobly | [52476913624](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52476913624/job/162341769745), workflow `03b16804c7c7286593e5653803fbbc7b0877cd75` |
| Configuration à la construction | Les cinq champs d’organisation et d’annonces et les trois champs pilotes sont vides. |

Le dossier privé conserve le manifeste Android compilé, sa lecture AAPT, les métadonnées Gradle et le manifeste technique de la revue. Le transfert du runner est chiffré et authentifié, et les empreintes sont recalculées à réception. Le contrôle du contenu porte notamment sur les marqueurs de laboratoire connus, les noms et extensions de ressources interdits et les fichiers de test. Il ne vaut pas attestation d’absence de toute vulnérabilité.

## Écart traité et contrôles ciblés

Le code 32 contenait dans les sources communes des adresses de boucle locale pour la connexion et la récupération. Le parcours configuré sélectionnait déjà le projet de l’organisation. Le repli local a été retiré du code commun. Seule la variante debug possède le transport local et lit la configuration d’essai. Les variantes pilot et release refusent ce transport, y compris pour les liens de récupération sans origine. L’origine HTTPS de l’organisation doit toujours correspondre exactement au projet autorisé.

- [Jobly 52475735860](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52475735860/job/162337899125) a compilé la Release et réussi neuf contrôles JVM, trois sur chacune des variantes Debug, Pilot et Release. L’examen avait validé l’alignement, la version, les permissions, l’absence de signature et les marqueurs de banc. Une assertion de la sonde sur les chemins physiques des trois images a ensuite échoué. Le job global a donc échoué. Aucun paquet n’a été archivé depuis cette première exécution.
- [Jobly 52476913624](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52476913624/job/162341769745) a repris la seule construction Release et l’examen du paquet. Les trois ressources ont été contrôlées par leurs noms Android dans la table AAPT et par leurs empreintes binaires d’origine dans le paquet. Les neuf tests n’ont pas été rejoués. La première et la seconde construction ont le même SHA-256.
- [Jobly 52475974545](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52475974545/job/162338690907) a exercé la vue de statistiques sur API 35, en anglais sombre, avec texte à 200 %, animations désactivées et paquet debug privé de permission Internet. Le geste annulé conserve le mois. Après le passage à la période suivante, le montant cible est directement accessible, sans libellé de transition. Le compteur et le tracé restent identiques sur deux échantillons séparés de 512 ms à l’horloge Compose. Les deux jours adjacents sont reliés et aucune ligne ne traverse la période sans saisie. L’activité de démonstration est isolée et les seules données sont synthétiques.

## Mesure et limites

Un APK sans signature ne peut pas être installé pour mesurer ses trames ou ses temps d’ouverture. Aucune trace d’exécution Release, aucune cause de ralentissement, aucune performance du paquet officiel ne sont déduites des temps de compilation ou de l’émulateur debug. La mesure des trames, l’essai d’installation et la mise à niveau avec conservation des données restent à effectuer sur la construction admise. Les 181 repères restent attachés à leurs preuves historiques.

## Conditions restant à établir

Les 78 recettes internes et les 15 acquis historiques demeurent rattachés à leurs preuves. Aucun des six verdicts partiels n’est reclassé par un examen de l’APK sans signature. Les références réglementaires et les décisions humaines relèvent des établissements concernés.

| Critère | Preuve interne conservée ou ajoutée | Condition non démontrée |
|---|---|---|
| P001 · Périmètre autorisé | Contrôles de dates et de portée sur banc. Les refus d’accès et le cloisonnement restent inchangés. | L’établissement vérifie la source officielle, la validité et les activités couvertes avant toute utilisation réglementée. Aucun agrément n’est attribué par Collect. |
| P030 · Capacité et risque | Calcul sur flux déclarés et refus si le disponible ne couvre pas l’échéance. | Les pièces authentiques, l’analyse contradictoire et la décision de l’analyste ne sont pas produites par le banc. |
| P075 · PCEMF | Équilibre de l’écriture et refus de l’auto-visa sur plan d’essai. | Version applicable du plan de comptes confirmée, correspondances validées et visa comptable indépendant. |
| P078 · États prudentiels | Balance locale et revue séparée du visa. | Modèle et période applicables, revue humaine et validation des états par les responsables compétents. Aucun dépôt. |
| P095 · Annonce et installation | Le lecteur HTTPS du code 31, son acceptation et ses huit refus restent rattachés au [job 52467228257](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52467228257). Le contrôle Release distingue les paramètres absents de tout service opérationnel. | Canal agréé par le propriétaire, hôte HTTPS et SPKI contrôlés, annonce authentifiée du vrai binaire, téléchargement privé et installation consentie sur la version historique. |
| P098 · Qualification de version | Révision Android et vérifications du binaire de revue décrites ci-dessus. | Admission sélective, bilan QA du paquet officiel exact, signature historique, nouvelle empreinte après signature et validation finale avant diffusion. |

## Déploiement et admission

L’[inventaire des onze dépendances et des cinq paramètres](../../0.30-30/revue/ADMISSION-CONTRATS.md) reste la référence documentaire. Aucun secret ou paramètre hébergé n’a été interrogé. Aucun raccordement n’a été supposé. La lecture de code établit le besoin de `NAXA_COLLECT_ORG_PROJECT`, `NAXA_COLLECT_ORG_PUBLISHABLE_KEY`, `NAXA_COLLECT_ORG_SITE`, `NAXA_COLLECT_NOTICE_HOST` et `NAXA_COLLECT_NOTICE_SPKI`. Les trois champs institutionnels définissent ensemble l’organisation autorisée. Le couple d’annonces vérifie séparément la provenance des publications. Le manifeste Android décrit les composants et les permissions. Il ne remplace pas l’annonce de version authentifiée.

Les onze entrées à raccorder restent la décision `collect_reserved`, l’émetteur institutionnel à substituer à `collect_lab_finance`, les membres, régions, caisses et agences, l’historique de réclamation et son contrôle d’immutabilité, le référentiel des institutions, les dossiers de règlement et leur journal. Le référentiel financier de laboratoire est exclu de toute alimentation en production. Le [plan du lot 044–046](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/9001011be90eedae65e0feb31532b08b3703d987/docs/apps/naxa-collect/deploiement-044-046/PLAN-CODE29.md) reste suspendu, en préservant les huit objets existants, leurs propriétaires, RLS, ACL et déclencheurs.

Le dernier inventaire documente la provenance commune `2825ba42` et deux paramètres d’annonces encore non raccordés dans le script de diffusion. Ce constat historique ne vaut pas nouvelle lecture de la configuration protégée. Après attribution du créneau par le pilote, le mainteneur doit examiner uniquement la ligne Collect, les cinq paramètres autorisés et le canal de publication. Refuser la signature si la branche, l’arbre, la version ou les valeurs de confiance ne correspondent pas. Construire avec le profil approuvé puis vérifier le paquet final et la compatibilité de mise à niveau. L’APK d’examen sans profil doit rester inactif.
