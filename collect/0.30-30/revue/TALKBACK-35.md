# Collect 0.30 · observation TalkBack sur API 35

Révision [f6ed55e4](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/commit/f6ed55e45e44d4845092cb9296234720b30a0f5f) et arbre `f4971d46875b01f6b70c2e7db68a6e5fa72a9301`. Les scénarios ciblent le changement de thème sur la connexion en français, anglais et arabe, puis les rôles agent et administrateur et le retrait d'un appareil sur un site fictif local. Ils ne rejouent pas la matrice des 181 repères.

## Protocole

Chaque exécution utilise un émulateur API 35 jetable, 480 × 1040 px à 160 dpi, avec texte porté à 200 %. Le runner vérifie la révision de l'application et l'arbre Git avant ajout des scénarios dans androidTest. Le code livré n'est pas instrumenté. Les profils de test sont produits sur la base locale, sans liaison à un service métier hébergé.

Le lecteur est compilé à partir de [Google TalkBack 16.2](https://github.com/google/talkback/tree/229212fdf5842191d0a93fc95d9ca1423b346866) à la révision `229212fdf5842191d0a93fc95d9ca1423b346866`. Le banc vérifie l'identité des fichiers de départ et le nom de version, cible l'ABI x86_64 et ajoute la visibilité du service de synthèse dans le manifeste de recette. Il contrôle la signature de compilation locale et le nom du paquet du lecteur. Il ne s'agit pas du binaire Play Store. Aucun changement de la logique de lecture ni génération directe de phrases par la sonde.

La sonde vérifie que le service TalkBack est activé et demande le focus par l'API d'accessibilité d'Android. Elle vérifie que le nœud détient le focus puis recherche une augmentation du compteur du terme attendu. Le service TextToSpeech local vérifie l'UID de l'appelant TalkBack et retourne du silence. Les observations gardent des codes prédéfinis, sans phrase libre, identifiant de compte, audio ou enregistrement des écrans. Les actions sont demandées sur les nœuds d'accessibilité. La sonde ne prouve ni les gestes physiques d'une personne, ni la qualité de prononciation, ni une écoute. La langue de l'interface n'établit pas la langue de la voix.

## Résultat

[Jobly 52462254432](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52462254432/job/162293699792) a validé quatre scénarios. Le service silencieux a reçu [les 12 motifs attendus](talkback-35.tsv) depuis TalkBack après attribution du focus. La sonde a exercé six activations par l'action d'accessibilité Android. Les motifs de correspondance ne constituent pas la transcription complète des phrases.

| Cas | Motifs transmis | Contrôle associé |
|---|---|---|
| Français | Mode sombre, Mode clair | Changement du thème, déplacement vers Langue, retour au thème |
| Anglais | Dark mode, Light mode | Même action et retour du focus |
| Arabe | الوضع الداكن، الوضع الفاتح | Même action et retour du focus dans l'interface arabe |
| Agent et administrateur | AGENT, ADMIN | Profils synthétiques distincts |
| Retrait en français | Retirer, Annuler, Confirmer le retrait, Accès retiré | Annulation vérifiée, deuxième demande confirmée, retrait effectif sur le banc |

L'accès de la session visée est conservé après annulation. Après confirmation, le serveur local renvoie HTTP 403. Après reconnexion fictive, l'enregistrement d'un autre appareil et la vérification d'accès renvoient également 403. Le contrôle d'accès de l'administrateur réussit et l'appareil ne figure plus dans sa liste.

### Première tentative et limites

Le [premier essai 52460723016](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52460723016/job/162288739412) a échoué. La réattribution directe du focus au même bouton n'a pas fourni de deuxième demande identifiable. La recherche du profil administrateur après le profil agent dans la même vue ne trouvait pas le nœud attendu. La seconde sonde passe par le sélecteur de langue puis revient au thème, recrée l'activité pour le profil administrateur et actualise l'arbre d'accessibilité. Elle conserve les vérifications du focus, des mots et des refus serveur. Aucun changement applicatif.

Le second libellé est prouvé **au retour du focus**. Une annonce spontanée immédiate après activation n'est pas établie. Les anciennes mentions « non mesurée » restent valables pour leurs campagnes sans lecteur. Le résultat ne s'étend pas aux 181 repères, aux autres rôles ou à toutes les langues de chaque profil. Les deux bancs ont été nettoyés et les capsules retirées. Aucun accès au téléphone, aucune communication métier externe ni signature de distribution.
