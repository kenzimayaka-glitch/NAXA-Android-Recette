# Jobly · contrôle local d’ouverture d’une notification

[Référence du pilote transversal](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/2ef63570e262854c6e7c2cf6b16086da6560c7fe/laboratoire/my-naxa/notifications-backup/pilotage-v2/) · [sources du banc Jobly](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/3abbf80a2812e1c9d8e8313bcb0bf4ac72a5d0fa/laboratoire/jobly/notifications-fid-v2-20261229/)

## Périmètre

Les deux fichiers Kotlin de ce dossier sont destinés à androidTest. Ils ne sont ni intégrés à la Release ni actifs sur un terminal client. L’attribution du rôle vient de la session, jamais du contenu reçu ou de la dernière préférence Talent/Recruteur. Le banc utilise le véritable objet de session Jobly et des identités synthétiques. La preuve concerne une décision locale, sans notification affichée, sans transport FCM, sans compte réel, sans accès Drive ni création de secret ou d’identité.

## Ce qui existe déjà

Jobly possède le consentement, la liaison à l’installation Firebase, les règles destinataire et rôle, la révocation et la boîte de notifications authentifiée. Reprendre ces chemins et les contrôles métier existants, notamment les droits au moment de consulter un rapprochement. Le mécanisme historique utilise une action générique et un identifiant de requête partagé. La rotation du compte doit invalider la notification antérieure, même si le système conserve encore l’intention.

## Adaptateur de laboratoire

- Une entrée doit avoir un identifiant d’événement valide. Le serveur de confiance doit autoriser l’utilisateur, le rôle, l’installation, la session, la génération et l’événement ensemble. Les comptes institutionnels incompatibles sont refusés. Le banc injecte cette décision. La lecture du GET de la boîte exige un résultat unique et non lu. Le droit est revérifié après cette lecture et lors de la consommation.
- L’avis utilise Jobly, l’icône du paquet, le canal jobly-account-notifications et un texte neutre. L’intention explicite vers JoblyDeskActivity est immuable et à usage unique. Son action est aléatoire et ne contient aucune URL, donnée de compte, clé de message ou FID. L’unique destination retournée est la boîte autorisée Desk.ALERTS. Elle n’accorde aucun droit métier et ne marque rien comme lu.
- L’action précédente est invalidée dès qu’une nouvelle la remplace. Le retrait d’autorisation, une génération, un compte, un rôle, une session ou une installation différents, le dépassement du délai monotone ou l’échec de lecture entraînent un refus. Une réouverture sans état local échoue. Une nouvelle connexion sur le même compte invalide aussi la session antérieure.
- Le banc n’admet qu’une action en attente et plafonne à 256 événements par instance. Un nouveau processus ne rétablit pas les avis en mémoire. La protection de rejeu interprocessus reste à assurer par le port serveur. Une clé précédente ne doit jamais être recopiée lors du renouvellement.

## Validation et limites

[52511589099](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52511589099) · 29 décembre · méthode handoff réussie sur API 26 et 35, même source de banc 3abbf80a et candidat b37b330b. Vérifications des rôles Talent et Recruteur sur deux sessions synthétiques, changement et reconnexion du même utilisateur, FID, autorisation, expiration, refus métier, mauvais projet, remplacement du jeton, notification déjà lue, perte du réseau, révocation pendant la lecture, permutation et rejeu. Le test vérifie également le nom, le canal, l’icône et deux intentions Android distinctes.

L’instrumentation construit les objets Android Notification et PendingIntent puis appelle la méthode de résolution locale. Elle n’appuie pas sur une notification système. La décision distante, le FID, les droits de notification, l’horloge et les données de la boîte sont des doublures. Une panne doit refuser l’ouverture et ne doit jamais déclencher un envoi.

## Avant activation

1. Raccorder, sans créer de rôle, un port de validation authentifié qui confirme l’installation active et le droit à l’événement auprès du serveur Jobly. Vérifier génération, révocation et unicité de consommation même après redémarrage. Ne pas placer la preuve dans la charge FCM. Ne pas utiliser une requête qui marque comme lu pour effectuer ce contrôle.
2. Associer le service, le canal et le lanceur Jobly au même adaptateur, à froid comme sur onNewIntent. Invalider les actions et retirer les avis locaux à la sortie ou permutation du compte. Vérifier les réglages système réels, les exigences de visibilité sur écran verrouillé et le rendu de l’icône de petite taille.
3. Laisser au pilote My NAXA la vérification du projet Firebase et des droits centraux. Requalifier le trajet système, les courses entre invalidation et ouverture et le processus détruit avant toute éventuelle livraison. Ni fournisseur ni clé de distribution utilisés ici. Aucune approbation de diffusion distante ne découle de ce banc.
