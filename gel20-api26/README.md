# NAXA 360 · Code 20 gelé · Android 8

Source Audrey `eba30f74919fdd5252ec2bf290a34d6b88c77333`, arbre Android `f0ecbd2b3249c16cf78b946c5c912bc881b0c027`. Les sondes sont ajoutées à androidTest sur le banc uniquement après vérification de l’arbre Git. Les activités de test n’ont ni authentification réelle ni données personnelles. Les images proviennent uniquement de ComponentActivity de test après vérification de l’absence de FLAG_SECURE. Les protections de l’application sont inchangées.

Les campagnes utilisent une image Android 8 API 26 x86, un émulateur jetable et une échelle de caractères système et Compose de 200 %. Les empreintes des APK de test ci-dessous identifient les variantes de ces jobs, sans attribution au binaire de commercialisation. Les scénarios partageant une famille ne constituent pas des validations indépendantes du critère complet.

## [Jobly 52512641020](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52512641020/job/162461985758) · Succès

Lanceur éphémère `3b5ba72801324198cae73cb00de33d15339d3fa2`. Empreinte SHA-256 du fichier probes.json `141a5f9854bae226b88306a1182a5cfefd4452d73876239aad88da53ebb1cfea`. Charge `a1218fa1e69448fc5c3858f07e1553f3d7bdd6366d882e9097d31aad64deeee9`. Archive de transport des images `sha256:2552784554b322c622ca399e958c61bf5eaa4bcc08c4ed8c3619db52219705e1`.

```text
84aabc20e00e41a3523cf2d3bc930597b5435439ad563cb8c0334c9ffcbb447c  subject.apk
59625c70fe9102e9b44ca0cc29a43fa08af7253eb1d1bffd54c45fb892394559  test.apk
INSTRUMENTATION_STATUS: n360=CANCELLED_SITE_TOUCH
INSTRUMENTATION_STATUS: n360=SITE_COMMITTED_ONCE
INSTRUMENTATION_STATUS: n360=RESET_STALE_TARGET
INSTRUMENTATION_STATUS: n360=CANCELLED_REQUEST_NO_CHARGE
INSTRUMENTATION_STATUS: n360=MERGE_MASK_REVOKE
INSTRUMENTATION_STATUS: n360=AGGREGATE_NO_DETAIL_READ
INSTRUMENTATION_STATUS: n360=MANDATE_CHANGED_NO_WRITE
INSTRUMENTATION_STATUS: test=cancelSite26
INSTRUMENTATION_STATUS: test=cancelSite26
INSTRUMENTATION_STATUS: test=goal26
INSTRUMENTATION_STATUS: test=goal26
INSTRUMENTATION_STATUS: test=assistant26
INSTRUMENTATION_STATUS: test=assistant26
INSTRUMENTATION_STATUS: test=closeCounts26
INSTRUMENTATION_STATUS: test=closeCounts26
INSTRUMENTATION_STATUS: test=reduceScope26
INSTRUMENTATION_STATUS: test=reduceScope26
INSTRUMENTATION_STATUS: test=revokeDialog26
INSTRUMENTATION_STATUS: test=revokeDialog26
OK (6 tests)
TEST_FRAMES 11
SCOPES_API_26 PASS
```

## [Jobly 52513298167](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52513298167/job/162464160185) · Échec global, se référer aux codes par méthode

Lanceur éphémère `00ca5ec28481a4792e4424083802537644f3b5f3`. Empreinte SHA-256 du fichier probes.json `bd1a5a9f9cce389bf44a2421ce9451af418c23e261ebb8a193144876d8f604ff`. Charge `16e4ddd60b895c9995d82f331e2fcebe44de6593fd1af79d5ab6f5552d2b7d1f`. Archive de transport des images `sha256:90e3b373f804a610762a7dcf1a20d2ec8301fb162ad90f40c20149808d005f45`.

```text
04df2f107216cd1954a446b05486b234c2941fe23d28c997a1e2e9150892c25c  subject.apk
d27255d7ba0db4f66cc1ded3f400f6b1a56efc911a45159eee89adfcacfc818b  test.apk
INSTRUMENTATION_STATUS: n360=REVOKED_DURING_DISCARD
INSTRUMENTATION_STATUS: n360=UNCONFIRMED_REPLY_NOT_REUSED
INSTRUMENTATION_STATUS: n360=STALE_TICKET_REFUSED
INSTRUMENTATION_STATUS: test=field26
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS_CODE: 2
INSTRUMENTATION_STATUS: test=field26
INSTRUMENTATION_STATUS_CODE: 0
INSTRUMENTATION_STATUS: test=atlas26
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS: test=atlas26
INSTRUMENTATION_STATUS_CODE: -2
INSTRUMENTATION_STATUS: test=follow26
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS_CODE: 2
INSTRUMENTATION_STATUS: test=follow26
INSTRUMENTATION_STATUS_CODE: 0
INSTRUMENTATION_STATUS: test=ticket26
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS_CODE: 2
INSTRUMENTATION_STATUS: test=ticket26
INSTRUMENTATION_STATUS_CODE: 0
TEST_FRAMES 6
```

## [Jobly 52514357633](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52514357633/job/162467711335) · Succès

Lanceur éphémère `019920bc53e3968106e7db86c80f86aa76034dbc`. Empreinte SHA-256 du fichier probes.json `1ffb0ba0897d309fb08c9c29a21c5d86a53e1fe140a0bf5ab5de788ae5c9daca`. Charge `cbd40ce59be1c115d9742c33e1269a230dfd23620728a5f00a40096bcdad399f`. Archive de transport des images `sha256:f7b4b6bce77ed27889fdc7e42793a10641b299e4c9fc2b2f573b94865b6c2baf`.

```text
b3826da2f9e69e9333ba6dd7d351db35d9a1ff672c57680fa758f51fcf339e41  subject.apk
452121a4d7f308e4a13621acc473d9821e8aaeb2dac84ad5f3d0da02d0103be7  test.apk
INSTRUMENTATION_STATUS: n360=POINT_REMOVED_ON_SCOPE_CHANGE
INSTRUMENTATION_STATUS: test=atlas26
INSTRUMENTATION_STATUS_CODE: 1
INSTRUMENTATION_STATUS_CODE: 2
INSTRUMENTATION_STATUS: test=atlas26
INSTRUMENTATION_STATUS_CODE: 0
OK (1 test)
TEST_FRAMES 2
SCOPES_API_26 PASS
```

## Lecture des résultats

La campagne 52513298167 reste en échec. Les statuts Android 0 et les marqueurs individuels identifient les trois méthodes réussies. Le double de la carte répondait avec la source staff pour GEOGRAPHY. Le lecteur exige territories. Seule atlas26 a été reprise après correction du double. Le contrôle d’origine de l’application est inchangé.

## Cas et limites

- **cancelSite26** · EV01 · SEC-01 · AR clair · Réussi · 52512641020. Retour système après défilement de 22 sites simulés, remplacement de la liste, geste annulé sur une proposition, sélection de ce site par un second toucher. Aucun UUID visible. Le formulaire utilise la liste synthétique du banc. Aucune validation de l’admission sur un serveur.

- **closeCounts26** · EV02 EV05 · CRM-01 CRM-02 · EN sombre · Réussi · 52512641020. Geste interrompu sur le bouton du bilan, ouverture au toucher, fusion en consultation, retrait sur les deux fiches pendant le masquage et réaffichage sans accès aux motifs retirés. Aucun nouveau droit, score, contact ni synchronisation des catégories.

- **goal26** · EV03 · CONFIG-05 CONFIG-06 · AR sombre · Réussi · 52512641020. Saisie de zéro et de 144 en chiffres arabes. Base 72/96, aperçu 72/144. Quand la cible devient 120, la saisie et la projection précédentes doivent disparaître. Contrôle du recalcul à 60 %. La comparaison est locale. Aucune modification du journal, d’une politique ou d’un arrêté.

- **revokeDialog26** · EV10 · ORG-06 ORG-07 · FR sombre · portail · Réussi · 52512641020. Révocation pendant la confirmation du retrait d’enquête, passage en audit secondaire puis changement de titulaire de facture. Vérifier la disparition du dialogue sans retrait enregistré. Mandats fictifs en mémoire. Aucun retrait auprès d’un prestataire.

- **reduceScope26** · EV07 · PERF-06 · AR clair · Réussi · 52512641020. Passage d’une vue détaillée ouverte à une habilitation d’agrégat seule. Le détail disparaît et le nouveau lecteur ne sollicite pas la source individuelle. Un axe individuel, sans extension aux onze autres axes ni aux producteurs hébergés. Le titre arabe et l’identifiant INDIVIDUAL sont tous deux visibles.

- **assistant26** · EV08 · IA-01 IA-02 · EN clair · Réussi · 52512641020. Annuler un toucher avant appel, ouvrir ensuite une seule citation, passer à un observateur sans droit, vérifier la disparition du détail et son historique vide. Compteur local de lectures. Aucun service d’IA ni coût externe.

- **atlas26** · EV04 · ORG-06 PERF-06 · FR clair · Réussi après correction du double · 52514357633. Un point géographique est ouvert quand les axes changent. Le nouvel écran doit abandonner les coordonnées et le détail du point précédent. La carte locale ne prouve pas le périmètre transmis par une direction hébergée. Les identifiants de provenance territories et staff restent visibles avec les titres français.

- **field26** · EV06 · ORG-02 FIELD-01 FIELD-02 · EN sombre · Réussi individuellement · 52513298167 · code 0, campagne en échec. Retrait de l’habilitation pendant le dialogue d’abandon d’une ligne de terrain. Contrôle du refus, de la disparition du dialogue et de l’absence d’export. Saisie volatile fictive uniquement. Aucun effacement de brouillon enregistré.

- **follow26** · EV09 · CRM-04 AUTO-07 · AR clair · Réussi individuellement · 52513298167 · code 0, campagne en échec. Retrait du consentement alors qu’une date de réponse est saisie mais non confirmée. Après réautorisation, aucune saisie réutilisée et aucun événement ajouté. Aucun compte ni relance. Le test est limité à la fiche visible.

- **ticket26** · EV10 · SUP-01 · FR sombre · Réussi individuellement · 52513298167 · code 0, campagne en échec. Retour tardif d’une lecture après révocation. Le ticket ne doit pas apparaître. Une lecture autorisée ultérieure reçoit une liste vide. Port de lecture local. Aucun ticket créé ou modifié.
