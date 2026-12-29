# Addendum au cahier des charges et au prompt Android Jobly · 29 décembre 2026

Décision de Mayak pour les deux profils. Les conditions, quotas fonctionnels, commissions et Events restent inchangés. Le tarif annuel donne douze mois d'accès pour dix mensualités. Tous les montants sont des francs CFA (XAF).

| Espace | Start mensuel | Premium mensuel | Pro mensuel | Start annuel | Premium annuel | Pro annuel |
|---|---:|---:|---:|---:|---:|---:|
| Talent | 1 000 | 4 000 | 5 000 | 10 000 | 40 000 | 50 000 |
| Recruteur | 2 000 | 10 000 | 15 000 | 20 000 | 100 000 | 150 000 |

## Accès et confirmation

Dans l'espace Talent, conserver le renouvellement et les codes promotionnels existants. Dans le profil entreprise J-107, proposer la même lecture mensuelle et annuelle après obtention du profil et vérification du rôle recruteur. Les écrans gardent la hiérarchie et les couleurs de leur espace. On n'ajoute ni onglet ni destination. Rendre les montants consultables sans opérateur disponible. Montrer le montant retenu à la confirmation. Le serveur tranche l'éligibilité, le rôle local ne confère aucun droit.

Le formulaire natif exige une grille complète de trois lignes uniques du bon produit en XAF et le tarif approuvé pour chaque période. Une grille ancienne ou incomplète bloque une nouvelle commande. Un changement de session invalide le ticket du formulaire. Le Web actualisé inclut le montant affiché dans la demande et l'identité de la commande. Le serveur refuse un montant fourni devenu caduc par HTTP 409. Le paramètre reste facultatif pour les anciens clients. Contrôler les anciens onglets Web déjà ouverts avant bascule. Une commande en attente conserve son montant enregistré. Une attente n'ouvre aucun droit. La vérification confronte le paiement, le produit, la référence et l'abonnement actif. Ne pas déclencher de débit pour la recette.

## Préparation serveur et retour arrière

1. [Preuve des préimages et des entrées](preuves.json). Revalider les deux empreintes de départ et le déploiement actif. Reprendre la comparaison en cas de dérive. Le changement proposé touche seulement `lib/billingCatalog.ts` et `app/abonnement/page.tsx`. Aucun changement SQL, Events, candidature, planification ou fournisseur. Ne pas appliquer l'arbre candidat entier.
2. [Correctif](tarifs.patch) et [inverse](retrait.patch). Contextes et tailles des blocs vérifiés par application stricte en mémoire dans les deux sens, égalité exacte des textes des deux fichiers. La compilation complète Next et la bascule Vercel ne sont pas attestées. Dans un arbre propre de la révision active, contrôler `git apply --check` et monter la préversion autorisée avant publication. Comparer les douze devis Web et Android sur le même profil serveur, le refus d'un ancien devis, l'absence d'opérateur et la reprise d'une commande antérieure. Vérifier le maintien des fonctionnalités du plan et du terme annuel. Les essais ciblés des gestionnaires utilisent un stockage isolé en mémoire.
3. Faire valider le périmètre serveur et Web au pilote avant mise en service. L'ancienne autorisation du seul GET catalogue ne couvre pas les tarifs. Au moindre écart de montant ou de droits, suspendre la bascule, vérifier les empreintes du correctif puis appliquer uniquement l'inverse sur les deux fichiers non divergents. Ne pas réécrire les paiements ou abonnements existants. Le client 16 bloque alors les nouvelles commandes sur l'ancien tarif. Aucune manipulation de l'environnement commercial exécutée dans ce dossier.

Les cinq contrôles Android ciblent deux historiques, l'intégrité des devis et des liaisons de notification, le renouvellement Premium Talent FR et Recruteur EN, et la lecture arabe agrandie. Le banc n'émet aucun SMS. Le contrôle physique de fluidité est expressément dissocié par le propriétaire. Les critères fonctionnels et de présentation du prompt maître restent en vigueur.
