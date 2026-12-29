# WideMeet Android · 0.1.12 code 13 · HOLD

[Source immuable](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/109e4cb2334215011e10d3e4d7b74dc78c967cc0) · paquet cm.naxa.widemeet · min 26 · cible 35. Ce kit ne contient ni APK signé ni matériel de signature. Il complète [le dossier du code 12](../candidate12) et le [banc de durée séparé](../lease-projection).

## Provenance et lecture

Le manifeste contient les 92 chemins de production. Le registre des 141 entrées inclut aussi le périmètre historique de développement. Les seules modifications du produit depuis le code 12 portent sur CompanyFeed.kt et build.gradle.kts. Les fichiers de recette privés sont séparés et ne font pas partie des 92 entrées.

- Le test témoin est la fonction du code 12 avec uniquement un changement de nom pour cohabiter dans le même banc Compose. Il confirme la perte de position et ne valide pas le produit. En cas de refus, aucune lecture protégée ne doit persister à l’écran.
- [Comparaison initiale](./52519322902/measurements.txt). Les deux émulateurs ont constaté l’échec du retour au huitième article déplacé. Les cas de révocation sont séparés.
- [Jobly 52520779498](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52520779498) · 7/7 sur API 26 et 7/7 sur API 35. Le cas en anglais standard qui échouait réussit sur les deux versions. Six variantes utilisent les couleurs et la typographie WideMeet, en français à 100 % clair et 150 % sombre, en anglais à 150 % clair et 100 % sombre, en arabe RTL à 100 % clair et 200 % sombre. En français et en arabe, l’aller-retour de thème pendant le refus conserve l’erreur sans nouvelle opération. La progression est observée à 160 ms puis après le retour, avec mouvement réduit immédiat en arabe. À 200 %, l’article retiré puis réintroduit ne reprend pas un ancien repère et le changement de membre abandonne l’erreur. Les réponses métier sont synthétiques. Les sept méthodes ne représentent pas quatorze parcours distincts.
- [Registre cumulatif](./registre.csv). Chaque ligne conserve l’origine de la vue fixe et les numéros de lignes des rapports QUALIFICATION_CODE10.md et QUALIFICATION_CODE11.md sur la source immuable. Les résultats supplémentaires ne concernent que le nouveau contrôle d’interaction. Les numéros d’artefacts distinguent les API même lorsque les JSON sont identiques. Les deux branches de langue anglaise utilisent le thème de départ sans bascule. Le français et l’arabe exercent aussi un aller-retour au thème initial, en mouvement normal ou réduit. La variante arabe à 200 % retire l’article puis change de membre.
- [Correspondances](./references.json). Les repères des 24 vidéos sont les préfixes du registre de référence et les lignes des sources initiales. Les numéros des 10 mouvements et 18 motifs renvoient à AUDIT_EV_CODE8.md. Le rapprochement documentaire ne signifie pas que chaque geste a été filmé ni que le produit obtient 10/10.

## Reconstruction non signée

[Jobly 52521660517](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52521660517) · Ubuntu 24.04, Temurin 17, Gradle 8.14.3, SDK Android 36, assemblage autonome, cache désactivé. [Mesures](./52521660517/measurements.txt) et [contrôleur](./52521660517/check.py). Fichier de contrôle non conservé. Aucun envoi ni activation.

Avec un accès Jobly déjà autorisé, une copie Git Audrey complète montée en lecture seule et des caches hors ligne préparés, utiliser depuis reconstruction le contrôle `python3 compare_unsigned.py "$AUDREY_LOCAL"`. La valeur approuvée de ORG_GRADLE_PROJECT_WM_AUTH_FUNCTION_URL reste une entrée du runner, dont seule l’empreinte est vérifiée. Ne jamais l’imprimer. Cette commande de rapprochement optionnelle est préparée pour une exécution ultérieure. Elle ne signe rien et supprime la sortie de contrôle. Ne pas présenter la reproductibilité octet par octet comme acquise. En cas de divergence, conserver la suspension et analyser avant toute signature.

## Circuit historique

À la lecture de [la configuration protégée](https://github.com/kenzimayaka-glitch/NAXA/blob/00fc8246e2f2e0363c3ed71eaa72991e4478eb8e/.github/workflows/android-protected-sign.yml), le sélecteur WideMeet désigne encore la construction historique 51762196329. Ne pas l’utiliser pour le code 13. Le pilote central doit d’abord réserver le créneau et faire admettre la provenance réelle du candidat sur le circuit contrôlé. Vérifier l’entrée exacte avant signature, sans substituer une autre compilation. Aucun changement de configuration par cette passe.

Certificat historique SHA-256 `cbdb4125a4d212c9395358eb0254c3692a7fac415b1e261bd5198d62072bd90c`. Vérifier v2/v3, zipalign, identité, taille, empreinte finale, installation API 26 et 35 et mise à niveau depuis le code 7 officiel SHA-256 `7cb46041b28f3253330c99909c2ed81ec12e0922580eafd0b78bd0dcd06c6773`, sans effacement ni remplacement de clé. Aucun accès physique par ce banc.
