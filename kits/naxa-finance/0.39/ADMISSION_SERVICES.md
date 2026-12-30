# Finance 0.39 · Admission des services · 30 décembre 2026

Source `d8d95058f1fe77bc7733e30c711be8b086485a1b`, projet du profil historique dont la reconstruction hors ligne restitue l’empreinte d’entrée 0.37 `5c1e3b7b2bfa11e2abe3759cf042553d05d5db4354efd2df1f7071196bf6c876`. Aucun identifiant de projet, droit ou secret dans cette note. Contrôle de métadonnées en lecture seule, sans interroger une ligne applicative.

## Résultats sur la cible

Les deux résolutions exactes sont nulles et le décompte par nom renvoie zéro pour chacune. Les noms des fonctions d’extrait, d’échange et de mise à jour sont résolus, ce qui ne démontre pas leurs fonctionnalités.

| Dépendance du contrat | Présence au catalogue |
|---|---|
| `private.finance_access` | Oui |
| `private.finance_extract_receipts` | Oui |
| `private.finance_joined_receipts` | Non |
| `private.finance_package_history` | Non |
| `private.finance_packages` | Non |
| `private.finance_source_files` | Oui |
| `private.finance_source_grants` | Oui |
| `private.finance_status_reading` | Non |
| `private.finance_status_rights` | Non |
| `private.finance_terms` | Oui |

## Contrôle de préparation à reprendre uniquement après changement de cible

```sql
select to_regprocedure('public.finance_scope(uuid,text)') is not null as plan,
       to_regprocedure('public.finance_dossier(uuid,text,uuid,text,text,text)') is not null as dossier;
select rel as required_object, to_regclass(rel) is not null as present from unnest(array['private.finance_packages','private.finance_joined_receipts','private.finance_package_history','private.finance_status_rights','private.finance_access','private.finance_status_reading','private.finance_extract_receipts','private.finance_source_grants','private.finance_source_files','private.finance_terms']) rel order by rel;
```

## Ordre de raccordement

1. Responsable Finance, faire examiner l’alimentation du reçu V3 commun par l’autorité des pièces. Vérifier la concordance des cinq familles, l’empreinte du livre et la complétude du périmètre d’exercice, y compris les annexes et les restrictions de mandat. Confirmer le modèle admis pour la période. Le client contrôle le manifeste reçu et ne peut déduire une pièce jamais déclarée.
2. Responsables My NAXA et Finance, alimenter sous autorisation les projections de plan et de santé à partir de la décision centrale, reliées aux identités institutionnelles. Ne pas installer le relais ou le déclencheur de test. Séparer les finalités. Ne rien concéder au rôle anonyme.
3. Hébergement institutionnel, soumettre à la revue habituelle les dépendances et les deux interfaces selon le [contrat de banc](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/d8d95058f1fe77bc7733e30c711be8b086485a1b/docs/apps/naxa-finance/recensement/recette_hote_20261228/organisation/dossier_rpc.sql). Ce texte ne vaut pas migration. Préserver la révocation, la durée minimale de validité, la traçabilité et l’absence de droit hérité. Aucune autorisation de déploiement ni modification d’accès dans ce lot.
4. Après admission de la cible, dans un espace de recette isolé et autorisé, reprendre uniquement l’écart d’hébergement. Avec le client configuré sur la même révision, à la rubrique 42, contrôler le plan, la limite et la santé séparément, le refus d’une autre finalité puis le retrait dans la même session. À la rubrique 41, contrôler `read` puis `verify`, le lien reçu–modèle–pièces, la réédition sans doublon et le refus après retrait d’une pièce avec conservation de la copie antérieure. Joindre révision de service et preuves expurgées. Pour P098–101, distinguer les contrats simulés de chaque émetteur effectivement raccordé. Ne jamais utiliser une opération réelle comme témoin.

Aucune preuve de la cible ne peut être remplacée par les anciens essais W6 ou R10. Aucun avis de mise à jour, dépôt, paiement ou signature dans ce lot.
