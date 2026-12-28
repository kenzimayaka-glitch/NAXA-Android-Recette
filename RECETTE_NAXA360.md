# NAXA 360 · Dossier pour le pilote Kiosko

**PRÊT POUR CRÉNEAU · code 14 non éprouvé sur le Honor, code 12 installé.** Ni workflow ni déclencheur ajouté. Le pilote central garde l’exclusivité de l’attribution et du lancement. Ne pas fusionner cette branche dans main.

## Fichier figé

- Source Android [d2dfd3ff](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/d2dfd3ff41a6415ab538288bc53043dab979c9ca), arbre 6fae3e4eb488692c4df4f705dae6126750e2bd1f.
- L’APK signé se trouve directement dans [payload](./payload/NAXA-360-0.9.5-14.apk). Aucun téléchargement public pendant la recette.
- Paquet cm.naxa.naxa360.nativeqa, activité cm.naxa.naxa360.MainActivity. Candidat 0.9.5, code 14, minSdk 26, cible 35. INTERNET et protection interne des récepteurs. Aucun débogage, sauvegarde ou trafic en clair.
- 9374681 octets. SHA-256 de l’APK 67e60f38eca1aa3ed82099e97ed1a1473c3a9ce6af782ed37eb6e25bf9f7d689. Certificat DER v2 et v3 a7a92a2de57224c395b611e82b073d040cec58d9ff96747e576935ac9697601e.
- [Signature officielle et vérification statique API 26](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52297190447). Les preuves sur émulateur ne valent pas recette physique.
- Prédécesseurs autorisés après vérification du fichier complet et du certificat historique unique
  - [0.9.4 code 13](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52291291008), 9374681 octets, SHA-256 bb79d4996f4b76b8e12d983f529b64e53f2452447ea7e43dc11654366d6dfe36.
  - [0.9.3 code 12](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52258096271), 9 063 273 octets, SHA-256 5bf3f8f98e2406b30488a415e125ebeb2cb06a0c7142615a168b278526ea13a0.
  - [0.9.2 code 11](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52254114933), 9 046 833 octets, SHA-256 a98eb52cbd47d316f0cf76ef779453f9cc7227fc64c0e2fabf8559067d349647.
  - [0.9.1 code 10](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52153244147), 9 030 449 octets, SHA-256 ac182611724091ba43f3158d69959d443ea26824443f993586687c2929bdc6d8.
  - [0.9.0 code 9](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52136426745/job/161217171848), même certificat, 9 014 065 octets, SHA-256 757d081e0dfc55bd5e69fa952d03417e63a69440364b3c37bc068ca29309ede9.

## Intégration réservée au pilote

Le [run Kiosko de référence](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/actions/runs/52235967421) confirme le banc Windows X64. Faire relire le script exact **Naxa360.ps1** et examiner le commit privé avant tout lancement. Son SHA-256 attendu est 03b4dedae73856d9deba1763d568fe5e558950dd3d3c8cfed53e61183d60a224. Le fichier est suivi sans conversion de fin de ligne.

1. Le pilote autorise une seule phase dans son verrou central. Exiger un intervalle exclusif libre, une approbation explicite, le dépôt privé kenzimayaka-glitch/NAXA-Android-Recette sur main, les quatre labels self-hosted, Windows, X64, android-physique et le groupe de concurrence android-physique sans annulation. Ne rien mettre en file avant le créneau. Pas de push automatique, d’entrée issue d’une PR, de dépôt ni de code public. Accès contents read seulement. Limiter le job à la fenêtre accordée.
2. Extraire le commit privé immuable transmis au pilote par SHA complet avec actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683 dans un répertoire dédié vierge, persist-credentials false, submodules false, lfs false, fetch-depth 1. Vérifier le SHA-256 du script avant appel. Supprimer uniquement la copie de travail de ce banc à la fin, y compris en cas d’échec. Aucun outil à installer.
3. Le contrôleur déjà autorisé transmet N360_CENTRAL_SLOT sous la forme NAXA360/<run_id>/<sha_du_workflow_central>/<phase> et N360_EXPIRES_UTC en secondes Unix, fenêtre résiduelle de 46 à 900 secondes. Ces valeurs non secrètes lient l’opération à l’exécution et ne confèrent aucun droit. Seul le pilote décide du créneau, le verrou externe est obligatoire. Pas de réexécution automatique. Si la politique Windows refuse PowerShell, arrêter sans la modifier.
4. Le pilote confirme la présence du seul Honor BND-L21 Android 8.0 API 26 en USB, déjà autorisé, déverrouillé par son détenteur, utilisateur principal, application fermée, sans session réelle ni saisie en cours. Ne lire ni contenu ni compte personnel. Lancer uniquement dans l’étape protégée depuis la racine de l’extraction avec powershell.exe -NoLogo -NoProfile -NonInteractive -File .\Naxa360.ps1 -Phase Install. La phase Observe, facultative, requiert une autorisation centrale distincte et une application déjà ouverte. Ne pas activer de journalisation détaillée.
5. Le mode Install vérifie le fichier avant ADB, la cible unique et le seul paquet 360. Il exige une absence explicite pour l’installation initiale. Pour les codes 9, 10, 11, 12 et 13, il relit deux fois le fichier installé et vérifie taille, empreinte exacte, DER et UID avant la seule tentative install -r --user 0. Pour un code 14 identique, il ne réinstalle rien. Toute ambiguïté, autre version, autre certificat, autre utilisateur ou autre appareil impose l’arrêt. Après lecture du base.apk installé et rapprochement de l’UID le cas échéant, il lance explicitement l’activité et contrôle la stabilité du processus pendant 12 secondes. Une erreur tardive exige une nouvelle inspection de l’état réel avant toute décision. Ne jamais désinstaller, vider, rétrograder ou forcer l’arrêt.
6. La phase Observe mesure un delta de 30 secondes des compteurs de rendu du seul paquet sans réinitialisation, pendant les gestes de l’opérateur. Un échantillon absent, incohérent ou sans trames ne prouve rien. Aucun seuil de performance inventé. Conserver le résultat opérateur séparément. Les commandes et sorties brutes ADB, numéro de série, PID, UID et détails métier ne sont jamais publiés. Aucun écran, dump UI, logcat ou capture. Respecter FLAG_SECURE.

## Feuille physique · tout est en attente

| ID | Geste sur Honor et résultat attendu | Preuve admise |
|---|---|---|
| H01 | Installation ou mise à jour contrôlée. Vérifier l’ouverture réelle sur EMUI, l’absence d’erreur et le maintien du processus. | PAYLOAD_OK, DEVICE_OK, PACKAGE_OK, LAUNCH_OK et observation sans capture. Un lancement seul ne prouve pas la lisibilité. |
| H02 | Sur le petit écran, ouvrir les conditions, parcourir le texte au doigt, revenir et ouvrir le clavier sur un champ vide. Vérifier les cibles, les insets, les actions visibles et le retour matériel ou système. Aucun accord juridique ni création de compte. | Verdict opérateur anonymisé, temps Android si disponible. |
| H03 | Seulement avec identité synthétique déjà habilitée, saisie locale confidentielle par l’opérateur et données isolées. Ouvrir le cockpit, aller de Terrain à Clients puis retrouver la fiche. Pour un client synthétique distinct, Contrats, Documents et retour au contrat. Vérifier lisibilité au toucher, défilement et absence de raccourci interne. | Rôle générique et observations, sans contenu. Sans mandat de test, laisser non exécuté. |
| H04 | Depuis un détail synthétique, passer au fond puis reprendre via le sélecteur de l’opérateur sans capturer ni lire d’autre tâche. Contrôler le masquage, la perception des délais et l’absence de détail d’un autre profil. Mesurer les trames pendant les gestes si Observe autorisé. | Durée, trames et saccades observées. Le PID stable ne valide pas le masquage. |
| H05 | Sur le réseau déjà en place, lecture seule du périmètre synthétique autorisé. Contrôler l’état de réponse, puis, uniquement si une coupure se produit naturellement, le brouillon local et la reprise sans doublon. Ne modifier aucune radio, aucun serveur ni enregistrement réel. | Disponibilité et reprise observées séparément. Aucune URL privée ni donnée de session. |
| H06 | Si TalkBack et la voix sont déjà disponibles et actifs, contrôler sur le haut-parleur autorisé le focus, l’annonce de sélection et le retour au clavier. Sinon laisser non exécuté. Ne modifier aucun réglage. | Verdict humain sur ordre, intelligibilité, contraste et confort tactile. |
| H07 | Vérifier l’absence de demande de permission injustifiée à l’entrée. Aucune permission GPS, caméra, micro ou contacts déclarée par ce fichier. Aucune acquisition de position ni pièce personnelle. Ne pas injecter de permission. Notifications uniquement si parcours local prévu, appareil déjà autorisé et consentement synthétique préalable, sans envoi externe. Sinon ne pas solliciter. | Préciser les fonctions non applicables ou non exercées. Aucun paiement, SMS, notification fournisseur, contact tiers ni signature contractuelle. |

### H08 · Reprise après correction de l’horloge

Lors du créneau seulement, laisser inchangées les horloges et le réseau. Avec un compte synthétique isolé déjà autorisé, contrôler la connexion, l’ouverture du carnet et la consultation métier selon le mandat. Contrôler la reprise après une veille naturelle. Au terme de la validité du reçu, vérifier que le retour au premier plan impose la reconnexion et que les écrans privés ne réapparaissent pas. Ne pas provoquer de dérive ni de redémarrage. Si ces conditions ne sont pas réunies, noter les cas non exécutés. Ne relever que la version, la catégorie du résultat, une durée et un éventuel écart arrondi sans donnée personnelle.

### H09 · Affichage et accès sur le Honor

Contrôler le logo adaptatif, les deux barres système, le clavier et la reprise en mode étroit. Vérifier le menu de langue et de thème, l’arabe RTL, la mémorisation après retour, puis restaurer les choix initiaux. Respecter les réglages système existants. Si TalkBack est déjà actif, vérifier le parcours, l’annonce du refus et la confidentialité. Avec un compte synthétique autorisé uniquement, vérifier le masquage, la conservation pendant la tentative et la correction après refus. Ne pas déclencher de courriel, ne pas saisir de secret via ADB, ne pas capturer le formulaire. Retourner des résultats agrégés uniquement.

Après retour du pilote seulement, inscrire dans la continuité le SHA de recette, le run et le job, le mode, les empreintes, le modèle et l’API, les observations H01 à H10, les écarts et les points non exécutés. Ne jamais déduire une validation physique du code de sortie seul.

### H10 · Accueil et migration 12 vers 14

Extraire le commit entier dans un répertoire dédié pour que le script et son sous-dossier payload soient voisins. Aucun téléchargement à effectuer depuis le téléphone. Vérifier sur Honor la photographie jusqu’aux barres réelles, les deux marques, les commandes d’affichage et TalkBack, le clavier et la conservation du champ au premier Retour. Aucun UUID ni accès hors ligne avant authentification. Vérifier la reprise des brouillons dans le seul espace habilité. Confirmer le choix de site uniquement avec une liste autorisée. Ne jamais envoyer le brouillon WhatsApp ni un message de récupération. Compte Auth exceptionnel et création par opérateur My NAXA à distinguer.

Le code 14 remplace le 13 pour la revue. Contrôler la langue des dialogues et le message de limite en octets avec des valeurs synthétiques non enregistrées. La remise d’un alias n360- et du code initial reste conditionnée à l’autorité My NAXA. Aucun essai de provisionnement sur ce téléphone.
