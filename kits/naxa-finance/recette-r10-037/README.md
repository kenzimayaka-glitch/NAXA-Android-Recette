# R10 · Finance et My NAXA · Dossier de recette

[Rapport et limites](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6e3c03a3cfd99a547af105c4fa6f9c7c4efabe5/docs/apps/naxa-finance/recensement/R10_MY_NAXA_037.md) · [Continuité Finance](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6e3c03a3cfd99a547af105c4fa6f9c7c4efabe5/docs/apps/naxa-finance/CONTRE_AUDIT_ET_CONTINUITE_NAXA_FINANCE.md) · [Jobly R10C](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52628592869/job/162860911810).

Le [banc figé](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/5696502c863c480aeafd275c744a45163ef52554/kits/naxa-finance/recette-r10-037/) est la révision `5696502c863c480aeafd275c744a45163ef52554`. Le candidat Finance reste `c94975c6635e9acf0a21710aa8a8deea1cd052ab`. Les fichiers et objets Git des sources de référence sont dans [inputs.json](inputs.json). Le SHA-256 du lot de 198 fichiers remis temporairement au banc est `1a0fc3a701bb9cf33ec4e5a291fc8381f8d5e31e06ce40f66eda8ad90bc6835e`. Les fichiers Android de test, le relais et les procédures synthétiques restent exclus de la diffusion.

## Séparation des responsabilités

- [control.sql](control.sql) prépare le raccordement privé. La décision vient exclusivement de My NAXA. Le contrôle exige la concordance du dossier préparé, du client, du site, du mandat et de l’offre. La projection ne confère aucune habilitation d’écriture. L’observateur de décision n’est relié à la table centrale que dans la base temporaire.
- [setup.py](setup.py) assemble les fonctions épinglées et les projections de tables nécessaires au banc. [schema.sql](schema.sql) et [lab.sql](lab.sql) définissent des sessions et identités synthétiques et les assertions avant décision. [active.sql](active.sql) et [revoke.sql](revoke.sql) testent le passage des droits, les consultations et leur retrait.
- [FinanceCentral37Test.kt](FinanceCentral37Test.kt) appelle le client Finance. [relay.py](relay.py) orchestre six requêtes prédéfinies sur l’interface de boucle locale. Il utilise une identité synthétique et un déroulement fixe. Il ne doit jamais être installé ou exposé sur une cible hébergée.

## Condition de mise en service

Aucun script de ce dossier n’est une migration exécutable en production. L’autorité centrale et le responsable Finance doivent rapprocher les schémas réellement disponibles, contrôler l’authentification des deux côtés, l’approvisionnement des métadonnées et les privilèges de lecture. Une cible séparée exige une remise institutionnelle authentifiée compatible avec le retrait et la durée restante. Ne pas créer un rôle de substitution ou donner un accès direct au registre. Aucun changement sur le client My NAXA ou le service réel.
