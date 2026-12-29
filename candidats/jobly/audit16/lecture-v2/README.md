# Jobly · choix d’un marché et droits de présentation

## Décision proposée

**Autoriser une livraison coordonnée du sélecteur sur Android et le Web avec les deux lectures GET protégées, en excluant les contenus sans autorisation documentée.** Cette décision remplace la proposition de publier le seul GET de liste. Elle n’autorise ni achat ni nouvelle collecte. Le code 15 ne dispose d’aucune action de choix transitoire. Il faut maintenir le serveur actuel jusqu’à ce que les clients concernés aient un parcours de sélection compatible et vérifier les droits du catalogue avant d’activer la nouvelle réponse. Aucune publication ici.

## Ce que le banc a établi

[Preuves](preuves.json) · [Programme de comparaison](compat.mjs) · [Décisions par source](sources.md) · [Contrôle précédent](../lecture-release/controle-bascule/README.md).

- Le domaine Vercel a été relu au début et à la fin. Dernier constat à 2026-12-29 11:59:13 UTC, déploiement `dpl_HKpSLy5vZ3Y13tyG5s6r595RMS8K`, READY sur [bcae0956](https://github.com/kenzimayaka-glitch/Jobly/tree/bcae09566a22b1ff059bb1913c1cae5d20bafc8e). Les révisions du candidat Android code 16 et des contrats restent figées sur [b37b330b](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/b37b330bc6458861cf7101b0aa0ba45dc07ad496/candidats/jobly). Le code 15 officiel est conservé.
- [52515473194](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52515473194) a réussi sur la base Vercel exacte. Le banc applique les différences en copie de travail isolée, vérifie les cinq empreintes de résultat, charge les gestionnaires GET et les fonctions du sélecteur Web et vérifie les deux retraits. Le contrôle de l’état Git final exige zéro différence. Les empreintes de la route de fiche couvrent le fichier entier. Son gestionnaire POST est inchangé à l’octet près.
- 48 assertions sur le protocole, 40 sur les droits, 26 sur les pages et 28 sur la fiche hybride, soit **142 assertions comptées**. Le premier essai [52515264298](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52515264298) s’est arrêté sur un identifiant JavaScript déclaré deux fois dans le banc. La correction a enlevé la variable inutilisée. Les deux retraits ont réussi, les deux workflows temporaires ont été retirés.
- Les données, sessions, décisions de licence positives, services de base, quotas et calculs de score sont synthétiques. Le banc a exécuté les fonctions TypeScript de requête et de validation du Web et contrôlé les marqueurs Kotlin du client. Aucun rendu Web, build Next, build Android ou scénario utilisateur physique pour ce delta. Les preuves de la précédente version du composant restent distinctes. Aucun appel de collecte ni transaction de candidature.

## Contrat de bascule

| Requête | Réponse du prototype | Condition de mise en service |
|---|---|---|
| Code 15 ou Web existant, pays reconnu | Contrat de liste conservé sans paramètre obligatoire. Identifiants et ordre identiques sur le même jeu entièrement autorisé. | Vérifier le catalogue réellement autorisé. Une restriction de droits peut retirer des lignes. |
| Ancien client, pays inconnu | HTTP 409 MARKET_CLIENT_UPGRADE, sans annonces et sans faux compteur zéro. | **Incompatible en l’état.** Ne jamais activer ce refus tant qu’un client sans choix a besoin de l’accès. Cette réponse est une protection expérimentale. |
| Client capable, pays inconnu | marketProtocol=local-v2, HTTP 200 LOCAL_COUNTRY_REQUIRED et choix parmi 54 pays. | Aucune valeur par défaut. Un choix ne change ni profil, ni alerte, ni abonnement. |
| Marché explicite | localCountry=CM avec version explicite, appliqué avant pagination. 24 entrées synthétiques réparties 20 puis 4 sans doublon. | Le rôle reste celui du serveur. Pays incompatible avec profil reconnu refusé, aucun partenaire af2 ajouté par le choix transitoire. |
| Serveur antérieur ou page d’un autre marché | Contrôle de version et de cohérence du pays sur toutes les pages. | Le client capable ne doit ni présenter une liste mondiale comme locale ni mélanger les réponses. |
| Profil CM reconnu et cartes af2 | Les cartes restent distinctes du total Jobly. Le renvoi et la limite de 300 caractères sont préservés. | Contrôler séparément la politique des fournisseurs et les retraits. |

Un ancien appel sans pays et sans capacité ne contient pas d’information permettant de choisir entre deux marchés. Ni IP, ni langue, ni numéro, ni popularité du marché, ni simple présence d’une offre ne constituent un choix. La réponse 409 ne répare pas le code 15. Le résultat justifie la coordination. Pour les clients conservés, ne pas autoriser de bascule tant qu’un pays explicite valide ou une version mise à jour ne rend pas la consultation possible.

## Présentation minimale

Le prototype de [politique](joblyReadPolicy.ts) dissocie trois cas. Les offres propres des recruteurs suivent les droits existants. Une diffusion externe intégrale exige une preuve FULL valide pour la combinaison d’un identifiant, d’une source, d’un pays et d’une URL exacte. Le contrôle intervient avant classement et décompte et à nouveau dans la fiche. Une fiche non permise n’est pas récupérable par simple accès direct à son identifiant. Les offres des recruteurs et le traitement des candidatures n’accordent aucun nouveau droit.

Une autorisation FACTS seule ouvre un compartiment séparé, en mémoire, sans description, logo, score, contact, bouton de candidature ou transmission aux outils IA. Le rendu minimal comporte intitulé, employeur, lieu, catégorie géographique, date source et échéance seulement si connues, date de contrôle, attribution et lien original intact. L’action est OPEN_SOURCE. Un marché distant doit être explicitement ouvert au pays. L’expiration effective prend la première borne parmi durée de cache, droit d’usage, contrôle d’ouverture et échéance connue. Le retrait rend la fiche inaccessible, même avant la prochaine purge. Le cache rejette les doublons URL du même marché et se vide lors d’un recul d’horloge. Il ne constitue pas un registre mensuel de réquisitions.

**La table de permissions est vide hors tests. Sa publication brute masquerait les annonces issues de la découverte dans tous les pays.** Ne pas déployer ces différences telles quelles. Avant la bascule il faut alimenter les seules décisions vérifiées, garantir le contrôle des URL par le registre de confiance, borner la conservation et rapprocher les volumes par pays. L’index FACTS n’est relié à aucun flux. Pour les onze CM, aucun lien d’annonce ou extrait ne sort de cette passe.

## Fichiers et retour arrière

1. [lecture.patch](lecture.patch) s’applique à la base Vercel contrôlée, en laboratoire seulement. Il inclut GET liste, GET fiche, le sélecteur Web et le module de permissions. [retrait.patch](retrait.patch) restaure la base. [desk.patch](desk.patch) s’applique séparément au Desk.kt du cumul b37b330b. Il se retire avec git apply --reverse. Ne pas l’appliquer au binaire signé ni au Desk.kt public d’une autre révision.
2. Pour rejouer uniquement sur changement, contrôler les empreintes, appliquer les deux différences dans un espace jetable et conserver une copie de la route GET initiale. Avec Node 24.22.3 depuis la racine, passer au programme compat.mjs le chemin absolu de cette copie comme unique argument. Ne jamais fournir de variables ou clés de production. Annuler les deux différences, vérifier les empreintes et l’état Git.
3. Avant toute livraison, compléter l’examen des droits, compiler les deux clients et le serveur, éprouver le sélecteur, les changements d’utilisateur, les erreurs, le retour et la pagination sur un environnement isolé. Vérifier la liste des autres consommateurs du GET, notamment les tableaux de bord. Les versions de transition doivent pouvoir négocier la capacité avec le serveur avant son activation. Prévoir un déploiement progressif qui laisse ces fonctions désactivées jusqu’à la disponibilité des deux côtés. Le prototype montre l’état final strict et ne fournit pas ce commutateur de production.
4. En cas d’écart, maintenir la production actuelle ou suspendre l’activation du contrat avant le retrait coordonné des clients Web et des routes. Un client déjà installé ne doit jamais être rétrogradé ou désinstallé. Une version Android corrective doit garder la clé historique et un code supérieur. Aucun changement de base ou de calendrier requis pour ces essais.
