# Finance 0.31 · revue du responsable de la diffusion

**Décision attendue** — Examiner l’admission de la seule variante Finance proposée dans le circuit protégé Jobly. Ce dossier ne déclenche rien. Ne pas lancer la signature tant que les réserves commerciales internes restent ouvertes.

Le texte [finance-qualification-officielle.yml.txt](finance-qualification-officielle.yml.txt) est une proposition non exécutable depuis cette branche. Vérifier l’empreinte SHA-256 `be5be84e078b3502e7f6f5581ad0dd65da05e256e13b41fbf1efa40d445522d1`. Le chemin envisagé chez Jobly est `.github/workflows/finance-qualification-officielle.yml` dans le dépôt kenzimayaka-glitch/NAXA. L’admission du chemin relève du propriétaire des protections. La proposition conserve le dépôt, le push sur main, l’environnement production sur les trois jobs, les références de secrets, les enveloppes privées et les vérifications de provenance. Chaque étape de signature et d’installation exige la provenance du chemin exact proposé. Ne déplacer aucune référence protégée. Aucune relance d’un ancien run.

Vérifier [les trois lignes modifiées](admission.diff.txt) par rapport aux objets Audrey `69da0a4580c816ce91c5e578f5581d3f1816aff7` et `63a35a8467c552d27fa5505667dca9affa9bfa90`. Les appliquer exclusivement aux copies de fabrication dédiées à Finance. Aucun changement au script ou au registre partagé.

Le [manifeste](manifest.json) fixe le commit, l’arbre, les objets préparés et le SHA-256 du transfert. La préqualification n’est pas une entrée de signature. Le circuit doit produire son propre build et disposer de ses approbations. Transfert du profil mobile public sous enveloppe éphémère uniquement. Utiliser le projet vérifié par les migrations Finance, sa clé mobile publiable et le bootstrap UUID v5 du namespace URL de https://<ref>.supabase.co/cm.naxa.finance. Aucun droit n’est attaché à ce dernier. Reconstituer les 493 objets de l’arbre plus trois fichiers de qualification, sans fichiers étrangers. JSON UTF-8 avec clés triées, séparateurs compacts, caractères Unicode conservés. Pour chaque chemin, conserver le mode, le SHA du blob et le texte ou null pour le seul logo brand.png dont les octets sont identiques sur la base Jobly. Pour les fichiers finance_access.webp et naxa_group.png, le texte est le Base64 standard sans espaces du fichier binaire. Vérifier son objet Git après décodage. Le profil mobile JSON contient les trois clés bootstrap, project et publishable, également triées, suivies d’un saut de ligne final. Compresser le dictionnaire de transfert au format XZ par le module Python lzma, préréglage 8. Toute divergence du condensat demande une nouvelle revue.

Le job historique d’installation sur émulateur vierge ne suffit pas pour la mise à niveau. Compléter séparément la fiche privée avec les deux paquets authentifiés. Exiger également la signature du manifeste de mise à jour, les essais de refus et la comparaison des données avant toute distribution.

Le [contrôle statique du texte antérieur à la rotation du destinataire](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52423227306/job/162164184911) a réussi sur Jobly. Aucun contrôle d’approbation de production n’a été exécuté.

### Révision de contrôle et preuves de recette

Statut HOLD. Laisser le texte de la proposition inactif tant que les conditions de diffusion et le créneau du propriétaire ne sont pas levés. Aucune mise à jour de main ou des règles de protection ne découle de cette fiche. Toute différence entre la révision demandée et les objets de fabrication impose de refaire le dossier.

Le rapprochement du journal OD a été vérifié sur PostgreSQL isolé et sur le code Android en mode de test. Le circuit de distribution garde les opérations synthétiques désactivées. Aucune preuve de conformité fiscale ou de signature n’est apportée par ce contrôle.

[Revue privée des rendus](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/250444843f76dbda4451221d378ef83c819ea282/preuves/naxa-finance/0.30). Les 142 PNG sont des observations issues de révisions de travail successives. Ils ne prouvent pas une installation signée. Le porteur du circuit conserve la responsabilité de la remise éphémère du profil et du contrôle des empreintes de bout en bout. Les archives ne contiennent aucune clé.

### Contrôle de réception du 29 décembre 2026

**En attente de confirmation du pilote.** Modification de la seule ligne 435 du texte inactif, certificat de remise CMS. Le texte précédent `12ecafe1c2683d0f318cd935f81e5ea81ec7e0315cb2f694ae00d57e800a6766` et son enveloppe de validation restent référencés dans le manifeste à titre historique. L’arbre de fabrication, le paquet, le certificat Android attendu, les secrets référencés, l’environnement production des trois jobs et les gardes de provenance restent identiques. Les quatorze blocs de commandes ont été contrôlés en syntaxe uniquement. Aucune approbation de production obtenue par ce contrôle.

Le destinataire RSA 3072 utilise le certificat DER de SHA-256 `3be488f2843f8a293922a45a9fda3fb1c81a3884934f595d35284ce324e875ef`. Validité du 29 décembre à 02 h 34 min 50 s UTC au 31 décembre 2026 à 02 h 34 min 50 s UTC. Usage de chiffrement de clé et de protection du courrier. Le certificat est épinglé pour cette remise uniquement. Ne jamais l’ajouter à un magasin de confiance. Contrôler à nouveau la période avant la remise et arrêter en cas d’expiration.

[Contrôle Jobly](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52434369759/job/162201606206) · [Archive du défi](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52434369759/artifacts/18107607710) · rétention prévue de 24 heures. L’archive contient un unique défi synthétique chiffré. La clé privée de réception demeure chez le pilote.

| Contrôle | SHA-256 |
|---|---|
| ZIP du défi | `e6b756bbe3e0f935660337ef8393d8c049f657e2f2c82ef6e1724e953f1d4d3c` |
| finance-031-check.cms, 715 octets, CMS DER, AES-256-GCM, RSA 3072 | `42b86d4cbdc1abb85ca383b551f96832c6c898268145d4ba853db7e13299ae0c` |
| Résultat binaire attendu après ouverture | `651cf1eca49633b5f496a0786e5e7b3f3083607022024d8e426c4a906ce11dd4` |

Le pilote confirme l’empreinte après déchiffrement CMS binaire et vérification du tag GCM, sans communiquer sa clé privée. Cette confirmation précède toute admission de ce nouveau texte sur le circuit propriétaire. La signature, l’installation et la conservation de données restent à contrôler sur le paquet effectivement livré.
