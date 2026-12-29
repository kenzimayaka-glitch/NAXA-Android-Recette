# Collect 0.35 · Proposition de remplacement non signée

Ce dossier privé conserve la révision corrigée. Le paquet de revue n’est ni installable ni distribuable. L’ancien candidat 0.34 reste figé et aucun profil ou workflow protégé n’a été remplacé.

[Source 3bf6ac6b](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/3bf6ac6bc239b16e3ea9bcac0d0145edb697b03c) · [Manifeste de revue](manifest.json) · [Proposition inactive](admission-035.json) · [Empreintes](SHA256SUMS) · [Modèles de revue](modeles/README.md).

| Référence | Valeur |
| --- | --- |
| Paquet | cm.naxa.collect · 0.35 (35) · API 26 à cible 36 |
| Arbre Android | `7675b07161f8ba1f4c974b4f7a73648cc9d0444f` |
| Fichier de contrôle | `Collect-0.35-35-unsigned.apk` · 10728685 octets |
| SHA-256 du fichier | `0408abf6776065112a92489083a26d1f03f3f9c6e6aa1ee281194a664f0670ef` |
| SHA-256 du manifeste binaire | `55fa4c5cce8129cfcf2f5126182a23c1dd0720d80a5cbecbfb4ee86c336baf86` |
| Archive des textes et pointeurs de ressources | `a6fdcfc94841f63ecf2c3231a4afab5a772aa93083c75d2abe22a1f2998fdfb2` |

## Preuves et limites

1. [Interopérabilité Android sur le code 34](../../0.34-34/interop/android/README.md). Les échanges de transport et la validation de notice utilisent les mêmes fichiers JoinService.kt, Pilot.kt et ReleaseChannel.kt. Le premier affichage de retrait de FirstJoin.kt a été corrigé depuis. Les requêtes et la décision côté My NAXA restent identiques. Aucun rejeu des anciennes recettes.
2. [Revue des quatre modèles](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52489029693/job/162382203446). Huit vérifications de présentation avec texte à 200 % sur a5afd19574b4f99781e50c04ebfaa55d4f9ffe4a. Les fichiers métier et de présentation des quatre revues sont identiques dans cette archive.
3. [Examen du paquet et refus initial](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52490067922/job/162385694188). L’arbre exact a été vérifié avant la compilation Release et le scellement du paquet non signé. Le support de test est injecté ensuite et contrôle que les sources principales, le répertoire Release et la base restent intacts. Le profil de revue laisse dix valeurs vides et FIRST_JOIN actif. Le banc Android 35 a reçu l’état terminal d’une décision DENY du banc My NAXA après une demande en attente. Aucun rattachement créé. Le libellé reste neutre en anglais, français puis arabe après recréation. Les certificats du banc ne font pas partie de la Release.

## Décision et passage à la signature

Le propriétaire doit choisir **un seul** candidat. Recommandation technique de retenir la 0.35, qui contient les libellés corrigés. En cas de choix de la 0.34, les différences documentées persistent. Conserver les autorisations et la provenance actuelles jusqu’à décision formelle.

Reprendre la [procédure de remise historique](../../0.34-34/interop/REMISE.md) et le [contrat v1](../../0.34-34/interop/README.md). Le profil de remplacement est exclusivement celui d’admission-035.json. S’il est approuvé, le mainteneur doit viser **35 et 0.35** pour Collect, l’arbre et la source ci-dessus, sans changer les autres produits. Remplacer l’injection générique d’organisation par le profil contrôlé de première adhésion pour cette seule entrée. Aucun champ nul, lot de revue ou réussite de banc n’autorise la signature. Le mainteneur produit et fait approuver les nouvelles empreintes du lot et du profil officiel, puis le run Jobly et le paquet réellement construit. Revoir les écarts de provenance au créneau réservé.

La 0.21 privée reste le témoin documentaire pour une mise à niveau sans désinstallation. Recontrôler l’archive historique avant usage. Attendre le créneau centralisé et la clé historique. L’APK signé, l’installation neuve, la mise à niveau, l’accès privé de bout en bout sur le service admis et les visas institutionnels restent sans preuve pour cette version.
