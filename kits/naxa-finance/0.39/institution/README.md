# Finance 0.39 · 30 décembre 2026 · Raccordement institutionnel

Ce constat actualise ADMISSION_SERVICES.md, qui décrivait la situation avant intervention. Migration ciblée `20261230004903_naxa_finance_039_institution_scope_dossier` confirmée par le catalogue de la cible historique. [SQL exact](service.sql) · SHA-256 `0993baf650f22b731b86e72192acc39aff5d69d2636da92848649eecffc6f228` identique au lot Jobly. Ne pas réappliquer. Aucun changement des fonctions métier ou tables préexistantes, des droits des personnes, des abonnements ou des clés.

## Preuves

[Jobly 52648986423](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52648986423/job/162929282304) · `05a0c05dab67b2fb3e7ccff800ada39148e98356`. Le fichier de test est la concaténation de fixture.sql, service.sql et assertions.sql dans PostgreSQL isolé. Le résolveur de session, les tables de correspondance et le reçu de l’extrait sont synthétiques. Le test emploie un document non vide de contrôle, sans produire un classeur fiscal. L’appel applicatif utilise le rôle authenticated. Contrôles positifs du plan, santé, lecture du dossier et double confirmation avec une seule trace. Refus du mauvais site, retrait de santé indépendant du plan, pièce révoquée puis retrait central bloquant les deux interfaces. Transaction annulée. Première tentative 52648894074 interrompue par un délimiteur SQL incorrect avant installation, corrigé dans l’entrée de la passe réussie.

Sur la cible, comparaison SHA-256 du texte PostgreSQL de chacune des quatre fonctions aux quatre corps testés, concordance 4/4. Contrôle sans identité applicative sur UUID aléatoires, SQLSTATE 42501 sur plan, health, read et verify. Aucune écriture de reçu. Six tables privées avec RLS, aucune autorisation directe de lecture ou mutation à anon ou authenticated. Seules les deux nouvelles fonctions publiques sont invocables par authenticated. Aucun accès anonyme. Les fonctions privées ne sont pas exécutables directement par les rôles applicatifs.

| Fonction | SHA-256 du corps installé |
|---|---|
| finance_dossier | `58c5a53bd7829552c66620f0e6dc309862c70038e0fd580a77c1b404b8285aa7` |
| finance_institution_until | `39a338b281fb61254037d78e8a8a042a7cb89d4b2904a283b88812e84cd9dbb0` |
| finance_join_sources | `a3ee13113754c5022a5ee35c5d741e0df2c7f1af82f07cfa31d7667d0be22f1a` |
| finance_scope | `949da075fb86cb6e1263869706cb6f7536317e88829ac318bbac3d78574cee13` |

## Passage à un dossier autorisé

Les lectures interrogent la décision My NAXA, les rattachements organisation et site, le rôle, l’abonnement et sa durée, l’édition des conditions et l’accès Finance. L’identité provient du résolveur déjà déployé. La liaison doit correspondre à la décision exacte et à une révision de service valide. La consultation du plan et celle de la santé sont distinctes. Le dossier nécessite en plus une offre éligible, le mandat d’extrait, le reçu commun et les pièces autorisées. Aucun déclencheur partagé n’est installé.

Les projections privées dépendent des autorités, sans droit d’écriture client. Le responsable institutionnel doit fournir un rattachement de recette déjà approuvé, avec une décision My NAXA, une souscription et un site compatibles. Le gestionnaire Finance habilité y associe la lecture versionnée et sa portée, le reçu d’extrait V3, les pièces et le dossier autorisé. L’outil privé de rapprochement requiert le contexte d’un acteur résolu. Aucun chargement automatique ni acteur de substitution. À la clôture, aucune liaison n’est affectée sur la cible. Ne pas transformer la fixture en compte hébergé. Restent à constater avec ce contexte unique la lecture plan et santé ainsi que read puis verify au travers du client. Cette admission hébergée positive n’est pas prouvée par les appels SQL négatifs.
