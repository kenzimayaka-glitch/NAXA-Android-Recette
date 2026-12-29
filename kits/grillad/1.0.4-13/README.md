# GrillaD 1.0.4 (13) · Préparation hors ligne

Source Audrey 2d6ed016b779b5d03e7d34b5b18ad8001139cd64. Le code 12 est la référence précédente de développement. La version commerciale antérieure installée et son certificat doivent être contrôlés indépendamment par le pilote. Aucun binaire dans ce lot. Aucun accès à un appareil. Ne pas exécuter de recette physique.

## Ordre de levée des blocages

1. Obtenir la décision de provenance sur le dépôt source et son historique. Rattacher par revue la révision admise sans forcer de branche. Reconstituer ce dossier si le SHA change. L’origine publique actuelle, la branche de recette partagée et ce dépôt de documentation ne sont pas des origines de signature admises.
2. Exiger une politique approuvée et inactive jusqu’à validation du dépôt Jobly privé dédié, identités numériques, branche protégée, SHA du contrôleur, certificat historique épinglé, récepteur indépendant et vérification séparée. Ne pas utiliser les sept noms historiques pour renommer les contrôles partiels. Lire dans admission.json les chemins exacts et leurs empreintes. Conserver chaque succès officiel sur le même SHA, les identifiants des jobs, la tentative, les empreintes des artefacts et un reçu vérifié contre le rejeu.
3. Contrôler la conformité des services hébergés et l’absence de fixtures. Qualifier Drive autorisé, les fonctions de fidélité, la composition et les exigences visuelles restantes. Geler la source. Recueillir la revue et l’accord du propriétaire sur ce dossier exact. Le contrôle de clé doit précéder toute signature dans l’environnement protégé. Aucune approbation n’est consignée ici.
4. Après signature officielle seulement, le pilote récupère le certificat et le SHA-256 attendus par un canal indépendant du lot. Vérifier les sommes du kit depuis ce commit immuable puis utiliser le vérificateur hors ligne avec le dossier contenant uniquement les trois fichiers attendus, les outils Android de confiance et les paramètres suivants.

```
python3 verify_bundle.py "$LOT" --tools "$BUILD_TOOLS" --source 2d6ed016b779b5d03e7d34b5b18ad8001139cd64 --version 1.0.4 --code 13 --certificate "$CERTIFICAT_OFFICIEL_SHA256" --expected "$APK_SHA256_VALIDE"
```

Le refus du dossier vide est une contre-épreuve. Il ne valide aucun APK. Le contrôle de mise à niveau sur émulateur requiert un ancien APK officiel de code inférieur autorisé et le nouveau signé. Comparer les données locales non sensibles avant et après la mise à jour sans désinstallation. Enregistrer empreinte, taille, version, certificat et résultat avant de préparer le créneau physique distinct. Les sommes internes servent au contrôle d’intégrité et n’attestent pas à elles seules la provenance.

Le dossier `entrees/` permet de rapprocher chaque exécution des objets Git du commit d’origine et des empreintes SHA-256 de ses fragments avant chiffrement, épinglées dans le workflow correspondant. Les capsules temporaires ont été retirées de la branche. Les fichiers de synthèse ne contiennent ni charge utile, ni clé, ni jeton, ni lien de publication. Ils ne remplacent pas les reçus indépendants exigés.

La revue de provenance associe la proposition historique à 42 jobs répartis entre les sept procédures. Tous les workflows et les sept scripts de garde conservent leurs empreintes. Seules les deux lignes de numéro de version modifient le fichier Gradle par rapport au code 11. La référence d’origine doit être revue indépendamment. La politique historique n’est ni modifiée ni activée par ce dossier.
