# Jobly Android · préparation de la distribution native, code 16

Produit **com.jobly.android 0.1.15**, code 16. Candidat non signé et non déployé. Le code 15 signé reste intact. Aucune demande d’installation.

## Chaîne de révision

1. La [base cumulée privée](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/99db24e22b3908cff4c93db74a540a501656852b/candidats/jobly) et la [continuité de départ](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/commit/b33e594059f2b2d448822a467ae2e84ea75fb600) conservent les quatre preuves du [banc antérieur](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52476792038). Aucun rejeu de C01StudioTest ni OfferLabTest.
2. Le [premier contrôle](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52480633513) sur `18a7009d4b053d253d287b2154fe629e37159b30` a échoué à la compilation des tests. Six appels à la méthode de décision manquaient de version. Deux jeux d’essai ont été actualisés, avec contrôle de la valeur transmise.
3. Le [candidat produit](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/c9b33041964cb3c8f4c25d4f86ac711c105af1b3/candidats/jobly) et son [exécution Jobly](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52482712604) ont passé le contrôle serveur et les deux assemblages publics non signés. **Exécution globale en échec** pour trois scénarios sur chaque API. Le filtre et la ligne présentaient tous deux « Entretien ». La doublure de la liste locale ignorait le paramètre existant remoteCard=af2. Ce dernier défaut touchait les deux parcours de bout en bout. Aucune erreur réelle de candidature n’est déduite de ces échecs.
4. [Dernière source privée](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/c1b7a6508a7dcc9f35d6fb9bcc1175aa06793d8d/candidats/jobly) et [reprise limitée aux trois scénarios](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52485288616). Le contrôle impose le statut sur la ligne cliquable du profil concerné. Le transport de test exige l’URL exacte. [Comparaison des deux manifestes](comparaison.tsv) et même base Git Jobly `2fe020b17c219b71614be083064020414c8f6d7b`. Sur 33 fichiers superposés, seuls Focus16Test.kt et JoblyTwoRoleCycleTest.kt ont changé. Les 28 fichiers hors androidTest sont identiques. Aucun nouvel assemblage Release attribué à la reprise.

## Contrôle binaire du candidat c9b33041

| Variante | Octets | SHA-256 |
| --- | ---: | --- |
| release | 121 011 418 | `35f020711b28c33485b8194041b022e2301190fc365e04000924cd0f3e1eb3ea` |
| nativeRc | 121 011 418 | `21cc3c0310f56d623d692c62e0284112d3c78d5c55733309026b2eb523c76e11` |

Le contrôle AAPT impose JoblyDeskActivity, la version et le package. Les deux variantes sont non débogables, sans RECEIVE_SMS. Vérification de l’origine Vercel et de l’absence des marqueurs de laboratoire recherchés, de localhost et de GLB embarqué. Les tests sont effectués sur la variante instrumentée, distincte des deux variantes non signées. Leurs empreintes ne sont pas celles d’une future version signée.

## Résultats sur le premier banc instrumenté

Sur API 26 et 35, succès de focus, favorite, adviser et rejectMismatchedAcknowledgements. Huit réussites sur quatorze avant reprise. Le défilement de la mire passe de 0 à 2 450 puis 0 sur API 26, de 0 à 2 657 puis 0 sur API 35. La mire n’est pas une photo. Le favori RTL est sélectionné, puis retiré en mouvement réduit, sans ajout au lot. La version inchangée, la version antérieure, l’origine candidat et le conflit 409 sont refusés.

J’IA sur la surface native du conseiller Recruteur est mesurée avec un modèle de banc injecté. Sur un échantillon de 96 × 96, API 26 a montré 3 607 couleurs distinctes parmi les pixels d’alpha supérieur à 128 et 5 149 pixels totalement transparents. Sur API 35 les valeurs sont de 3 587 et 5 152. À cet instant, 44 et 53 soumissions respectivement pour cinq horodatages distincts dans chaque test. Ces nombres ne caractérisent pas la vitesse de rendu sur téléphone. Aucun essai vocal ou compte réel.

| Vue Android synthétique | API 26 | API 35 |
| --- | --- | --- |
| Historique Talent | [PNG](history-26.png) | [PNG](history-35.png) |
| Dossier retiré Recruteur | [PNG](inbox-26.png) | [PNG](inbox-35.png) |
| Conseillère Recruteur R2 | [PNG](recruit-26.png) | [PNG](recruit-35.png) |

[Poids et empreintes des six originaux](images.json) · [Extraits contrôlés du premier banc instrumenté](mesures-52482712604.txt). Le dossier retiré présente les trois dates et la référence. Aucun bouton de décision sur cette fiche. Le conseiller est testé dans son composant natif avec une histoire synthétique vide. Le rendu ne qualifie pas une session commerciale complète, le vestiaire ou une licence de distribution.

## Reprise des trois parcours

Les trois cas corrigés sont passés sur API 26 et 35, soit six réussites sur six. Les tests publishedOfferToInterview et refusalAndCrossRoleIsolation relisent la décision dans l’historique Talent après contrôle du reçu Recruteur. Ils vérifient un seul dépôt et le refus des accès entre rôles. Le test decision vérifie les quatre refus, l’annulation sans écriture, la confirmation unique et le statut actualisé dans la ligne de la bonne personne. Tous utilisent des doublures locales.

Le rapprochement donne **14 contrôles instrumentés distincts réussis sur 14** sur les deux versions Android cumulées, dont huit dans la première exécution et six en reprise. Le gestionnaire serveur totalise séparément 12 cas sur 12. Aucun résultat de la première exécution n’a été réécrit.

[Décision API 26](decision-26.png) · [Décision API 35](decision-35.png) · [Empreintes](images-decision.json) · [Mesures de reprise](mesures-52485288616.txt)

## Changements intégrés

- **J-045, J-097 et J-098.** Dans les listes et le tableau ATS, la recherche inclut la référence du dossier. L’identité des lignes des listes reste stable si les identifiants sont présents et uniques. La date d’envoi est étiquetée séparément de la date de création. La chronologie utilise uniquement les événements disponibles. Les traductions ajoutées couvrent les principaux états et les dates arabes. Aucune nouvelle lecture d’un CV ou d’une coordonnée.
- **Décisions.** Le client recopie le champ updatedAt de la réponse consultée, sans arrondir les fractions de seconde. Il exige que le reçu porte le bon dossier, la décision demandée, l’origine RECRUITER et un instant strictement postérieur. Le serveur maintient l’égalité de version et de statut dans la mise à jour et renvoie un conflit après retrait, y compris sans version transmise par un client historique. La lecture de l’archive reste autorisée au seul titulaire des droits existants. Les erreurs internes ne sont plus renvoyées au client sous forme de message brut. Aucun schéma modifié.
- **J-057 et J-116.** Portée de session resserrée au décodage du portrait. Plan translucide et détourage de la couche d’accent sur l’accueil uniquement. Défilement préservé, animation neutralisable. Les commandes et la source de l’image ne changent pas.
- **J-072 et J-080.** Le cœur suit le favori local de la fiche réelle, sans modifier le panier. Aucun réseau ni historique de candidature pour ce geste. La pile de navigation adapte le sens du mouvement au RTL.
- **J-021 et J-106.** Le modèle R2 reste réservé à la démonstration privée. Aucun changement du visage, des proportions ou des matériaux. Le banc distingue le nombre de soumissions du nombre d’horodatages de surface distincts. Il ne mesure ni fréquence physique, ni latence audiovisuelle.
- **Distribution.** Sous la propriété joblyPublicDistribution=true, les variantes release et nativeRc prennent toutes deux le manifeste publicRc. Sans cette propriété, la configuration historique reste intacte. La préparation de distribution requiert le contrôle du lanceur et du manifeste sur le binaire exact. Ne jamais livrer les binaires du banc.

## Méthode et limites

Le banc utilise des réponses de transport synthétiques, des rôles séparés et une activité Compose de débogage sans accès Internet. Les captures sont prises uniquement dans la fenêtre de démonstration non sécurisée, après vérification de son identité. FLAG_SECURE demeure en place dans l’activité de production. Le serveur est éprouvé en chargeant le gestionnaire PATCH réel avec utilisateurs, requêtes et stockage substitués en mémoire. Ce contrôle n’est pas un nouvel essai de la base. La preuve SQL et les quatre scénarios précédents demeurent rattachés à leurs sources antérieures.

La variante de travail à configuration publique n’est jamais signée pour distribution. Les binaires de test sont éphémères. Le certificat du code signé 15 ne peut pas être attesté sur un candidat non signé. Aucun accès au Honor, au runner physique ou à la production. Aucun envoi, appel fournisseur, ajout de compte, migration, changement du planificateur ou dépense.

[Correspondances des 117 destinations](routes.tsv) · [Revue détaillée du prompt](interface.md) · [Registre documentaire CM](sources-CM.md) · [Plan de découverte antérieur inchangé](../DECOUVERTE.md)


Les trois retraits du workflow temporaire Jobly ont rétabli l’arbre de base après chaque exécution. Révisions `089e5bf00f78c0e96f697529ff7625eaf59e8f6a`, `72e7c2c5ee101ff2772ba4a35efaa726a552dd08`, `83236f3891269813a462d817039690795aeceb08`.

## Rectification du 29 décembre 2026 · ordre des appareils

Le [journal de 52482712604](suite/mesures-52482712604.txt) montre que le banc a exécuté l’API 35 en premier, puis l’API 26. Les valeurs de la mire et de J’IA ont été attribuées dans l’ordre inverse dans le récit initial. Les mesures corrigées remplacent cette attribution.

| API | Défilement en pixels | Soumissions | Horodatages distincts | Couleurs | Pixels transparents |
| --- | --- | ---: | ---: | ---: | ---: |
| 35 | 0 → 2 450 → 0 | 44 | 5 | 3 607 | 5 149 |
| 26 | 0 → 2 657 → 0 | 53 | 5 | 3 587 | 5 152 |

Les fichiers identifiés par le SDK de chaque émulateur, les empreintes et les verdicts sont inchangés. La [suite des contrôles](suite/README.md) documente les résultats suivants séparément.
