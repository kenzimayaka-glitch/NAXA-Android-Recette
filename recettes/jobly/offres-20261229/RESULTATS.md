# Jobly · lecture des offres et candidatures Talent

## Périmètre vérifiable

Le [delta Android et le banc](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/44d7dbd0e653f238989f8e64f0d182be97a67eeb/recettes/jobly/offres-20261229) s’appliquent à [Jobly 2fe020b1](https://github.com/kenzimayaka-glitch/Jobly/tree/2fe020b17c219b71614be083064020414c8f6d7b). Le [cahier actualisé](../../../docs/qualification/JOBLY-CDC-AFRIQUE-54.md) conserve le document de référence. Le [prompt maître Jobly](../../../docs/design/JOBLY-PROMPT-MAITRE-IMMERSIVE-360-20261210.md) reprend les exigences de 07 h 44 et 07 h 47.

Le [run 52469008575](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52469008575) a réussi le contrôle Node, la compilation, les deux étapes d’instrumentation et le nettoyage. **Conclusion GitHub globale en échec** à l’étape 15 d’export. Le contrôle de diversité chromatique utilisé pour les photos a arrêté l’archive à la troisième image, la fiche courte. Les résultats antérieurs et les deux premières captures ont été restitués et vérifiés, sans modifier le verdict du run.

- [Journal des contrôles et empreintes](banc/mesures.txt). Les deux API ont exécuté le même APK de débogage `fe0e609df22ef42238249699572b751b2a36fb137f8ca33683affebde38decc5`, test `467a2a57c1844992d9b7a4fea9e473a842cd9f05490632def643e99cbbb602c2`. Aucun APK de distribution produit.
- Android 8 et 15, neuf tests de contenu réussis par API et un scénario instrumenté complet par API. Le banc relie les composants Compose et JoblySession à un serveur HTTP local via la boucle locale de l’émulateur. Les comptes, documents, accès, requêtes de lecture des annonces et activités des employeurs sont synthétiques. Les réponses de confirmation et les deux historiques proviennent des handlers TypeScript exécutés sur SQLite en mémoire. Aucun employeur réel, aucune identité réelle, aucun envoi hors du banc.
- Comparaison Android 8 avec le même contenu, [avant](banc/before-26.png) et [après](banc/after-26.png). Le contrat et l’intitulé précèdent l’employeur et le lieu. Le lien source laisse place au contenu du poste dès l’entrée. Sur 360 dp, les trois missions et le profil apparaissent dans la première vue après modification. Les entrées repliées s’ouvrent à la demande. La fiche longue a révélé son neuvième paragraphe. La lecture en anglais, le texte original dans l’interface arabe RTL à 200 %, l’état expiré, une offre sans champs facultatifs et le retour à la liste sont couverts. L’application conserve l’état de liste existant. La position chiffrée de défilement après retour d’une longue liste et le parcours TalkBack humain restent à mesurer.

## Action et preuve

Le composant [ReviewApplications](ReviewApplications.kt) fige les identifiants sélectionnés, décrit le profil et la version du PDF et demande la confirmation. Il sépare le dossier spécifique, la finalisation externe et les dossiers admissibles. Une vérification de la session et de la version précède chaque envoi. Il ne comptabilise un envoi qu’après une réponse RECEIVED avec référence et date. Un résultat inconnu conduit à une nouvelle lecture avant tout autre envoi. Il n’y a aucune réexpédition des succès. Le panier reste lié à la session.

| Cas | Résultat observé sur chacune des deux API |
|---|---|
| Candidature individuelle depuis la fiche puis réouverture | 1 reçu conservé, 1 entrée dans chaque historique |
| Sélection de 3 offres internes et confirmation unique | 2 nouveaux reçus, 1 fermeture entre sélection et envoi |
| Réouverture du lot | 2 reçus déjà présents, 1 fermeture, aucun envoi supplémentaire |
| Dossier spécifique et offre externe | Aucun envoi direct. Le lien HTTPS partenaire a été transmis au gestionnaire d’URI de test après confirmation, sans ouvrir le réseau |
| Perte de réponse après transaction | Le reçu est retrouvé en préparation, un seul POST d’envoi pour cette offre |
| Droit retiré | Refus après contrôle serveur, 4 candidatures et 4 reçus à la fin de l’ensemble du scénario |

Les **18 contrôles serveur** comprennent le rejet des versions ou consentements incorrects, le retrait de plan, quatre opérations concurrentes, le retour arrière, la réconciliation des références, la lecture Recruteur et le passage à ACKNOWLEDGED vu des deux côtés. [Contrat du banc](PROTOCOLE.md). Aucune pièce spécifique ou réponse à un questionnaire n’est envoyée sans adaptateur autorisé. Un dossier nécessitant un complément est explicitement exclu du lot. Aucune candidature externe intégrée n’est réputée compatible. Les formulaires des partenaires restent à terminer chez eux. Ni dépôt distant, ni délivrabilité hors du banc, ni contrôle de compte réel ne sont attestés.

## Critères et Cameroun

[Audit par étape](AUDIT-CM.md) et [comparaison exécutée](offer-funnel.test.mjs). Les sept contrôles sont passés. Le code partagé de la [PR 192](https://github.com/kenzimayaka-glitch/Jobly/commit/1c0b17fee39bc570873e05427564f9963e2f551a) reste inchangé. Le cas de simple lecture ne devient jamais une candidature native. Les offres externes doivent en outre présenter une voie HTTPS sûre et spécifique distincte de la source, avant toute proposition de finalisation.

| Même corpus de 38 cas construits | Règles témoins | Deux hypothèses de laboratoire |
|---|---:|---:|
| Acquisition | 35 | 35 |
| Extraction et preuves | 20 | 23 |
| Après déduplication | 18 | 21 |
| Stock admissible avant requête | 10 | 13 |
| Offres visibles après accès et filtre | 8 | 11 |
| Lecture seule / voie directe | 7 / 1 | 10 / 1 |
| Premières publications admissibles sur 30 jours | 7 | 10 |
| Dont locales / distantes explicitement CM | 6 / 1 | 9 / 1 |

Le minimum de longueur et la date limite éliminent certains cas documentés. Sur le corpus contrôlé, les motifs exclusifs SHORT diminuent de 4 à 2 et NO_DEADLINE de 3 à 2. La recommandation personnelle au seuil de 50 reste à un résultat. La comparaison modélise les décisions à protections constantes. Elle ne chiffre pas les rejets de production. L’expérience HTML du parseur FNE d’origine et les variantes de laboratoire sont séparées de la projection sur 38 cas.

**Recommandation** — Conserver les réglages actifs. Étudier sur corpus autorisé le passage de 120 à 60 caractères uniquement si l’employeur, le métier et la mission sont confirmés. Accepter une échéance réellement non publiée uniquement avec preuve de l’ouverture et de la date de publication. Garder les exclusions d’authenticité, de fermeture, de droits, de lieu et de doublons. Les 55 couples du registre CM ne donnent actuellement aucun droit d’écriture permanente. Une absence de nouvelle ligne après un HTTP 546 ne s’explique pas par un filtre d’affichage. Le second passage sans création n’a pas de code HTTP confirmé. Aucun résultat réel supplémentaire, aucune estimation à 300 par pays, aucun import ni changement de planification.

## Reprise privée et retour arrière

Appliquer `git apply --check native.diff` puis `git apply native.diff` depuis une copie de travail à la racine de la base exacte avec le chemin du correctif. Placer TalentOfferContent.kt et ReviewApplications.kt sous apps/android/app/src/main/java/com/jobly/android. Les deux fichiers de test vont dans le répertoire androidTest équivalent. Le test comparatif requiert une copie de la version de base de TalentOfferContent.kt dont les déclarations après les imports sont placées dans `internal object Legacy` pour éviter toute collision. Seul le banc utilise l’exception HTTP débogage limitée à 127.0.0.1, supprimée au nettoyage.

Le [correctif serveur](server.patch) de SHA-256 `1beafad8c9861cbe8a6bc72c8b31c39563fbe6b629ce213fdfe501e7cabdc18d` correspond à la sortie contrôlée de `node apply-lab.mjs --patch`. Appliquer soit le correctif, soit le banc qui le génère en mémoire depuis la base propre, jamais deux fois. Les deux routes sont les seules modifiées. Le GET des offres et les contrats d’accès partagés restent inchangés. Les contrôles portent sur le nombre déclaré, le rôle, le droit du plan au moment de l’envoi et le quota hebdomadaire. Le protocole séquentiel conserve la possibilité d’un résultat partiel par offre. La taille déclarée ne constitue pas un identifiant de lot transactionnel côté serveur.

Pour annuler dans une copie isolée, inverser les correctifs avec `git apply -R`, rétablir la fiche de référence et retirer les seuls fichiers propres à ce delta. Aucune migration à inverser. L’intégration officielle, les paramètres serveur et la signature sont hors de cette validation.
## Vérification PostgreSQL indépendante

Le [run 52470953883](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52470953883) a réussi sur PostgreSQL 16.16. Le [banc](pg.sql) crée un schéma synthétique minimal sur un serveur temporaire sans écoute réseau et installe directement les fichiers Jobly de quota hebdomadaire et de candidature native. [Empreintes et compteurs](banc/postgres.txt). Les contrôles s’exécutent avec les rôles isolés et des sessions séparées pour les écritures concurrentes.

Une candidature seule, deux réussites sur trois en lot, la fermeture, la répétition, le quota, la perte de rôle et le CV devenu différent ont été vérifiés. Quatre appels simultanés pour une nouvelle offre retournent la même référence. État final de cette base indépendante, quatre dossiers et quatre reçus. Les rôles anonymes et authentifiés ne disposent pas du droit de lecture directe des reçus ni d’exécution de la fonction. Le banc détruit la base en sortie. Ce résultat vérifie le SQL du dépôt séparément du trajet Android → HTTP → SQLite et ne qualifie pas la configuration d’un projet Supabase en ligne.

## Contrôle de la fiche courte

Le [candidat intégré 63f87550](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/63f8755047df44d74fc3423aaae0aecc39a058d7/recettes/jobly/offres-20261229) contient l’adaptation START, le contrôle à pose constante de R2 et les corrections de la fiche courte. Il conserve les routes, les contrôles d’accès et les contrats du lot testé. Le [run Jobly 52472965596](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52472965596) a vérifié uniquement le dernier écart et les interactions adjacentes. [Journal et empreintes](final/mesures.txt).

L’intertitre « Candidature » apparaissait sans contenu au-dessus du bouton. Le [test](controle-fiche/OfferLabTest.kt) vérifie maintenant son absence dans ce cas. « Postuler » reste visible au pied de l’écran, ouvre le récapitulatif et permet de revenir sans envoi. Le contrôle de lecture seule exige l’absence des commandes d’envoi et de panier. Le lien d’origine reste accessible. Le texte explique que Jobly n’envoie aucune candidature pour cette annonce. Aucun lien externe ouvert pendant cette vérification.

| État | Android 8 | Android 15 |
|---|---|---|
| Lecture sur données identiques | [Avant](banc/before-26.png) · [Après](banc/after-26.png) | [Avant](../start01-20261229/controle/before-35.png) · [Après](../start01-20261229/controle/after-35.png) |
| Annonce courte, action ancrée | [Corrigée](final/solo-26.png) | [Avant correction](../start01-20261229/controle/solo-35.png) · [Corrigée](final/solo-35.png) |
| Consultation seule, français | [Source](final/origin-26.png) | [Source](final/origin-35.png) |
| Consultation seule, arabe RTL et texte 200 % | [Source](final/rtl-26.png) | [Source](final/rtl-35.png) |

Les six captures datent des deux exécutions de la fiche sur le même APK de débogage `ea8460747f489dd701bd942c944fe9a4a133f3417e1475a398ad27e213a354de`. En français le titre, le lieu, la provenance et le bouton ancré tiennent dans le premier écran de la fiche courte. En arabe, la capture suit le déplacement jusqu’au lien. Le haut du titre est alors au-delà de la fenêtre de défilement. Le texte français de l’offre synthétique reste fidèle à la source. Les libellés d’interface et le sens de lecture suivent la langue choisie.

**Conclusion globale du run en échec.** Les deux scénarios de fiche sont réussis. Le test indépendant de résolution de J’IA sur API 26 a détecté un changement de budget entre les vues. Les [deux images de diagnostic](final/) avec préfixes C01 et light ne constituent pas une paire de résolution égale. [Analyse et reprise ciblée de J’IA](../jia/volume-20261229/CONTINUITE.md). Aucun changement de logique de candidature après la qualification du lot.
