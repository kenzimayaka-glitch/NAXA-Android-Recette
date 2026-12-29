# Collect 0.34 · Fiche de raccordement pour le propriétaire My NAXA

**Proposition à accepter côté autorité.** Le client est figé à `08f718f4d85093141798f268440ba2ef03475b91`. Aucun service ni certificat n’est créé ici. [Contrat et vecteurs de sérialisation](membership-v1.json) · [Admission inactive](admission-034.json) · [Contrôles de remise](REMISE.md) · [Preuves Android](../revue/README.md).

## Décision attendue

| Responsable | À confirmer avant la construction officielle |
| --- | --- |
| My NAXA | Accepter ou refuser collect-membership-v1, la vérification indépendante de l’identité, la décision liée à un seul site et le retrait côté serveur. Désigner l’origine privée JOIN et sa clé publique de réponse. |
| Exploitant du canal | Désigner l’origine privée NOTICE et sa clé publique de publication, la frontière d’accès réseau et la procédure de retrait, y compris pour le téléchargement. |
| Mainteneur Jobly | Admettre la provenance Collect seule, la version 34, les quatre paramètres approuvés et la nouvelle empreinte du lot. Réserver le créneau et vérifier le certificat historique. |

Les propriétés de construction sont `NAXA_COLLECT_JOIN_HOST`, `NAXA_COLLECT_JOIN_SPKI`, `NAXA_COLLECT_NOTICE_HOST` et `NAXA_COLLECT_NOTICE_SPKI`. Chaque hôte est un nom DNS en minuscules, de 253 caractères au maximum, sans schéma, port, chemin, adresse IP ou joker. Le client ajoute HTTPS sur le port standard. Aucun nom de domaine n’a été attribué. L’autorité doit confirmer son contrôle du nom, la chaîne TLS reconnue par Android 8 et récent, le périmètre réseau individuel et l’empreinte SHA-256 du DER par un moyen indépendant. Conserver ces décisions dans le circuit protégé.

Les deux épingles correspondent aux **clés de vérification des messages**, indépendantes du certificat TLS et de celui de l’APK. Le client vérifie l’hôte par TLS Android et la signature du corps par la clé SPKI correspondante. Il ne réalise pas un épinglage supplémentaire du certificat TLS. SPKI X.509 DER en Base64 classique sur une ligne, RSA 2 048 à 4 096 bits conseillé, entrées distinctes. Valider la clé décodée et sa provenance, pas seulement la syntaxe Gradle. La rotation de ces clés exige une version signée avec les nouvelles épingles. Aucune clé privée dans le profil. Aucun en-tête bearer de connexion institutionnelle pour ces deux services.

## Première adhésion

POST `https://{JOIN_HOST}/collect/v1/membership`, sans redirection ni cache. Le fichier JSON voisin décrit des octets à échanger en texte brut. Ne jamais transmettre le conteneur JSON lui-même. Chaque exemple est non signé et non habilitant. Pour la vérification croisée, l’adaptateur signe les octets UTF-8 exacts de chaque réponse en environnement isolé. Le client génère un UUID frais pour chaque échange. Pas de BOM, CR, saut de ligne final, suppression d’espace ou transformation Unicode. En-tête X-Collect-Signature en Base64 standard, RSA PKCS#1 v1.5 avec SHA-256. Longueur de réponse explicite. Éviter la compression du transport. Aucun cookie ni identifiant de client métier requis par le protocole.

Les cinq lignes de demande sont la version, le package, REQUEST ou STATUS, la référence UUID de la demande et le défi UUID de cet échange. Écho intégral des cinq lignes dans la réponse, puis LF et décision. Une référence reste stable jusqu’à effacement local. Chaque renvoi explicite de REQUEST doit être idempotent et renvoyer une décision fraîchement signée. STATUS ne crée rien. Après une interruption, privilégier STATUS. Une référence inconnue ne doit jamais produire PENDING pour une demande qui n’a pas été reçue.

| Observation | Comportement exact du client et obligation de l’autorité |
| --- | --- |
| Origine ou vérificateur absent | Référence copiable, mention non envoyée, aucun appel ni droit. Une configuration partielle doit échouer à la construction. |
| PENDING | Demande reçue, affectation en attente. Aucune session. Le client propose une vérification manuelle. |
| APPROVED | Ajouter les sept lignes LOGIN, 120, organisation, site, acteur, projet, clé publiable. UUID canoniques minuscules non nuls. Projet de 20 caractères alphanumériques minuscules et clé conforme à `sb_publishable_[A-Za-z0-9_-]{16,160}`. Le client construit l’origine du projet approuvé. Une seule connexion bornée est proposée. |
| REVOKED | Condamnation de cette référence, même après relance. L’autorité doit aussi refuser les anciennes sessions et jetons à la source. Aucun retrait local ne remplace la révocation serveur. |
| Autre réponse, y compris DENIED, HTTP non 200, délai, preuve ou écho invalide | Accès verrouillé et vérification impossible. Une erreur HTTP ne retire pas durablement la référence. Nouvelle lecture explicite possible. Le code 34 n’a pas d’état métier DENIED. Ne pas assimiler un refus initial à une révocation sans accord sur ce sens. |

La référence et le défi ne prouvent ni identité ni mandat. My NAXA doit contrôler le canal de remise et l’identité du demandeur hors de ce message, puis vérifier le décideur, le projet, l’organisation, le site et le compte, limiter les tentatives et journaliser la décision sans données métier. Ne pas libérer une configuration à un tiers muni de la seule référence. Si cette protection de transport et d’association n’est pas réalisable sans une preuve d’identité supplémentaire dans la requête, refuser le raccordement v1 et convenir d’une évolution avant mise en service.

LOGIN autorise la tentative de connexion. L’établissement valide l’identité, les facteurs, l’appartenance au site, les conditions applicables, la session et les opérations. Aucune création d’espace ni élévation de rôle. Un changement d’organisation, site, acteur, projet ou clé échoue sur une référence déjà liée. Une nouvelle affectation exige une nouvelle référence. L’effacement local ne vaut pas annulation distante.

Temps compté depuis l’envoi par horloge monotone. Connexion 5 s, lecture 8 s, réponse acceptée jusqu’à 15 s. Affectation de 120 s, relue après 45 s tant que l’activité reste visible. Le retrait doit être effectif au serveur immédiatement. L’arrêt de l’activité libère le rattachement et invalide la tentative en vol. Après relance, vérification fraîche obligatoire. Le client conserve la référence, une empreinte de liaison et le marqueur de retrait. Les preuves API 26 et 35 portent sur le banc local. L’échange sur HTTPS avec l’adaptateur My NAXA reste à prouver.

## Annonces et installation privées

GET `https://{NOTICE_HOST}/collect/v1/notice?challenge={uuid}`. Réponse 200 signée avec la seconde clé, signature identique dans son principe au contrat ci-dessus, de 1 à 16 384 octets en UTF-8. Les **18 lignes** dans l’ordre sont décrites dans [notice-v1.json](notice-v1.json). L’horloge monotone limite la lecture à 30 s. Aucun champ d’expiration absolue n’existe dans v1. L’origine doit interrompre les réponses en cas de retrait. Un défi ancien ne doit pas réactiver une publication.

GET `https://{NOTICE_HOST}/collect/v1/{versionCode}.apk`. Même hôte, taille et SHA-256 exacts. Reprise possible avec HTTP 206 et Content-Range strictement cohérent. HTTP 200 reprend depuis zéro. Aucun lien tiers. Vérification du package, du code, de la version, de la signature historique et du consentement Android. Le client exige de nouvelles lectures concordantes pour poursuivre. Contrôler aussi le refus à l’extérieur du réseau privé, après révocation et en accès direct à l’APK. Une clé de vérification publique ne restreint pas le téléchargement. Sans réseau privé approuvé compatible avec le client, garder les deux routes fermées.

## Retour d’interopérabilité attendu

Pour chaque cas, conserver le numéro d’exécution Jobly, la révision des deux côtés, le statut HTTP, la décision expurgée, le délai mesuré et le verdict. Ne joindre ni partie privée, ni données de compte, ni projet ou clé de publication. Distinguer la conformité des octets, l’identité du demandeur, la décision humaine et l’autorisation réelle de chaque opération. Seuls les contrôles du client sur banc sont acquis.
