# NAXA BTP · Essai d’interopérabilité de l’archive

Banc JVM isolé. Aucune clé produit, aucune connexion, aucun fichier utilisateur. Source du composant de chiffrement [BtpEnvelope.java](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/7f3013297a07e8c4ff1dc3e0192f2e40360b444d/apps/android/naxa-btp/app/src/main/java/BtpEnvelope.java), objet Git 3a3fbd4f95e8986f45bbf8f25e9fe21a4465c268. Transport commun ArchiveTransfer.java du commit b1cff904cab4ac6fa6ce66cdf448784a311b481c, objet 4bcf46bdd58382fe9ed89441b0c11c617237feae. Aucune réexécution des 16 tests du kit.

Compilation en mémoire par JavaCompiler sous OpenJDK 21, source et cible 17. Résultat observé `BTP_JVM_OK 14`. Deux chiffrements distincts et déchiffrement fidèle. Rejets pour autre compte, site et origine, phrase erronée, quatre altérations, troncature, dépassement et échec de relecture. Dernier contrôle par export et aperçu avec le transport commun, puis relecture par le code BTP. Flux de test en mémoire. Ne prouve ni sélecteur Android ni stockage Google Drive.

Reproduction avec un JDK complet depuis ce dossier

```sh
set -eu
out=$(mktemp -d)
trap 'rm -rf -- "$out"' EXIT
javac -source 17 -target 17 -d "$out" BtpEnvelope.java Probe.java ../../my-naxa/extensions-14/drive-saf/ArchiveTransfer.java
java -cp "$out" cm.naxa.btp.Probe
```
