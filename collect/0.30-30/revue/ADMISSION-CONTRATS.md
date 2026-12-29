# Collect 0.30 · Conditions d’admission et contrats

L’inventaire porte sur les déclarations du [candidat](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/f6ed55e45e44d4845092cb9296234720b30a0f5f), du profil inactif et du [workflow protégé](https://github.com/kenzimayaka-glitch/NAXA/blob/2ccc71df960f9f8860e218e4daa8a6029eb92528/.github/workflows/audrey-six-qualification.yml). La lecture n’établit ni la présence des secrets dans un environnement ni l’approbation d’un profil. Aucun secret ni paramètre de site n’est reproduit.

## Profil de construction

| Propriété de Collect | Champ Android | Raccordement du script de diffusion |
|---|---|---|
| `NAXA_COLLECT_ORG_PROJECT` | `ORG_PROJECT` | présent |
| `NAXA_COLLECT_ORG_PUBLISHABLE_KEY` | `ORG_PUBLIC` | présent |
| `NAXA_COLLECT_ORG_SITE` | `ORG_SITE` | présent |
| `NAXA_COLLECT_NOTICE_HOST` | `NOTICE_HOST` | absent, proposition inactive |
| `NAXA_COLLECT_NOTICE_SPKI` | `NOTICE_SPKI` | absent, proposition inactive |

Le projet, la clé publiable et le site doivent relever de la même organisation approuvée. L’hôte des annonces et l’empreinte de la clé publique RSA exigent une validation indépendante. Le téléchargement privé doit fonctionner sans jeton dans le paquet ni redirection. La clé de vérification des annonces est distincte du certificat de l'APK.

La proposition concerne la seule entrée Collect. Le workflow protégé utilise toujours la provenance commune 2825ba42. Son objet Git `a93d128aeb47f65abdfd1092b6e6c245032e3cc5` est inchangé au point de lecture. Le [registre source](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6ed55e45e44d4845092cb9296234720b30a0f5f/scripts/qualification-naxa-six/sources.tsv#L2) et le [script de diffusion](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6ed55e45e44d4845092cb9296234720b30a0f5f/scripts/qualification-naxa-six/release.sh#L76-L89) conservent les trois emplacements initiaux. Le mainteneur doit examiner la référence d’arbre et les attentes de version spécifiques à Collect, la transmission des deux propriétés manquantes et la vérification des cinq propriétés dans le paquet. Il doit lier la source et le condensat du futur lot approuvé à cette entrée avant toute signature, sans modifier la provenance des autres applications. La source de revue, le zip privé et l’APK ont chacun une empreinte distincte.

## Onze dépendances à résoudre

[Catalogue historique](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/733d0e38b1993a162a37e556eb3712f8d9a6a473/docs/apps/naxa-collect/deploiement-044-046/catalogue-029.tsv) · [Contrat du candidat](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/f6ed55e45e44d4845092cb9296234720b30a0f5f/apps/android/naxa-collect/tests/catalogue_029.sql) · [Plan de raccordement](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/733d0e38b1993a162a37e556eb3712f8d9a6a473/docs/apps/naxa-collect/deploiement-044-046/PLAN-CODE29.md).

Le dernier catalogue disponible indique huit prérequis présents sur dix-neuf. Il ne s’agit pas d’une nouvelle mesure de la production. Les colonnes et les clés ci-dessous sont les contraintes minimales contrôlées par le catalogue. Un tiret indique qu’aucune clé n’y est exigée pour ce contrôle. Tous les objets sont dans le schéma privé.

| Dépendance | Lots | Origine | Colonnes ou type de retour | Clé contrôlée | Condition de raccordement |
|---|---|---|---|---|---|
| private.collect_reserved(uuid) | 044 | 014 | retour bool | — | Raccorder la décision à collect_clearance ou au contrat de séparation authentifié. Refuser l'indéterminé. |
| private.collect_lab_finance | 044 | 028 | site uuid,expires timestamptz | — | Référence de banc à exclure de la production. Exiger un émetteur institutionnel vérifiable, une portée par site, agence, caisse, dossier, acteur et rôle, une échéance et un retrait. Aucun mandat déduit d’une ligne de banc. |
| private.collect_members | 044 | 007 | site uuid,actor uuid,role text,branch text | site,actor | Affectation courante de l'acteur, du rôle et du périmètre par l'autorité. Une session ne suffit pas. |
| private.collect_regions | 044 | 015 | site uuid,code text,active bool | — | Hiérarchie publiée par le référentiel du site, validité et suspension. |
| private.collect_tills | 044 | 007+015 | site uuid,branch text,code text,active bool,opens text,closes text | site,code | Lien caisse et agence, validité et horaires du guichet. |
| private.collect_branches | 044,046 | 007+015 | site uuid,code text,active bool,region text | site,code | Clés de site et agence, région active et preuve d'appartenance. |
| private.collect_care_history | 045 | 010 | site uuid,action text,ref text,version int4 | — | Source de décisions horodatées et non modifiables. Vérifier les liens aux candidats et membres, la conservation et le traitement de l'historique. |
| private.collect_care_immutable() | 045,046 | 010 | retour trigger | — | Faire examiner la fonction de refus de mutation et le propriétaire des déclencheurs. Ne pas reprendre la totalité du lot de test. |
| private.collect_institutions | 045,046 | 007 | site uuid | site | Référentiel institutionnel attesté et émetteur autorisé par site. Ne pas importer les institutions de test. |
| private.collect_payment_files | 046 | 022 | site uuid,ref text,branch text,contract jsonb,state text,amount int8,event_ref text | — | Dossiers liés au site, à la branche et aux membres. Origine documentaire à attester. |
| private.collect_payment_journal | 046 | 022 | site uuid,ref text,action text,fields jsonb | — | Journal à ajout seul et identifiants de preuve uniques. Toute production d'écriture ou de fonds est hors de ce contrôle. |

Aucune création automatique. Conserver les huit objets existants et leurs droits. Pour tout raccordement futur, vérifier les propriétaires, la séparation des rôles, le cloisonnement par site, les politiques RLS, les ACL et les déclencheurs d’immutabilité sur une copie isolée. Les essais de lecture et de révocation sous TalkBack n’accordent aucun droit institutionnel. La mise en service de 044–046 reste suspendue.

## Noms utilisés par le circuit protégé

La déclaration de l'environnement de production contient les références suivantes pour l'étape Collect. Cette inspection est limitée au code du workflow. Elle ne confirme pas le provisionnement, la validité, le contenu ou les permissions des secrets.

- `ANDROID_RELEASE_PINS_B64`
- `NAXA_COLLECT_ANDROID_KEYSTORE_BASE64`
- `NAXA_COLLECT_ANDROID_KEYSTORE_PASSWORD`

Le contrôle de provenance doit être spécifique à Collect. Conserver les références communes, le propriétaire de l'approbation et la clé historique. Le maintien des paramètres dans le manifeste inactif ne déclenche aucune signature. Une admission impose une source et un lot autorisés pour ce produit, une décision de diffusion, puis les contrôles de certificat, d'installation neuve et de mise à niveau sur les octets effectivement signés. Aucune réservation de créneau de signature n'est comprise ici.
