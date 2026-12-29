# My NAXA · Livraison Web 360 en attente de publication

Projet Pages existant `Naxa.home / naxa-control`. [Source figée](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/eb418275cd06aae4fcde83e35237b438b9049216) et [assemblage Jobly](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52422548509/job/162161820146). Archive de production de 464 290 octets, 35 fichiers. Ne jamais publier les sommes de contrôle ni le répertoire de préparation comme site.

## Contrôles sur le poste de livraison déjà habilité

Vérifier dans Pages que le projet et le compte correspondent, que la production est toujours `e2362440-c5e8-4c81-9356-f3bcd98552d8`, que sa restauration est disponible et que la fenêtre d'essai reste fermée. En cas de dérive ou de session Wrangler absente, arrêter avant toute écriture. Ne créer aucun jeton. Utiliser un répertoire de travail vierge contenant uniquement les fichiers de ce kit.

```sh
set -eu
printf '%s  %s\n' 'a0be5e2f42049a496feb3ab10361ade44b35ff863d590394368faab66675f237' my-naxa-eb418275.zip '74767d29eda86c3cb7d86c357b6b07145bbbd7c04ca26067f6b697b8b04747ba' SHA256SUMS | sha256sum -c -
mkdir dist
unzip -q my-naxa-eb418275.zip -d dist
(cd dist && sha256sum -c ../SHA256SUMS)
test "$(find dist -type f | wc -l)" -eq 35
grep -q '"data-control360":"v1"' dist/assets/Control360Panel-BbE1beII.js
```

## Publication unique par un opérateur habilité

Sélectionner exclusivement le projet existant avec le profil Wrangler déjà habilité. Si la CLI propose de créer un projet, de se connecter ou d'étendre les droits, interrompre. Le paramètre branch est la cible Pages de production existante. Ne déplacer aucune référence Git. Lancer séparément après les contrôles.

```sh
wrangler pages deploy dist --project-name=naxa-control --branch=work/naxa-control-20261203 --commit-hash=eb418275cd06aae4fcde83e35237b438b9049216 --commit-dirty=false
```

## Réception et restauration

Conserver l'identifiant du déploiement. Sur son URL immuable et sur https://naxa-control.pages.dev, comparer le corps décompressé de chaque ressource publique à SHA256SUMS. Vérifier index.html à la racine. Le fichier de règles _headers est consommé par Pages. Vérifier en HTTP les directives no-cache, must-revalidate sur /, index.html, sw.js, manifest.webmanifest et control-release.json. Contrôler le commit dans le manifeste, le chargement de l'asset 360 et le démarrage sans session en navigateur puis PWA après actualisation. Aucun panneau privé pour l'anonyme, aucun accès sur POST anonyme, aucun ordre ou code. Le contrôle de visibilité STAFF avec session relève de la recette séparée.

Au premier écart après modification, restaurer le déploiement de production e2362440 dans Pages, contrôler les cinq empreintes de référence puis faire restaurer l'export historique STAFF v2 avec vérification JWT inchangée et comparer le contenu. Ne pas utiliser Retry ou l'aperçu pour restaurer. Si la publication n'a pas été engagée, conserver STAFF v5. Aucun essai d'émission ou de création dans cette procédure.
