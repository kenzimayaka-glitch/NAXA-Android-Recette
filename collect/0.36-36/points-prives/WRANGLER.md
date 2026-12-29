# Session Wrangler du propriétaire · première étape autorisée

Utiliser uniquement la session déjà autorisée sur le poste propriétaire. Aucune ouverture du tableau de bord refusé. Aucun envoi de jeton, capture, clé ou sortie de console dans une conversation. Aucune commande de connexion, installation payante ou modification de politique.

## 1. Lecture locale dans la session existante

Hors de tout dépôt ayant un wrangler.toml ou un fichier d'environnement, vérifier la version et l'identité de la session localement, sans redirection de journaux ni enregistrement des sorties.

```sh
wrangler --version
wrangler whoami
```

Si l'outil ou la session manque, ne pas tenter d'authentification. Le mainteneur déjà titulaire de la session effectue cet inventaire. Rechercher dans son registre autorisé les deux services réservés à Collect, les origines privées et le registre d'installations. Seulement pour les noms effectivement identifiés, utiliser `wrangler deployments list --name "$nom_verifie"` en lecture seule. Cette commande ne découvre pas les noms, les politiques Access ni le coffre. Ne jamais inventer une URL, interroger un autre produit, lister les secrets ou utiliser une session différente pour contourner une restriction.

## 2. Dossier de preuve produit par l'équipe technique

Avant toute création, confirmer le contrôle exclusif des deux origines, leur indisponibilité sur Internet public, les deux fournisseurs et le registre privé de Services RPC, l'isolation, le forfait sans frais, le refus par défaut, la révocation par appareil et par titulaire et le chemin de retour. Prouver sur Android que le transport présente une identité enrôlée et révocable liée au titulaire, à l'installation et à la session sans dépendre d'une assertion du client. Si ce transport n'existe pas, arrêter avant création. Faire évaluer séparément l'enrôlement et les adaptations Android nécessaires. Ne jamais générer de certificat de démonstration pour le code 36.

Confirmer l'absence de nouveaux droits, de dépense, d'accès à d'autres produits et de projet supplémentaire. Réutiliser les clés d'usage admissibles. Seulement si le besoin est démontré et toutes les conditions remplies, le gestionnaire du coffre déjà autorisé provisionne les deux clés non exportables distinctes avec les droits existants. La prise en charge de la signature RSA applicative doit être démontrée par une opération sign-only du coffre, pas par un secret Wrangler, du texte dans une variable ou la simple désactivation de l'export après import. Le contrat des fournisseurs et les refus indispensables sont dans PORTS.md.

L'équipe technique produit dans un répertoire privé un review.json conforme à review.empty.json et les deux fichiers JOIN.spki.der et NOTICE.spki.der à partir des exports strictement publics du coffre. Aucune valeur ne doit être demandée au propriétaire. Les champs worker et provider proviennent du registre de déploiement revu. Les deux worker commencent par naxa-collect-join- et naxa-collect-notice-. Le registre et les deux fournisseurs sont préexistants. Les champs until sont exprimés en secondes Unix. Les empreintes sont SHA-256 hexadécimales sur les octets exacts. Les trois forbiddenPins sont les empreintes SPKI des certificats APK et TLS, différentes des empreintes des certificats entiers. Pour chaque clé de evidence, joindre un fichier du même nom suivi de .evidence. Ajouter JOIN.evidence et NOTICE.evidence. Les pièces attestent les contrôles, sans données personnelles. Le profil indépendant de revue doit vérifier les décisions signées et fournir, par un canal distinct, le digest du review.json dans un fichier en lecture seule. Ne pas fabriquer le témoin depuis une copie locale non authentifiée du dossier.

## 3. Simulation Wrangler locale sans publication

Depuis cette arborescence privée, avec Wrangler déjà installé et Python doté de cryptography, exécuter uniquement la commande suivante sur les chemins absolus fournis par la revue indépendante.

```sh
bash wrangler-owner.sh "$dossier_revu" "$empreinte_independante"
```

Le script vérifie les empreintes et les deux profils sans consommer de jeton Wrangler. Il appelle uniquement wrangler deploy --dry-run pour les deux paquets sans routes, dans un répertoire temporaire sans fichier d'environnement, puis détruit ce répertoire. Aucune commande distante de déploiement n'est incluse. Une réussite locale ne prouve ni les noms réels ni les droits des Services RPC. Après cette étape, les preuves d'hébergement, d'identité, de non-exportabilité, de refus, de quota et de retrait doivent être relues. Aucune publication implicite. Refaire ensuite la qualification de l'entrée Release avec les transports homologués et réserver séparément la signature historique.

## 4. Fermeture et retour

Avant toute mise en service ultérieure, enregistrer les identifiants immuables des versions précédentes de chaque Worker et de la politique privée. Au premier défaut, révoquer l'admission Collect dans le registre dédié et interrompre les deux points d'entrée privés. Vérifier les refus sur un flux ouvert et sa reprise. Ne jamais exposer le domaine de secours workers.dev. Restaurer uniquement une version antérieure toujours admise et dont les clés restent valides. Si aucune version admise n'existe, rester fermé. Conserver les preuves et la piste d'audit sans données client. Ne supprimer aucune clé ni objet partagé et ne pas relancer de migration. L'absence de déploiement à ce stade ne demande aucun retour de production.
