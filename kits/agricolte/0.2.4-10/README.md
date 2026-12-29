# Agricolte 0.2.4 · versionCode 10 · Kit de recette privé

**Release non signée. Installation et distribution interdites en l’état.** Aucun matériel de signature ni droit de production. L’ancienne archive du code 9 reste historique et non distribuable.

[Sources 4de0daab0598167bd277630dbe0084fba4ef80ca](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/4de0daab0598167bd277630dbe0084fba4ef80ca) · [Recette Jobly 52492159291](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52492159291) · [Films et mesures](preuves/Agricolte-10-52492159291.zip)

## Reconstitution hors ligne

Copier le dossier complet sur le poste habilité. Ouvrir `Ouvrir.html` en local et sélectionner les dix fichiers de `fragments`, ou exécuter `python3 reunir.py`. Le script contrôle les fragments, la structure ZIP et le SHA-256. Conserver le résultat dans un espace privé.

- `Agricolte-0.2.4-10-unsigned.apk` · 19019446 octets
- SHA-256 `31d6c3ec65c9884bc91d603f4ef73467fa74926764a848f1d89f08f98801b83a`
- SHA-256 de l’archive des preuves `16fbe08cfdff572a8404781e5b0c134ed9093cfddbfe739dfb792cbae2dde753`

## Portée des résultats

Trois contrôles JVM et treize exécutions instrumentées par API, sur Android 8 et 15. La version de laboratoire non débogable testOnly reproduit les 440 entrées comparées de la Release, dont trois DEX. Les deux APK ont des manifestes différents. Seul le fichier Release non signé est fourni ici.

Les films montrent les ouvertures à froid. Les mesures de rendu sont prises séparément, dans l’ordre témoin vide, carnet chargé deux fois, témoin vide. Les 120 sélections d’onglets réussissent. Le banc logiciel dépasse le budget de 16,67 ms sur 2 609 des 2 636 images. Les 72 heures en continu, le rendu sur matériel représentatif, la signature historique et la mise à niveau du fichier signé restent à qualifier. Aucune activation du runner commun.
