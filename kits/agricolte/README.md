# Agricolte · contrôle privé hors connexion

Version 0.2.4 code 7 · candidat d4f21683f53d5c3bbd225cff1c0b04394b5cb1a2 · recette Jobly 52311366917.

Ce dossier ne contient ni APK, ni compte, ni clé. Aucun déclencheur et aucune commande de téléphone. Le pilote central conserve l’exclusivité de la recette physique. La présence du kit ne vaut pas autorisation d’installation.

1. Vérifier la réussite des trois jobs officiels sur Jobly pour ce seul candidat. Comparer la provenance du lot et le SHA-256 avant signature. Conserver la preuve des deux remplacements et du premier démarrage neuf.
2. Après remise privée authentifiée seulement, compléter signed, bytes et jobly_run dans candidate.json avec l’empreinte SHA-256 signée, la taille signée et le numéro du run officiel réussis. Le fichier actuel refuse toute entrée, y compris l’ancien APK code 6. Conserver physical_activation à false.
3. Sur le banc isolé autorisé, python3 verify.py <fichier.apk> <répertoire-build-tools-36.0.0> contrôle le paquet avec les outils Android Linux installés. Aucun téléchargement. L’empreinte doit provenir du run Jobly, jamais du fichier soumis sans preuve indépendante.
4. Le pilote compare le paquet, la version et le certificat avant tout remplacement. Aucune désinstallation ni suppression des données. Conserver les contrôles déjà acquis. Pour les champs sensibles, vérifier visuellement les touches, la bande de suggestions et la position du champ avec des données fictives. Aucune copie de la fenêtre protégée. Aucune opération réelle.

Les tests de test_metadata.py valident uniquement les décisions du contrôleur sur métadonnées fictives. Le contrôle du paquet signé reste distinct.
