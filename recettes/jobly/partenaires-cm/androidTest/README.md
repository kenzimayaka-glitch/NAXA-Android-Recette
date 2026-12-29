# Jobly · Recherche et fiche partenaires CM sur Android

## Emplacement et périmètre

Le banc utilise le code de référence [Jobly 2fe020b1](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b/apps/android) et le [registre des 117 destinations](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/docs/qualification/JOBLY-117-DELTA-20261229.tsv). Les trois sources privées vont exclusivement dans le jeu de sources `app/src/androidTest/java/com/jobly/android` d’une copie éphémère. Le point de composition `PartnerJobs` reçoit la liste Jobly native par un emplacement Compose et la fiche interne via `NativeJobDetailData`. Le banc fournit le vrai composant `NativeJobsScreen` et la fiche interne utilise `NativeJobDetailScreen`. Aucun branchement dans l'application installée ou dans le worker.

| État | Jobly | Partenaires CM |
| --- | --- | --- |
| J-073 · Recherche | Compteurs, filtres et route internes existants. Témoin sur site à Douala. | Panneau distinct, compteur du rendu uniquement, télétravail explicitement ouvert depuis le Cameroun. Recherche locale par titre et entreprise, catégorie et source cumulables. Aucun résultat et effacement des filtres. |
| J-072 · Fiche | Identifiant et origine internes transmis à la route existante. | Carte en mémoire, jamais convertie en `NativeJobsOffer`. Titre, entreprise, source, métier, localisation distante et date UTC fournie par la source. Extrait RemoWork seul. Le bouton de source revérifie la carte au clic. |
| Retour ou perte d’accès | Routes de l’application inchangées. | Retour à la sélection et à la recherche. Retrait du détail si la carte sort du lot. Pause, reprise et fermeture gérées par le cycle de vie de l’activité. |

Les catégories sont des facettes éditoriales dont le banc simule le rattachement à un canal. Le fournisseur de facettes doit être validé séparément. Aucune catégorie inférée par IA. Le contrôle d’affichage du couple source et pays reste indépendant des données de l’annonce. Le délai de mémoire limite l’utilisation. Seule la valeur `expiresAt` communiquée par la source renseigne la date de clôture. Si elle manque, la fiche le dit. Le duplicata Android de [PartnerDisplay.kt](../PartnerDisplay.kt) est limité à l’exposition de cette échéance facultative sur la carte vérifiée. Le module validé sur JVM demeure inchangé.

## Parcours et limites

Les épreuves FR clair, EN sombre et AR clair couvrent le passage depuis la liste Jobly, le filtre de catégorie, la recherche sans résultat, la remise à zéro, le choix de la source, la recherche insensible à la casse, la fiche et la remise du lien exact à un récepteur en mémoire. Elles vérifient aussi le sens de la mise en page, le retour par le répartiteur Android, la conservation du terme, puis l’ouverture d’une offre Jobly sur sa route d’origine. Les liens ne sont jamais transmis à un navigateur sur le banc.

L’épreuve de retrait traite l’absence d’échéance, le résumé autorisé, la disparition de RemoWork, le lien attribué We Work Remotely, la disparition de sa carte à la reprise, la révocation d’Himalayas, la clôture au clic et le changement de session. Les contrôles sont effectués avec des droits et horloges synthétiques. Aucun compte ni flux réel.

Le décompte des 117 ID et la comparaison Git des sources de production attestent la stabilité du périmètre. Seuls les parcours concernés sont exécutés. La qualification ne mesure aucun volume réel et ne valide aucune ingestion, candidature, transmission à une IA, persistance ou permission supplémentaire. Les autres langues de l’application conservent le parcours Jobly. Aucune activation ne découle de ces preuves. Les [conditions et limites de présentation](../README.md) continuent de s’appliquer.
