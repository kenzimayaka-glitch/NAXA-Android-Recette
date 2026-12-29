# Collect 0.33 · Paquet inactif d’examen

**Ne pas distribuer ni signer ce binaire.** Le fichier `Collect-0.33-33-unsigned.apk` est une compilation sans profil et sans signature. Le circuit officiel devra construire la version admise avec les paramètres contrôlés et vérifier sa propre empreinte. Cette branche ne donne aucune autorisation de publication.

[Rapport et décisions à prendre](REVUE.md) · [Manifeste du paquet](manifest.json) · [Contenu du manifeste Android](aapt-xmltree.txt) · [Empreintes](SHA256SUMS) · [Conditions de raccordement](../../0.30-30/revue/ADMISSION-CONTRATS.md).

Pour vérifier l’arbre de sources, reprendre les 359 textes UTF-8 et les six ressources binaires désignées dans le relevé et dans la fiche du candidat. La base historique fournit les trois images du produit et le pilote fournit les trois images communes. Vérifier chaque objet Git puis comparer l’arbre à `ba80a97002eb41a2ac7a7d0999ea7fc46236fded`. Les sondes de recette et les fichiers de qualification ne font pas partie des sources de production.

[Référence commune finale](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/ADDENDUM_START01.md) · [Prompt Collect](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/dd03d5dba638ed540ec7fc52fe4e6940b9011320/prompts-maitres/refonte-20261228/applications/NAXA-COLLECT.md) · [NAXA-START01-pilote-279038fa.zip](https://chatgpt.com/api/library/files/libfile_e3f34848ce48819198cd3841d5d4ecbd/download) · SHA-256 de référence `67be40f1fd67a273fabfe492254b9fbc4a4bab35c0060ad903a1f5d44e3ccae6`.

Le transfert du paquet hors du runner a utilisé une enveloppe éphémère X25519 / AES-GCM. La clé privée de transfert ne figure dans aucun fichier de ce dossier. Seuls les contrôles finalisés après vérification du SHA et de l’intégrité du manifeste font foi. Les sondes des essais précédents restent archivées pour l’audit.
