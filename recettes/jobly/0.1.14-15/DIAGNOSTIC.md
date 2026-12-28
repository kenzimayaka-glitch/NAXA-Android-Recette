# Jobly 15 · Diagnostic d’authentification pour le pilote

La preuve physique du [code 13](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/9b039c581c7d1eba3de20a87422289c679fcc38e/recettes/jobly/RECETTE_PHYSIQUE_013_20261228.md) couvre installation, UID, démarrage et reprises. Cette preuve ne qualifiait pas une session. À 18 h 11, le propriétaire a confirmé séparément une connexion réelle par adresse mail et mot de passe sur le code 13 installé, sans valider Google. Le code 15 reste à éprouver par le pilote. Aucun essai sur le téléphone dans cette passe.

## Retour Google

Observation de production en lecture seule du 28 décembre 2026 vers 16 h 05 UTC, sur la fenêtre glissante de 24 heures. Agrégats uniquement. Trois requêtes Google /authorize sur trois incluaient le retour mobile avec état, toutes avec réponse 302. Dans auth.flow_state, trois flux Google sur trois ont un referrer Web Jobly, aucun n’a le retour natif. Un seul code a été émis et son referrer est Web. Un callback 302 côté Auth, aucun échange réussi attesté côté Android. Ce résultat explique pourquoi une connexion peut revenir à la page Web. Il ne révèle pas la règle enregistrée dans la console. Il ne faut pas attribuer une ligne particulière à un utilisateur.

1. Dans [URL Configuration de JOBLY-PROD](https://supabase.com/dashboard/project/mpoyaegtwtmhookdzqdy/auth/url-configuration), vérifier Redirect URLs. Autoriser uniquement le chemin mobile avec l’état dynamique `com.jobly.android://oauth/callback?state=*` s’il manque. La valeur générée est un nonce base64url de 43 caractères. Aucun joker de domaine ou de chemin et aucun changement de Site URL. Le client compare l’état exact à usage unique et exige le vérificateur PKCE S256.
2. Dans [Google sur Supabase](https://supabase.com/dashboard/project/mpoyaegtwtmhookdzqdy/auth/providers), conserver le fournisseur et le client existants. Dans [Google Auth Platform](https://console.cloud.google.com/auth/clients), confirmer que le client correspondant accepte `https://mpoyaegtwtmhookdzqdy.supabase.co/auth/v1/callback`. Le [contrôle de départ](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52313942011) a reçu le 302 vers Google avec cette adresse. Le premier saut et un retour Auth réel sont observés. La console et le dernier saut jusqu’à l’application ne sont pas vérifiés. Aucun consentement simulé ne vaut connexion réelle.
3. Avec le compte autorisé et le pilote, vérifier ensuite qu’un nouveau flux enregistre le retour mobile et atteint une session, puis qu’un abandon revient à la saisie. Ne jamais relever le code, le state, l’adresse complète ou un jeton. La reprise de l’activité et la réception de l’intention sont deux événements différents. La correction Android diffère de 1,1 s uniquement la décision d’annulation sans callback. Elle ne change ni durée d’autorisation ni droits.

[Redirections Supabase](https://supabase.com/docs/guides/auth/redirect-urls) · [Liens mobiles](https://supabase.com/docs/guides/auth/native-mobile-deep-linking)

## Connexion par mot de passe

Au relevé suivant vers 16 h 08 UTC, cinq tentatives password en 24 heures ont donné HTTP 400 côté Auth et les cinq rejets de jeton agrégés portent invalid_credentials. Le compte contrôlé par le pilote est actif et lié. L’agrégat ne prouve ni la provenance ni le contenu d’une tentative. Aucun secret ni aucune identité n’a été consulté ici. Aucun compte modifié. Ne pas multiplier les essais.

Le banc a suivi les routes android-login et /me avec fournisseurs et stockage synthétiques. Avant /me, un refus fournisseur donne le 401 générique. Après un premier succès, un jeton refusé ou une limite d’appareils donne aussi un 401. Un échec de l’enregistrement de session donne un 500. Le client refuse par 403 un rôle incompatible dans un accès restreint. Le choix visuel de profil n’accorde aucun droit. Aucun changement indiqué du contrôle serveur. En cas de nouvelle difficulté sur une tentative autorisée, corréler uniquement l’instant et les statuts des deux routes, sans saisir de secret dans un journal.

## Reprise, déconnexion et nouvel essai

Constat sur le code 13 déclaré par le pilote le 28 décembre 2026, en heure locale. Connexion à 18 h 11, sortie imprévue et refus signalés à 18 h 15, nouvelle connexion Talent confirmée à 18 h 17. Sur la fenêtre agrégée de production de 17 h 07 à 17 h 17 UTC, on observe une réponse de mot de passe 200 à 17 h 10, une déconnexion 204 à 17 h 13, des refus invalid_credentials 400 et un succès 200 à 17 h 16. Ces agrégats ne permettent pas de les attribuer à une personne ni d’identifier le geste à l’origine de la sortie. Ni saisie exacte, ni gestionnaire de mots de passe du téléphone observés.

[CI 52346237719](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52346237719) vérifie les deux rôles et deux séquences de reconnexion sur banc. Pour le prochain essai physique, distinguer le geste effectué, l’heure, l’écran de départ, le mode de saisie, le choix de persistance et le libellé public. Ne recueillir aucune valeur saisie. En cas de récidive sur une connexion autorisée, corréler les décisions de fermeture de session et les réponses login, me et refresh. Ne pas réinitialiser le compte.

## J’IA · J-021

Au sommet de l’accueil Talent sur téléphone, le troisième onglet est entre Emplois et Candidatures (Suivi en largeur réduite). Autre accès dans la présentation, « Parler à J’IA ». La barre se masque à la descente et revient en remontant de 24 dp ou aux extrémités, hors mode sans mouvement. Les deux accès ouvrent le conseiller et l’historique. Ce parcours ne contient aucun choix d’apparence. Le portrait de bienvenue historique reste distinct de J’IA Ultra. Le fichier de publication Ultra est bloqué, sans modèle approuvé. Ne pas demander au propriétaire de retrouver un personnage absent de cette vue. [Essais J-021](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52349281256).

Kit inactif à épingler sur `2239d5cb85f8c071e4169f11f323a64f85b01c58`. Cette note ne change aucun octet du kit ni ses autorisations.
