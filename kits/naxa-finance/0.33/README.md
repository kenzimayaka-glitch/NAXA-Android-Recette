# NAXA Finance 0.33 · dossier privé inactif

- [Prévol 31 → 33 et successeur](PREVOL_031_033.md) · [Fiche d’identité inerte](manifest.json) · [Contrôle hors ligne](private_verify_033.py.txt)
- [Source exacte](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/tree/df6d9827a2df10fa3f92158b4105e8fe2f2fa67a/apps/android/naxa-finance/) · [Banc et contrôles Q3](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52494414657/job/162400388198)
- applicationId cm.naxa.finance, code 33. L’original 0.31 reste le dernier APK remis. Ne pas présenter 0.33 comme disponible. Pas d’APK ou de clé dans ce kit. Aucune activation de service ou de signature.

Le JSON inventorie le candidat et ses preuves. Il ne s’agit pas d’un manifeste destiné au registre client. Les octets de la Release Q3 sans profil ne sont pas destinés à une remise. Le profil, la provenance et les protections d’origine restent impératifs. Le vérificateur ne sert qu’après le pont, sur une version supérieure à 33.

Utilisation hors ligne sur le banc protégé avec Python 3.11 et cryptography déjà disponibles, cinq chemins en lecture seule. Ne jamais fournir de clé privée.

```sh
python3 private_verify_033.py.txt successeur.apk successeur.apk.sig certificat.der champs.json origine-approuvee.txt
```

La liste exacte des clés de champs.json est contrôlée par payload. Conserver les octets UTF-8 et les dates exactes du registre. Fournir indépendamment l’origine admise dans un fichier UTF-8 d’une ligne sans chemin. Un retour positif ne remplace ni le contrôle de l’identité du binaire, ni le temps serveur, ni la session et les autorisations, ni l’installation, ni la validation d’autorité.

[Qualification Android et limites](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/407a5425a9154b3ecb4aee1a4cf23f9781637d56/docs/apps/naxa-finance/recensement/QUALIFICATION_UI_DISTRIBUTION_033.md) · [Traces](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/407a5425a9154b3ecb4aee1a4cf23f9781637d56/docs/apps/naxa-finance/recensement/TRACES_JOBLY_033.tsv)

Le test structurel du vérificateur hors ligne Q4, Q5 et Q7 porte sur le code, la période, l’origine, le certificat et la forme de la déclaration. Son SHA-256 observé est `ccf2779ff3fce686e8176d7ce42de37ec54e419dca48d91c21e2714ecc272d38`. La signature détachée historique de la première version ultérieure n’existe pas dans ce kit. Ne pas confondre la preuve du client privé sur banc et une qualification du serveur, du profil de distribution, des données conservées ou de la Release officielle. Relire les limites d’interface et les temps de trame Android 35 avant toute admission.
