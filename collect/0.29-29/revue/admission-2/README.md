# Collect 0.29 code 29 · dossier privé d'examen

**Inactif.** Aucun APK, aucune signature et aucune autorisation de publication dans cette archive. La source est 99614ecb16079b47fc9d564033d42abd9fd3e669 et l'arbre est cd03db6a2601a81890d66eb932949165add1992c. L'ancienne révision reste conservée au parent 7b9cc3818643d9fdfd4bcc8f2d09430030bde118. L'administrateur doit écarter le présent dossier en cas de nouvelle révision du candidat.

## Vérifier la provenance

1. Vérifier SHA256SUMS et la taille de 578 367 octets. Le lot de revue est reproductible, sans horodatage variable. Son empreinte ne peut servir à autoriser une diffusion. sources-review.json énumère les 357 objets Android avec modes et identifiants Git. Reconstituer les 354 textes UTF-8 seulement après vérification et lire les trois images par leurs objets Git à la base Collect indiquée. Refuser tout écart de chemin, de mode, d'empreinte ou d'arbre.
2. Vérifier la matrice, les deux scripts et les blobs épinglés dans admission.json avant tout examen du diff. La proposition modifie la seule provenance de Collect et les vérifications spécifiques à cette entrée. Le champ partagé SOURCE doit conserver sa valeur. La liaison de la révision propre à Collect au consommateur et au vérificateur de provenance dépend du mainteneur. Si le lecteur reste global, arrêter. Aucun événement de signature ne peut être émis par ce dossier.
3. Garder profile.json inactif. Les valeurs de l'organisation et du canal sont absentes. check_profile.py vérifie les octets d'un document futur avec une empreinte, un site, un projet, un hôte et une empreinte de clé reçus indépendamment par voie protégée. Le banc Jobly [52430054980](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52430054980/job/162186975560) a vérifié un vecteur recevable et quatorze refus. Le validateur vérifie des contraintes de structure et de liaison, sans qualifier un émetteur ou prouver l'autorité des valeurs. Ne jamais employer les valeurs de test.
4. Après autorisation, projeter en mémoire uniquement les cinq valeurs ci-dessous vers une copie de profil éphémère, propre à Collect, et contrôler l'égalité avec les entrées approuvées. Ne modifier aucun profil commun. Les valeurs attendues COLLECT_APPROVED_NOTICE_DOMAIN et COLLECT_APPROVED_NOTICE_SPKI_SHA256 du diff doivent provenir du contrôle indépendant. Ne jamais rendre leurs valeurs dans les diagnostics.

| Chemin dans le contrat | Champ de travail isolé | Propriété préfixée |
|---|---|---|
| organization.project | project | NAXA_COLLECT_ORG_PROJECT |
| organization.publishable | publishable | NAXA_COLLECT_ORG_PUBLISHABLE_KEY |
| organization.bootstrap | bootstrap | NAXA_COLLECT_ORG_SITE |
| channel.host | notice_host | NAXA_COLLECT_NOTICE_HOST |
| channel.spki_der_base64 | notice_spki | NAXA_COLLECT_NOTICE_SPKI |

La projection dépend d'une approbation externe authentifiée. Ne pas substituer un hôte existant au canal d'annonces ni le certificat Android à sa clé RSA. Vérifier la compatibilité du canal privé sans accès anonyme, redirection ni jeton embarqué. Après revue complète du profil, du code et des preuves, calculer le digest du véritable lot au format attendu par le circuit officiel. Conserver l'environnement protégé, le certificat, la provenance et les droits. Le diff ne modifie pas le workflow. Aucune exécution du diff de production ou de signature n'est comprise dans les tests du parseur.

## Contrat serveur

Les deux scripts adapter.py et adapter_test.py sont des pièces de qualification, exclusivement sur un banc GitHub Actions Jobly éphémère isolé. L'adaptation exige le blob 044 exact et une base temporaire vierge 001–043 sans création de compte. La table des mandats demeure vide. Aucun rédacteur institutionnel n'est fourni. Le test utilise une transaction annulée, sans accès applicatif attribué. [Étape Contrat sans autorisation](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52429721841/job/162185872387) réussie sur 48 lignes adaptées, 14 déclencheurs et deux refus. L'étape Android de ce même job a échoué sur le contrôle de débordement en arabe. Garder cette distinction lors de la revue des résultats.
