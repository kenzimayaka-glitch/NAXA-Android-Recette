# Changement normatif proposé · aucun patch directement applicable

Tous les emplacements, numéros de ligne et identifiants Git du code 11 sont dans [surfaces.tsv](surfaces.tsv). Les identifiants constituent les préconditions de revue, jamais une autorisation de remplacer un fichier qui a évolué. Les modifications futures sont indivisibles. Pendant la transition, conserver l’interdiction de publication.

## Autorité et source

```diff
- Même identité GitHub pour le dépôt de code et le runner de publication.
+ Deux autorités indépendantes, toutes deux privées et toutes deux obligatoires.
+ Source = Audrey #1457255045, propriétaire #337470304, ref historique protégée.
+ Exécution = dépôt privé dédié du propriétaire Jobly #287622093, ID exact approuvé.
+ Exécution uniquement depuis le main protégé du dépôt dédié et son SHA de contrôle épinglé.
+ Comparer nom et ID immuables, propriétaire, origine du head, définition, ref et jeton OIDC.
+ Aucun mode alternatif combinant ancienne et nouvelle politique par une condition OU.
```

La proposition retient un dépôt Jobly privé dédié pour isoler le code, le signataire et les données de recette. Le dépôt Jobly/NAXA public sert seulement aux essais non sensibles autorisés. Le dépôt privé de recette physique héberge la proposition inerte. Aucun de ces deux dépôts ne reçoit la clé. Aucun changement de visibilité, de droits ni création de dépôt dans cette passe. Le futur dépôt, le SHA de contrôle, le propriétaire approbateur et le certificat restent volontairement non renseignés. Valeur absente = refus.

## Delta à soumettre dans une nouvelle révision après décision

| Point | Modification sous revue | Invariants |
|---|---|---|
| Gradle ligne 5 | Remplacer uniquement le couple identité Audrey / branche du runner par la vérification de l’autorisation de recette de cette suite, liée aux deux origines. | Conditions locales, hôte et port bornés, aucune distribution depuis ce mode. |
| Gradle ligne 24 | Exiger le contexte Jobly authentique et un reçu d’admission de distribution éphémère, vérifié par un contrôleur indépendant du checkout. | HEAD Git réel de la source = SHA qualifié, application connectée, quatre paramètres Firebase, version injectée, signature requise, interdiction de produire une release locale ou non signée. |
| Gradle lignes 67 et 90 | Garder le code de qualification et la remise propriétaire inchangés et inéligibles. | Aucun APK `GRILLAD_OWNER_PACKAGE`, debug, de recette ou de qualification n’est convertible en distribution. |
| Six scripts shell | Remplacer uniquement le contrôle de l’origine d’exécution par celui de la délégation exacte du job autorisé. | Branches sources approuvées, marqueurs de recette, boucle locale, entrées, droits, nettoyages et codes de refus conservés. |
| Construction Replay ligne 15 | Vérifier le job délégué de Replay relié au commit privé. | Conserver URL imposée, authentification, Chromium, deux identités de recette habilitées, installation et contrôles de droits sans interception. Aucun déploiement Web. |
| Sept définitions historiques | Conserver les originaux comme références inactives et dériver les graphes Jobly lors d’une revue, sans exécuter un YAML fourni par le candidat. | Comparaison cas par cas des commandes, configurations, assertions, artefacts attendus, nettoyages et limites. Épingler les dépendances d’Actions à des SHA revus. Aucune assertion supprimée, aucun échec ignoré. |
| Contrôleur commercial | Remplacer la recherche des succès sur le SHA du runner par une jointure des deux origines, décrite dans [API.md](API.md). | Sept suites complètes, contrat hébergé, précontrôle de la clé historique, approbation explicite puis environnement protégé. La condition de confidentialité porte aussi sur Audrey. |

**Point de migration Firebase.** La procédure actuelle écrit `GITHUB_SHA` dans `apk-delivery/SOURCE-COMMIT.txt`. Sur Jobly cette valeur identifierait le contrôleur. Le futur fichier doit contenir S après vérification, avec J dans un fichier séparé. Pour les groupes de concurrence et les noms d’artefacts, utiliser C et l’identité de l’exécution, sans détourner les variables de GitHub. Conserver la vérification de démarrage et le contrôle des pièces de recette dans le périmètre privé. Aucun artefact Firebase de développement n’est éligible comme lot commercial.

Les gardes du dépôt ne suffisent jamais à autoriser un build. Le contrôleur de confiance doit vérifier la provenance avant de charger Gradle ou tout script de la source. Les outils ne doivent pas recevoir de booléen de confiance ni d’identifiants GitHub réécrits. L’autorisation future doit être authentifiée hors du checkout, liée à la campagne, au job et à l’usage, non réutilisable et à durée limitée. Son vérificateur et ses racines de confiance sont épinglés par la politique indépendante. Aucun secret de production accessible aux suites.

## Historique et réversibilité

Le point de départ est `cb85d9435aa19f8c6deaa187a69218d04396d390`. La comparaison GitHub donne ce même commit comme base commune avec `07ef9155253043d908ece59845ca51f31da2e33e`, 185 commits d’avance du candidat et aucun de retard. Le candidat descend donc du point historique. Le point historique ne contient pas encore le candidat. Un transfert de fichiers ne modifie pas cette relation.

1. Placer les contrôles de non-exécution Audrey et de confidentialité sous responsabilité du propriétaire avant tout mouvement. Évaluer l’effet sur les autres applications du monorepo. Ne pas déplacer sa branche par ce dossier.
2. À partir du code 11, introduire seulement les changements revus du tableau sur une branche protégée de proposition source. Geler le périmètre Android et toutes les dépendances. Revoir la totalité des commits entrants y compris hors GrillaD, la différence des arbres et les fichiers de gouvernance. Refuser un déplacement en bloc sans ces revues.
3. Faire approuver l’intégration vers la ref historique avec toutes ses protections. Avance directe uniquement si les règles et les revues le permettent, sinon intégration contrôlée par PR conservant les deux historiques. Refuser force, rebase, squash, cherry-pick de substitution et modification concurrente de la base. Si la branche a avancé, refaire la comparaison et la revue avant toute intégration.
4. Retenir uniquement le nouveau commit final S effectivement présent en tête. Vérifier les deux relations d’ascendance par API et par parcours Git complet. Publier un nouveau verrou de campagne. Le code 11 reste l’ancre, aucun succès transféré. Le modèle impose un prochain code supérieur à 11 par prudence si la politique change le build.
5. En cas d’échec, bloquer la campagne et invalider ses autorisations et ses artefacts. Revenir par PR de réversion contrôlée, sans réécrire les références et sans réactiver un ancien chemin de signature. La simple suppression de cette branche de proposition ne modifie aucun produit.
