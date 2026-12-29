# NAXA Finance 0.34 · dossier privé inactif

[Décision d’admission M/U/I/P/S](PASSAGE_034.md) · Non admissible au lot en l’état. La coordination du lot central prévaut sur toute mention antérieure de créneau individuel.

[Admission de la Release configurée](ADMISSION_034.md) · [Contrôle S4](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52512741424) · [Texte inactif](finance-qualification-officielle.yml.txt)

La source est gelée. Le contrôle R7 sans profil est conservé pour l’historique. La nouvelle référence technique de préqualification est S4 avec le profil mobile historique. Elle n’autorise aucune signature ou diffusion.

- [Prévol 31 → 34 et successeur](PREVOL_031_034.md) · [Fiche d’identité inerte](manifest.json) · [Contrôle hors ligne](private_verify_034.py.txt)
- [Source exacte](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/tree/65c20dbadad4e3a706756fe760e4c0bcdae0c7f5/apps/android/naxa-finance/) · [Banc et contrôles R7](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52504523331/job/162434617416)
- applicationId cm.naxa.finance, code 34. L’original 0.31 reste le dernier APK remis. Ne pas présenter 0.34 comme disponible. Pas d’APK ou de clé dans ce kit. Aucune activation de service ou de signature.

Le JSON inventorie le candidat et ses preuves. Il ne s’agit pas d’un manifeste destiné au registre client. Les octets de la Release R7 sans profil ne sont pas destinés à une remise. Le profil, la provenance et les protections d’origine restent impératifs. Le vérificateur ne sert qu’après le pont, sur une version supérieure à 34.

Utilisation hors ligne sur le banc protégé avec Python 3.11 et cryptography déjà disponibles, cinq chemins en lecture seule. Ne jamais fournir de clé privée.

```sh
python3 private_verify_034.py.txt successeur.apk successeur.apk.sig certificat.der champs.json origine-approuvee.txt
```

La liste exacte des clés de champs.json est contrôlée par payload. Conserver les octets UTF-8 et les dates exactes du registre. Fournir indépendamment l’origine admise dans un fichier UTF-8 d’une ligne sans chemin. Un retour positif ne remplace ni le contrôle de l’identité du binaire, ni le temps serveur, ni la session et les autorisations, ni l’installation, ni la validation d’autorité.

[Rapport des essais et limites](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/26aaadae929575054d87fc281e27b350d646be58/docs/apps/naxa-finance/recensement/QUALIFICATION_UI_034.md)
