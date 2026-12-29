# Lecture des offres · changement et annulation

## Périmètre

Ce dossier est une proposition réversible. Aucune commande de livraison n’a été lancée. Seule la lecture GET de `app/api/jobs/route.ts` est concernée côté Vercel. L’application déployée à la lecture était `dpl_HKpSLy5vZ3Y13tyG5s6r595RMS8K`, READY sur `bcae09566a22b1ff059bb1913c1cae5d20bafc8e`. Ce point de départ comporte déjà `af2`. Ne pas y superposer le précédent patch de marché construit avant cette évolution. Les fichiers de langue et du flux partenaire présents dans l’overlay sont les copies de cette révision Vercel. Ne pas déployer l’overlay entier, le modèle privé, les fixtures, le worker ou les routes POST avec le changement de lecture.

**Sans nouvelle permission de collecte**, le client peut, sur le catalogue dont l’affichage est déjà autorisé, proposer un pays de recherche au Talent lorsque le profil ne le donne pas, filtrer avant les pages de 500, différencier disponibilité et score, consulter une fiche sans date limite, préserver la décision de candidature existante et les cartes partenaires autorisées. Le choix explicite ne modifie pas le profil et ne donne pas accès aux cartes d’un autre marché. Les cartes `af2` restent limitées à la première page locale non filtrée d’un profil reconnu. Les cartes partenaires ne rejoignent pas le dépôt de CV ni les compteurs Jobly. Extrait RemoWork limité à 300 caractères Unicode avec attribution et URL d’origine. Pas de modification des CGU, privilèges, droits de candidature, calendriers, dates des annonces ou abonnements.

**Autorisations distinctes** pour toute nouvelle collecte, restauration, prolongation, nouvelle ingestion durable ou nouvelle diffusion de texte. La signature Android et l’activation du traitement serveur des candidatures ne sont pas incluses. Contrôler séparément la conformité des contenus déjà en stock avant diffusion.

## Préparer une branche isolée à la révision vérifiée

Définir DOSSIER sur le chemin absolu de ce dossier privé hors de la copie de travail Jobly. Contrôler le dépôt et vérifier la révision active ainsi que l’absence de travail concurrent. Toutes les commandes ci-dessous s’arrêtent en cas d’écart. En cas de nouveau déploiement, refaire la comparaison des dépendances et préparer une nouvelle préimage.

```bash
set -euo pipefail
test "$(git rev-parse HEAD)" = bcae09566a22b1ff059bb1913c1cae5d20bafc8e
test -z "$(git status --porcelain)"
test "$(git branch --show-current)" = jobly/lecture-cm-pilote
f=app/api/jobs/route.ts
printf '%s  %s\n' b5558514d8ce52752ae42df5fc48fb04925c806f74efbeb05bd3f273eb64b2d2 "$f" | sha256sum --check
printf '%s  %s\n' 129099a56927da196e61bdddd2b11e4cf32995b9ed04915ce03b91ae62e2d70f "$DOSSIER/lecture.patch" | sha256sum --check
git apply --check "$DOSSIER/lecture.patch"
git apply "$DOSSIER/lecture.patch"
printf '%s  %s\n' 10160a665cec4ea3681c4c5b9c81ca5674042fec1dcf3638a8edb6709df579c8 "$f" | sha256sum --check
test "$(git diff --name-only)" = "$f"
```

Après validation du pilote, préparer un déploiement serveur distinct sur le projet Jobly existant, puis le client au créneau de signature. Vérifier réponse 200 et demande de marché sans profil reconnu, refus des substitutions, total de la pagination locale, passage liste → fiche et séparation du flux partenaire. Contrôler les filtres, les droits de plan, la disponibilité réelle et les erreurs 4xx/5xx. Ne lancer ni POST de candidature réelle ni rafraîchissement de source pour cette validation.

## Retour arrière ciblé

Sur une branche isolée issue du déploiement contenant uniquement ce changement de route, confirmer qu’aucune autre modification n’a été apportée à ce fichier. En cas d’écart, suspendre et rapprocher les versions sans forcer. Pour annuler aussi le client, arrêter sa diffusion avant le retour serveur. Conserver le code 15 signé comme historique, jamais de désinstallation, de régression de version forcée ni d’effacement de données. Pour un terminal déjà mis à jour, préparer un correctif ultérieur signé avec le même certificat et un code strictement supérieur.

```bash
set -euo pipefail
test "$(git branch --show-current)" = jobly/lecture-cm-retrait
test -z "$(git status --porcelain)"
f=app/api/jobs/route.ts
printf '%s  %s\n' 10160a665cec4ea3681c4c5b9c81ca5674042fec1dcf3638a8edb6709df579c8 "$f" | sha256sum --check
printf '%s  %s\n' 879b327d5fb36ef3be0750b8eac4db0ec40eb4b672583a5d10215159dc620806 "$DOSSIER/retrait.patch" | sha256sum --check
git apply --check "$DOSSIER/retrait.patch"
git apply "$DOSSIER/retrait.patch"
printf '%s  %s\n' b5558514d8ce52752ae42df5fc48fb04925c806f74efbeb05bd3f273eb64b2d2 "$f" | sha256sum --check
test "$(git diff --name-only)" = "$f"
```

Livrer uniquement le retrait approuvé par le canal existant. La révision antérieure rétablit aussi le risque de page mondiale quand le pays est absent. Le client récent refuse de présenter le repli mondial comme local. En cas d’incompatibilité, suspendre la nouvelle recherche jusqu’au rétablissement du couple client et route. Aucun retour de base, aucun changement de fenêtre et aucune nouvelle collecte ne sont nécessaires.
