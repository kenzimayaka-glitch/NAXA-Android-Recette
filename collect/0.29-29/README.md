# NAXA Collect 0.29 · revue privée du code 29

**Kit inactif.** Aucun APK, droit de publication, profil de production ou instruction de démarrage du téléphone. La branche du kit 0.28 reste intacte.

[Sources Audrey](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/99614ecb16079b47fc9d564033d42abd9fd3e669) · arbre `cd03db6a2601a81890d66eb932949165add1992c` · [qualification Jobly](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52412465387/job/162127631723) · [base de ressources](https://github.com/kenzimayaka-glitch/NAXA/commit/86fd55ef536d272f3ea61af9cfd166f73eb26d5c).

Les fichiers de contrôle sont ceux de l’arbre qualifié. Le vérificateur de distribution a pour objet Git `d680163c9d81652397e1af7b7792f1a3b9788f60`. Le rapport de qualification porte sur une release non signée à profil synthétique et des essais de débogage isolés. Son empreinte est impropre à la diffusion.

## Admission par le mainteneur

1. Vérifier le registre, les deux contrôles de version et la base des trois images dans admission-inactive.json. Les fichiers de l’application et le SHA du candidat restent indissociables. Préserver le contrôle des objets Git, le chiffrement du transfert et la provenance protégée.
2. Faire authentifier le profil organisation et le service d’annonces. Le modèle profil-inactif.json ne contient aucune valeur utilisable. Le script actuel fournit les propriétés ORG mais omet NOTICE. Prévoir pour Collect seul l’injection des cinq propriétés listées dans la proposition. Vérifier le domaine HTTPS autorisé et authentifier l’empreinte de la clé de vérification publique distincte de la clé APK. Rejeter tout champ absent, hôte de test ou redirection. Les profils remplis restent hors du dépôt.
3. Après qualification de la configuration retenue et accord de créneau, faire recenser par le propriétaire la révision Collect, la base d’images et le digest du lot approuvé complet. Ne jamais remplacer la source commune aux autres applications. La matrice protégée, le commit Jobly, le run et l’environnement production doivent rester liés. Aucun artefact de laboratoire ou d’une autre exécution ne peut être promu.
4. En mode signé, comparer le manifeste à la référence indépendante du circuit protégé. Exiger un seul certificat historique, taille et SHA-256 du binaire final, version croissante, installation neuve et mise à niveau sans désinstallation depuis la dernière distribution authentifiée. Vérifier les brouillons conservés, les préférences, l’opt-in, le statut de retrait et la copie retéléchargée. Les essais sur appareil relèvent du pilote central.
