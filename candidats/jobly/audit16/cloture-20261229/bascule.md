# Rapprochement de la lecture locale et du contrat de présentation

L'archive est destinée à une revue isolée. **Aucun changement de déploiement.** Le périmètre initialement autorisé couvrait le seul GET de liste sur Vercel. Il ne permet pas de publier la combinaison ci-dessous. La révision de production observée est bcae09566a22b1ff059bb1913c1cae5d20bafc8e.

## Contenu de la source Android

Le client du candidat signale `marketProtocol=local-v2` en lecture locale. Un profil reconnu reste lisible via l’ancien contrat si la réponse porte un marché. Une recherche locale explicite exige une réponse v2, le pays exact et des lignes du même pays. Si le marché est inconnu, aucune donnée globale n’est présentée comme locale. Les requêtes hors marché local gardent leur contrat. Le GET de laboratoire reconnaît la capacité, refuse une capacité répétée ou inconnue et exige une mise à jour pour un ancien client sans pays. La sélection ne modifie jamais le profil, le plafond, le rôle ou les droits de candidature.

Le changement de sélection invalide les recommandations dans la composition courante. Une lecture de profil ou d’historique ne doit pas recommencer sur une simple sélection de pays. Les tickets de session restent exigés. La nouvelle requête de marché et sa réponse sont séparées de ces deux lectures.

## Superposition de laboratoire distincte

[Aller](lecture-stricte.patch) · [Retour](retrait-strict.patch) · [Empreintes SHA-256](lecture-stricte.json) · [Prototype antérieur](../lecture-v2/README.md)

Le prototype antérieur s’applique au serveur bcae0956. Son application brute sur le candidat 16 remplacerait du travail de contrôle de quota si on copiait le gestionnaire de fiche entier. Les deux différences jointes sont recalées sur la source cumulée, avec le contrôle de lot après consentement. La politique, le sélecteur Web et le GET strict de liste proviennent du delta privé antérieur. La fiche garde le POST du candidat et son import de contrôle du plafond. Les deux archives ne modifient ni le binaire Android, ni le schéma, ni une configuration de droits. Les empreintes du fichier de fiche diffèrent intentionnellement de celles du prototype sur production.

Les différences restent **hors du manifeste de fabrication**. La politique de laboratoire n’a aucune concession réelle. Déployer ce jeu vide retirerait les contenus soumis à autorisation. Le candidat brut ne peut pas servir d’alternative pour publier des lignes sans droits. La CI du prototype antérieur n'est pas une validation de cette nouvelle combinaison.

## Passage contrôlé

1. Construire dans un dossier éphémère la révision indiquée dans lecture-stricte.json via le script privé assemble.py. Comparer chaque entrée avant et vérifier l’absence de lib/joblyReadPolicy.ts. En copie sans compte ni secret, contrôler `git apply --check` avant l’application du fichier aller. Comparer toutes les entrées après.
2. Vérifier les décisions réelles du titulaire par réquisition et pays, leur expiration, la preuve d’ouverture, la limitation aux faits ou au texte autorisé, et l’action de retrait. Un lien seul ne permet ni affichage intégral, ni traitement IA, ni envoi natif. Garder les cartes af2 séparées. Bloquer la bascule sans justificatif exploitable.
3. En recette isolée, vérifier les consommateurs Web et mobiles avec et sans pays, les anciennes versions, choix et retour, profil modifié, retrait, 403/409, accès direct à la fiche et plafond de lot. Le code 15 ne sait pas présenter le choix obligatoire. Maintenir la compatibilité tant que l’ancien client a besoin d’un chemin utilisable. Le cadre d'autorisation du propriétaire doit couvrir le Web, les deux GET et la coordination du client. Les trois écritures et la photo restent des périmètres distincts.
4. Pour retirer la superposition dans cette copie, vérifier l’état après, utiliser le fichier de retour et vérifier toutes les empreintes initiales, dont le retrait du nouveau module. En production, toute révision différente requiert un nouveau rapprochement. Pas de remise à zéro du dépôt ni des comptes. Si une bascule est un jour autorisée, conserver la révision Vercel effectivement active juste avant l’opération et retirer uniquement les modifications autorisées en cas d’incompatibilité. Ne jamais rendre de nouveau visibles des droits expirés.

Aucun changement du worker, du planificateur, du quota ni des données. Aucune approbation de licence ou de signature implicite.
