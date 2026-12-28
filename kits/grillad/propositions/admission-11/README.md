# GrillaD · Proposition d’admission commerciale à deux origines

**Non activée. Aucun pouvoir de signature.** Dossier de revue sur branche privée. Ni workflow installé, ni action sur les protections, les dépôts principaux, les fixtures, la clé ou le téléphone. Aucun droit d’exécution commerciale attaché au dossier.

## Décision unique soumise au propriétaire

**Approuver ou refuser le principe d’une nouvelle politique qui exige le code privé et l’historique protégé chez Audrey, avec l’exécution des sept suites et de la publication exclusivement dans un dépôt privé dédié sous Jobly, liés par attestations vérifiées indépendamment.**

Je recommande cette séparation. Elle conserve la vérification de l’identité réelle des deux dépôts, empêche le réemploi d’une remise propriétaire et isole l’exécution des applications qui utilisent le main partagé. Un accord autoriserait la préparation de la migration sous revue. Il ne constituerait ni une approbation de distribution, ni un mandat pour rendre privé le monorepo partagé, créer un dépôt, engager un coût, transférer une clé ou modifier les droits. Sans accord, la politique reste fermée. Un créneau sur main ne traite pas le problème.

## État réel du code 11

[Android 1.0.4 (11)](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/07ef9155253043d908ece59845ca51f31da2e33e) · [continuité préservée](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/63977dc7cd299d4242efb36f5400fd460072f303/docs/grillad/GRILLAD_CONTINUITE.md) · [relevé GitHub](observed.json). Le dépôt source est public. Aucun des sept succès officiels sur ce SHA. Les huit tests Android déjà acquis n’ont pas été rejoués. Les engagements partenaires et Drive restent indépendants.

Les deux pages de comparaison GitHub (100 + 85) donnent une [chaîne de 185 commits](ancestry.tsv), un seul parent par commit. Chaque parent est exactement le précédent à partir de `cb85d9435aa19f8c6deaa187a69218d04396d390`. L’arbre terminal est `85b08a3803026f14ea65c77d6ef01b201077060d`. Les entrées de premier niveau différentes sont `.github`, `apps`, `docs`, `scripts` et `supabase`. Dans `apps/android` et `apps/web`, seule l’entrée GrillaD diffère à ce niveau de lecture. Il s’agit d’une preuve de filiation issue des métadonnées GitHub. Elle n’atteste ni les revues ni une approbation d’intégration.

Le mode propriétaire prévu par Gradle et le circuit historique sont distincts. Les six premières procédures appellent des scripts qui refusent l’origine Jobly. Dans la septième, la ligne 15 de `scripts/grillad/cloudflare-pages-build.mjs` exige elle aussi Audrey pour Replay. Des fixtures seules ne résoudraient donc pas la provenance. Le mode de qualification interne et le témoin de la clé ne remplacent aucun de ces sept résultats.

## Dossier à examiner

1. [Delta normatif et marche arrière](DELTA.md) · [localisation des contrôles et empreintes](surfaces.tsv). La migration impose une nouvelle révision après intégration contrôlée. Le code 11 reste une ancre immuable.
2. [Contrat des API et attestations](API.md) · [politique inerte](policy.json). 16 cellules du socle, 20 parcours Auth locale, deux jobs Replay et quatre contrôles Android, puis contrat hébergé et précontrôle de signature. Les identifiants futurs non approuvés restent nuls.
3. [Modèle de décision](policy_model.py) · [contre-épreuves](test_projection.py) · [reçu de test](proof.json). Aucun appel réseau ni accès aux clés dans le modèle. Les projections sont des entrées de test. Il n’existe aucun chemin de décision « signer » dans ces fichiers.

## Preuves et limites

[Jobly 52393449764, job 162063559417](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52393449764/job/162063559417) a exécuté uniquement les contre-épreuves sur le [lot de revue privé](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/e8d21ea871e12459bdbe746ed798923ee1b25fe5/kits/grillad/propositions/admission-11). Le banc Ubuntu jetable a reçu les quatre fichiers sous chiffrement avec contrôle SHA-256, puis exécuté les tests dans un processus sans variables d’environnement héritées. [Retrait vérifié](https://github.com/kenzimayaka-glitch/NAXA/compare/54512792143d08443aebea170b9fd9c0bebb3a26...ebc8cab516bf8a33b46a4ea2e7c995521922a464) avec zéro différence de fichiers. Les exécutions Kiosko sont indépendantes.

| Contrôle synthétique | Résultat |
|---|---|
| Source, exécuteur, historique, fraîcheur, accord et identité du certificat | 34 refus |
| Neuf procédures, une suppression et 34 divergences de run, SHA, branche, dépôt, preuve ou artefact par procédure | 315 refus |
| 44 cellules et contrôles, chacun absent, ignoré ou sans étapes vérifiées | 132 refus |
| Certificat divergent et doublons de run, pièce, job ou cellule | 5 refus |
| Total | 486 rejets sur 486 |
| Politique livrée sans rattachement approuvé | Rejet |
| Témoin synthétique entièrement renseigné | Revue uniquement |

**Ce qui reste à implémenter après décision.** Le collecteur API, la validation cryptographique des attestations, le registre anti-rejeu, la vérification des revues et l’isolation du signataire ne sont pas opérationnels. Les tests portent sur les décisions du modèle, pas sur ces services ni sur des attestations réelles. Les sept suites devront s’exécuter effectivement sur les mêmes objets de la future révision, avec les véritables fixtures autorisées. Il faudra alors obtenir l’accord du propriétaire sur le dossier exact et contrôler l’installation et la mise à niveau avant distribution.
