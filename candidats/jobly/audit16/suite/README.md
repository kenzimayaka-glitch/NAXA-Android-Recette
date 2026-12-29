# Candidat Jobly 16 · contrôles complémentaires du 29 décembre 2026

Le [contrôle natif 52488361302](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52488361302) a réussi sur deux appareils virtuels. Trois nouvelles méthodes instrumentées sur chaque API, six exécutions réussies. Les quatorze contrôles Android ciblés et les douze cas serveur précédents ne sont pas rejoués. La [matrice des 117 destinations](../routes.tsv) demeure un audit de correspondance. Une ligne de la matrice peut nécessiter de nombreuses variantes.

Le [banc 72a77945](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/72a77945f91030fe00a41c5e2a5d0fae64d7f28f/candidats/jobly) ajoute seulement Variants16Test.kt au manifeste de [c1b7a650](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/c1b7a6508a7dcc9f35d6fb9bcc1175aa06793d8d/candidats/jobly). Les 33 empreintes antérieures concordent. La version de travail demeure 0.1.15, code 16. Aucun nouvel APK de diffusion. Le [script de contrôle isolé du connecteur](jobicy.py) ne fait pas partie de l’application.

## Échantillon et fiche

[Compte rendu de la lecture unique, droits, limites et propositions locales](cameroun.md). La requête Jobicy a effectivement abouti. Aucun résultat n’a donné de preuve d’éligibilité explicite CM. Aucune annonce réelle transférée au banc. Le test de fiche utilise un objet synthétique avec le nom du fournisseur et une URL de test. L’interface n’affirme aucune candidature interne. L’annulation est vérifiée en français, anglais et arabe. En arabe, la confirmation transmet la chaîne d’URL originale au gestionnaire intercepté en mémoire. La fermeture désactive la commande. Ces tests couvrent les règles de présentation et le contrat du lien. Ils ne démontrent ni import, ni navigation réelle chez le fournisseur, ni candidature.

## Lecture des preuves natives

| Contrôle dans les composants réels | Android 8 · API 26 | Android 15 · API 35 |
| --- | --- | --- |
| J-072 · fiche et renvoi attribué, FR clair | [PNG](source-26.png) | [PNG](source-35.png) |
| J-072 · bas de fiche après défilement, AR sombre à 200 % | [PNG](sourceRTL-26.png) | [PNG](sourceRTL-35.png) |
| J-057 · mire alpha de contrôle, EN clair | [PNG](bounds-26.png) | [PNG](bounds-35.png) |
| J-057 · mire alpha, AR sombre à 200 % | [PNG](boundsRTL-26.png) | [PNG](boundsRTL-35.png) |
| J-106 · J’IA Recruteur, AR sombre, taille nominale | [PNG](coachRTL-26.png) | [PNG](coachRTL-35.png) |

Les PNG proviennent de PixelCopy dans la seule fenêtre de démonstration après contrôle de l’absence de protection sur cette fenêtre. Les protections de l’activité de production restent intactes. Images originales de 1 080 × 2 160 pixels, relues après dépôt privé. [Empreintes](images-52488361302.json) et [mesures](mesures-52488361302.txt).

- **J-057 et J-116.** Réessai après erreur, chargement sans image résiduelle, présentation d’une mire transparente non personnelle, absence d’image. En anglais, le bord gauche de la couche de portrait est à 534 px, à droite du bord du bouton à 393 px sur API 35 et 390 px sur API 26. La mire mesure le placement et la profondeur sans fournir une photo. Le contrôle arabe vérifie aussi le libellé accessible du portrait. À 200 % en mouvement réduit puis à taille ordinaire avec mouvement, l’action d’exploration ouvre la destination /jobs et le répartiteur Retour ramène l’accueil. La pile utilise WorkspaceNavigation et le contenu d’arrivée est un marqueur de test. Il ne s’agit pas d’un chargement du catalogue.
- **J-106.** La scène 3D R2 reproduit le modèle privé de référence, sans création d’une nouvelle identité. L’empreinte du modèle de banc après préparation est `27de08815669a03de9af8502dc8daeaada8e7a09d6a907fbbd839e46815db6c1`. Dans un prélèvement de 96 × 96, les deux API donnent 5 151 pixels complètement transparents. Parmi ceux d’alpha supérieur à 128, 3 608 couleurs sur API 35 et 3 595 sur API 26. Pour 57 soumissions sur chaque API, le banc relève 7 horodatages de surface distincts sur API 35 et 6 sur API 26. Ces mesures ne donnent pas la cadence sur téléphone. Le test vérifie le nom accessible arabe, puis le champ à 200 %, l’arrêt du mouvement, le bouton désactivé à vide et le détachement de la vue au retour. Aucune question transmise. L’historique du rôle est vide et synthétique.
- **J-021.** Les deux fonds de la preuve Talent précédente restent acquis. Le contrôle du conseiller Recruteur ne vaut pas validation des autres incarnations, ni démonstration de la synchronisation vocale.

## Réserves

Restent distincts le contrôle photo sur un sujet autorisé, la validation sur appareil et avec un véritable lecteur TalkBack, la mesure de continuité du geste prédictif, la vérification visuelle des autres combinaisons d’états de la matrice, les droits de ressemblance, d’image et de voix, la fidélité du vestiaire, les performances sur téléphone et la synchronisation au son joué. Aucun droit média ou de candidature ne découle de la licence d’annonces. Le modèle n’est pas livré dans les variantes de distribution. Les coordonnées légales J-075 et les conditions de publication antérieures ne sont pas modifiées.

Le banc ne signe aucune variante commerciale et ne modifie ni la production, ni la collecte, ni les branches principales. Le workflow éphémère est retiré à la révision `6348797190c2cdaff45304074fdd2beca44917d0`. Les archives sont privées. Aucun compte réel, candidat, paiement, SMS ou envoi.


## Contrôle des barres système · J-057

Lors de la première capture sur API 35, le banc affichait directement le composant d’accueil sans les marges externes de DirectTalent. Les images mask et maskRTL de cette passe ne permettent donc pas de conclure sur la barre inférieure. Le [banc 52f2801f](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/52f2801fe088a132efc5e61018979eeca059dd5f/candidats/jobly) reprend la chaîne `safeDrawingPadding().imePadding().clipToBounds()` autour de NativeTalentHomeScreen. Cette correction concerne le banc uniquement. Les [deux essais supplémentaires](https://github.com/kenzimayaka-glitch/Jobly/actions/runs/52490682283) réussissent. Le tableau ci-dessus pointe vers ces nouvelles captures pour l’accueil.

Sur les deux écrans 1 080 × 2 160, en anglais clair et arabe sombre à 200 % pour la variante arabe, les cinq onglets se terminent à 2 004 px dans la fenêtre. Sur API 26 la coordonnée de 1 932 px est relative à une origine décalée de 72 px, sur API 35 elle est directement de 2 004 px. Le début de la barre système se situe à 2 016 px. Les 12 px libres ne valent que pour les configurations mesurées. En arabe agrandi le portrait passe sous les actions et le champ de recherche nécessite un défilement pour être lu entièrement.

[Mesures avec origine et hauteur de barre](mesures-52490682283.txt) · [Empreintes de la seconde passe](images-52490682283.json). Les deux PNG de l’API 26 reproduisent exactement les octets de la première passe. Au total 14 fichiers et 12 empreintes distinctes. Les APK de banc des deux exécutions sont différents et identifiés dans chaque relevé. Retrait du dernier workflow à la révision `c8089e0e44470a74216fb117c07c55b3adb11e3d`. Les preuves ne changent ni la Release précédente ni l’autorisation de diffusion.

## Ce que les 117 destinations permettent d’établir

[Registre de rapprochement](correspondances.tsv) entre [la matrice C50](https://github.com/kenzimayaka-glitch/Jobly/blob/2fe020b17c219b71614be083064020414c8f6d7b/docs/design/JOBLY-MATRICE-C50.tsv), le prompt et le [contrôle statique du code 16](../routes.tsv). Les 133 lignes correspondent aux 117 mêmes couples identifiant et destination, avec concordance du rôle du registre. Les six colonnes d’état contiennent 798 cellules renseignées. Certaines encodent une limite ou une non-applicabilité. Il ne s’agit pas de 798 essais.

Dans les colonnes de rendus C50 et de la campagne complémentaire, les 267 et 192 références de fichiers ont respectivement 103 et 170 valeurs SHA distinctes, soit 272 dans l’union. Sur ces dernières, 17 valeurs apparaissent sous plusieurs identifiants, concernant 75 destinations. Treize lignes n’ajoutent aucun fichier dans ces deux campagnes. Elles peuvent néanmoins renvoyer aux campagnes antérieures, dont les fichiers ne sont pas additionnés ici.

Ces nombres décrivent les empreintes consignées dans l’inventaire historique. Les anciennes images n’ont pas toutes été récupérées ou recalculées. Une empreinte partagée peut représenter un écran commun ou un même état d’attente. Elle ne prouve pas deux interactions différentes. Les rendus de la nouvelle passe ont, eux, été relus dans le stockage privé et comparés aux octets de sortie du banc.

