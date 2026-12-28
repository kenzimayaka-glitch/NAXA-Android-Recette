# WideMeet Android 0.1.4, code 5 · préparation hors ligne

**HOLD.** Aucun déclencheur, aucune signature ni opération sur le téléphone. Ce dossier est distinct du code 4. Le workflow, les autorisations et le vérificateur du code 4 ne conviennent pas au code 5.

Sources Audrey [fb46dfa9ba07e009a90e485ac7edccdefa01b2fd](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/fb46dfa9ba07e009a90e485ac7edccdefa01b2fd), application cm.naxa.widemeet. Le [contrôle Jobly 52391107252](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52391107252/job/162055589249) a terminé les 14 essais d’accès en attente. Le précontrôle de la Release au premier passage a vérifié uniquement un binaire non signé, détruit sur le runner. Son empreinte n’identifie aucun APK de distribution. La préparation [SIGNATURE.md](SIGNATURE.md) est soumise au créneau et à la revue du propriétaire. Le contrôle statique ne vaut ni exécution du signataire ni approbation de publication.

## Provenance préparée

- sources.json répertorie les 122 entrées Android validées, avec les tests d’accès et de clavier. SHA-256 de la liste `1757e106d4bd13cca76d18f9f62a3afaaff7272d51416162e3303f8aad0276f3`.
- Les 44 entrées identiques viennent de la copie Jobly immuable f3974bebef8e5e99999a02d6387d034375924ede. Les 78 textes à transférer sont nommés dans delta78.json. L’auxiliaire HTTPS du code 4 reste identique. Préserver les 14 options Gradle.
- L’empreinte SHA-256 de provenance `800b46a66bd0224de52b51a33616144735164ceebc186e13043c29c39c252071` porte sur le JSON UTF-8 canonique du dictionnaire ref, manifest, endpoint_sha256 et payload_sha256. Trier les clés et utiliser les séparateurs virgule et deux-points sans espaces. Le dernier champ associe les 78 chemins au SHA-256 de chaque contenu UTF-8 exact. L’adresse est hachée sans le saut de ligne final.
- Conserver le certificat de distribution historique SHA-256 `cbdb4125a4d212c9395358eb0254c3692a7fac415b1e261bd5198d62072bd90c`. Le vérificateur PowerShell est limité au fichier hors ligne, au SHA de source et à cette version. Son usage suppose l’empreinte et la taille du véritable APK signé contrôlé.

## Conditions de remise

Le créneau de signature est réservé. Après libération explicite, la revue propriétaire devra contrôler le workflow de cette révision et le lier aux deux clés publiques temporaires de remise, en conservant les gardes de provenance et les validations du circuit historique. Aucune modification du workflow commun. Conserver la construction, la signature et l’installation dans le même run protégé. Vérifier installation vierge et mise à niveau depuis la dernière version réellement distribuée, code 3 si le code 4 n’a pas été diffusé, sans désinstallation intermédiaire ni effacement. Seul le pilote central pourra autoriser une recette sur le Honor après rattachement du fichier exact. Les réserves fonctionnelles et d’exploitation du produit restent consignées dans la continuité.
