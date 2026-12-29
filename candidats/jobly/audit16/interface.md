# Confrontation au prompt Talent et Recruteur

Le [registre](routes.tsv) croise les 117 identifiants, chemins et rôles du [prompt](../../../docs/design/JOBLY-PROMPT-MAITRE-IMMERSIVE-360-20261210.md) avec les déclarations Kotlin du candidat. Chaque ligne indique le composant repéré et conserve le contrôle de détail antérieur. Les chemins Kotlin sont relatifs à `apps/android/app/src/main/java/com/jobly/android` dans l’arbre assemblé. Les lignes du prompt renvoient à sa version cumulative M2.

- 86 chemins se retrouvent dans l’énumération Desk. Les 31 autres correspondent à des actions, détails, étapes imbriquées ou entrées par lien. Le registre indique les correspondances partielles, en particulier J-060 où changer d’espace requiert une sortie de session. Un composant retrouvé dans une activité ne suffit pas à établir la parité intégrale ni la résolution de toutes les URL Web.
- 31 entrées Talent et 13 Recruteur au total. Les 38 routes de ces deux rôles directement déclarées figurent bien dans leur liste d’accès côté client. Les six autres passent par les composants de leur parent. Le serveur conserve la décision d’accès. Les 73 autres entrées comprennent notamment 18 partagées, 22 publiques ou par jeton et 17 administratives.
- Les cinq onglets demandés sont maintenus. Talent ouvre Accueil, Offres, J’IA, Candidatures et Carrière. Recruteur ouvre Accueil, Offres, Talents, Dossiers et ATS. Les contrôles dans Desk.allowed et le filtre sur le rôle priment sur les préférences locales. J’IA Recruteur a son propre accès depuis l’accueil. Son histoire et son périmètre diffèrent de ceux de l’onglet Talent.
- Les règles d’authentification et la transition des formulaires sont inchangées par rapport à M2. Hors de ce périmètre, la variante publique doit démarrer sur JoblyDeskActivity, jamais sur l’activité historique du manifeste principal.

## Portrait, gestes et accessibilité

J-057 utilise DirectTalent, NativeTalentHomeScreen et TalentHomeArt. Le portrait est lié au propriétaire et au ticket de la session au retour du décodage. La photo privée passe par un chemin signé du bon propriétaire. Le code tente un masque exploitable, sinon privilégie la photo source sans contour artificiel. Le panneau J-116 et les contrôles de confidentialité restent inchangés. L’opacité du masque ne sert plus à remplir le visage de couleur lors de la révélation. Une couche hors écran retranche l’intérieur du sujet. Le plan translucide demeure derrière la silhouette. Le déplacement est borné à 10 % du défilement puis à 32 dp, avant application des facteurs par plan. Les phases existantes sur 950 ms, l’ancrage en bas à droite et la position du menu Talent sont conservés. Le système, l’exploration tactile et la préférence interne peuvent chacun neutraliser le mouvement.

La mire de test est une forme alpha synthétique. Elle ne valide ni les cheveux ni une segmentation sur photo personnelle. L’aspect avec photo consentie, les variations chargement/absence/échec, le coût du masque en mémoire et les retours en grande police restent à mesurer. Le consentement d’une personne ne se déduit jamais de l’accès technique à sa photo.

WorkspaceNavigation inverse le déplacement en RTL pour l’entrée, la sortie et le retour prédictif. La désactivation rend le contenu immédiatement. La pile de routes et les droits restent identiques. Le détail d’une offre reste un état interne de la liste. L’animation de navigation générale ne prouve donc pas un raccord de géométrie entre carte et fiche. L’interruption du geste système, TalkBack réel, le changement de largeur, les thèmes et la comparaison de fluidité restent des observations séparées.

## Dix interactions

| Référence | Résultat de la revue |
| --- | --- |
| LiquidHeart | Le favori d’OfferActions est une préférence locale de session. Un tracé progressif dépend de son état réel. L’action et l’état sélectionné restent portés par une seule puce. Aucun envoi. |
| SquashToggle | Retour de pression dans TalentResultRow. La réponse élastique d’un interrupteur n’est pas démontrée par ce seul composant. |
| SegmentedControl | Sélections présentes dans l’entrée et la liste des favoris. Pas de modification des formulaires validés. |
| ExpandingSearchBar | Recherche par référence ajoutée aux archives. Animation d’expansion non démontrée. |
| OriginMenu | Menu Talent contextuel ancré. Origine exacte de l’animation à comparer en vidéo. |
| SkeletonReveal | AlphaSkeletonCard fournit une transition sur état chargé. Tous les écrans d’attente ne sont pas couverts. |
| MorphingButton | Confirmation métier distincte de l’attente. Transformation animée après persistance non démontrée. |
| HoldToConfirm | ConfirmAction fournit une confirmation explicite et annulable. Maintien physique non attesté. |
| MagneticButton | À évaluer avec pointeur uniquement, aucun déplacement imposé au toucher. |
| VelocityTiltSlider | Aucun curseur métier à vélocité identifié sur les surfaces corrigées. Aucun curseur artificiel ajouté. |

## Dix-huit motifs de données

| Motif | Correspondance ou réserve |
| --- | --- |
| 01 Compteur | TalentCount conserve la dernière valeur connue dans son unité. Vérifier les chiffres tabulaires. |
| 02 Jauge linéaire | AlphaMetricProgress et DeskMatchGauge, sans confondre absence et zéro. |
| 03 Arc | TalentMatchArc part du haut pour un score numérique borné. |
| 04 Demi-cercle | Seuil métier et rendu non établis. |
| 05 Jauge verticale | Aucune onde amortie démontrée. |
| 06 Segments | Ne pas convertir les étapes du dossier en pourcentage. |
| 07 Courbe | Aucune série continue probante dans les données de cette passe. |
| 08 Sparkline | Variation non calculée sans historique comparable. |
| 09 Barres | MeasureStrip et TalentMetricBar. Comparabilité des unités à vérifier selon la page. |
| 10 Barres empilées | Aucune répartition cumulée inventée. |
| 11 Secteurs | Ne pas compter l’anneau comme un disque sectoriel. |
| 12 Anneau | ContractBreakdown permet la sélection d’une catégorie sur une distribution disponible. |
| 13 Calendrier | Aucun calendrier de densité établi. |
| 14 Étapes | Confirmation effective à exiger avant progression. Animation du rail non démontrée. |
| 15 Chronologie | TalentApplicationTrail reprend les dates présentes. Ne pas inférer l’auteur d’une consultation. |
| 16 Attente et conflit | Échec, attente, actualisation et confirmation sont distincts. Une réponse 409 exige une relecture. |
| 17 Carte | TripGps relève du périmètre mobilité. Aucune consultation de géolocalisation. |
| 18 Marqueurs | Absence de relevés autorisés dans ce contrôle. Aucune interpolation ou arrivée inférée. |

Les correspondances statiques ne valent pas une recette filmée des 24 références. Seuls les résultats reliés aux traces d’instrumentation et aux PNG peuvent être cités comme observations à l’écran.
