# My NAXA 0.3.8 (12) · Dossier privé en attente

La distribution STAFF demeure **0.3.7 (11)**. Aucun pouvoir de signer, de publier, de changer des droits ou de déclencher un job n’est associé à ce dossier. Aucun workflow ni média ajouté. La continuité privée complète celle d’Audrey à a8eb0ff0de600adf6d70deb7cb0feb6c906ac8b5. L’adresse du dossier et les fichiers de qualification restent privés.

## Intégrité et préparation de la signature

- Source Audrey `b32804da324ce314d6b04d862ace1f2246c780aa`, répertoire apps/android/my-naxa. Comparaison exacte des 73 chemins et objets Git de l’inventaire, dont 68 entrées de construction et 5 androidTest. Run Jobly 52477190072, contrôle du manifeste, des sources, du profil et de l’absence des fixtures déjà acquis. Ne pas reconstruire la Release.
- Base privée 6e0ae44de811400b267e1a8a9ff68a9b1aeb0126. Les 22 objets binaires du sous-arbre 0b637ff4d0ece1e0f162b6bf6e3c829984bcee01 concordent en ordre et en empreintes avec unsigned.json. Somme des tailles 10 999 351 octets, .gitattributes exclu. Le SHA-256 de l’APK précédemment vérifié est 48614966ee42f4131b698f7af40e46a5822547e3e9ddc3224f002dd1e2c3f00a. Aucune réinstallation de ce fichier.
- Avant tout créneau, viser le commit de ce dossier et le plan. Après autorisation de signature uniquement, utiliser le circuit Jobly historique, précédent run 52399026149, environnement protégé et certificat existants. Relire la tête et l’arbre de départ, exclure les travaux concurrents, confirmer la capacité de signer cet APK aligné exact sans substitution. Arrêt si une reconstruction ou un changement de politique est nécessaire.
- `python -B gate.py CHEMIN_VERS_0.3.8-12-unsigned` relit alors les segments et vérifie le manifeste en mémoire. Après signature, ajouter à cette commande les chemins du fichier signé 12 et de l’officiel 11 dans cet ordre, sur banc privé disposant de zipalign et apksigner. Vérifier aussi avec le SDK le paquet, la version et la cible du plan, l’absence de débogage, testOnly, instrumentation, sauvegarde et trafic clair. Le script refuse une entrée ZIP ajoutée ou changée. Toute divergence impose une revue. Sa syntaxe a été contrôlée, aucune signature ni vérification de sortie signée 12 effectuée.
- Sur API 26 et 35, utiliser le même SHA signé en installation propre puis sur un second appareil virtuel isolé initialisé avec 11. Vérifier démarrage, reprise, version, UID, langue et thème choisis avant mise à niveau avec conservation des données. Ni désinstallation, ni écrasement de version plus récente, ni réutilisation d’une session réelle. L’APK 11 demeure la référence de remise en cas d’échec avant diffusion. Après installation du 12 ne pas forcer de rétrogradation.
- Seul un résultat conforme permet de préparer l’archivage privé, avec relecture des octets, SHA final, taille et certificat. Vérifier la restauration de l’arbre initial du circuit temporaire et attendre l’accord du pilote. La qualification des services hébergés reste distincte.

## Complément Android préparé, sans exécution

Les onze contrôles précédents ne sont pas relancés. L’inventaire de traduction porte sur 21 appels dans ServicesPanel, 32 dans N360Panel et 24 dans PrivateHandover. Les 18 paires FR/EN déléguées à ArabicStaff et les 59 triplets intégrés comportent bien une version arabe. Les expressions d’interpolation restent identiques, notamment les sites et la durée. Voir libelles.json. Cette lecture ne mesure pas la disposition visuelle ou une restitution vocale.

Le fichier lab/HandoverDeltaTest.kt est extérieur au produit. Lors d’un prochain banc autorisé, le copier uniquement dans le jeu androidTest de la construction debug isolée correspondant à la source 12 avec ses cinq fichiers androidTest, profil inerte et les transports mémoire. Lancer seulement la classe cm.naxa.mynaxa.HandoverDeltaTest sur API 26 et 35 avec AndroidJUnitRunner. N’exporter que le nombre de succès et l’étape d’échec, sans journal brut ni capture. Ne jamais utiliser un téléphone personnel.

1. Services en anglais clair à 200 %. Contrôler le secret dans la sémantique, la perte de focus dans un dialogue protégé, l’annulation de l’aperçu, le retour et la conservation d’un nouveau clip synthétique.
2. Services après perte de réponse de création. Fermer et rouvrir le panneau dans la même session, relire la même demande sans réémettre et sans remise de code.
3. NAXA 360 en arabe RTL sombre à 200 %. Deux sites synthétiques, une création, revalidations, interruption et fermeture de l’aperçu. Ne toucher à aucune application de messagerie.

Ces trois scénarios sont **préparés, non compilés et non exécutés**. Aucun nouveau résultat de banc ni écoute humaine. Aucun changement de code métier déduit du seul contrôle statique.
