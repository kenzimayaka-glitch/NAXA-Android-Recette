# Continuité privée My NAXA · 29 décembre 2026 · 09 h 30 UTC

## Complément de qualification · transmission privée Android 12

**Périmètre.** Deux émulateurs Jetpack Compose sur Jobly, avec transports synthétiques et origine inerte. Aucune session professionnelle, émission hébergée ou action de messagerie. Pas de capture de fenêtre, de relevé de compte ou de contenu de presse-papiers dans les preuves. Tests de sémantique, sans déclaration d’écoute vocale. Les preuves antérieures restent distinctes.

**Provenance.** [Source produit](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/tree/b32804da324ce314d6b04d862ace1f2246c780aa/apps/android/my-naxa) · [test préparé](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/d52a281075adf29fe12e88b8db705b6ac2d153b0/preparations/my-naxa/0.3.8-12-signature/lab/HandoverDeltaTest.kt) · [banc dédié](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52490389829/job/162386778253) · [retrait après réception](https://github.com/kenzimayaka-glitch/NAXA/commit/07c8360cce8da7702d47683db9824a0f14c22be3).

Les 73 empreintes Git de l’inventaire du dossier d52a2810 correspondent à l’arbre du module 9c224cbb7cd54cba2bb70587e834d8428500e747. L’objet du scénario complémentaire est c0d4027c752f3eaff187f7c0f6e3655849ade0aa. Le dernier fichier du transfert est le lanceur d’instrumentation. Le runner a contrôlé les objets dans son espace temporaire avant compilation debug. Arbre Jobly de la branche de recette restauré à 36e026b0187519488d3cf44f4e8ef201c1d7438f. Aucun transfert de profil officiel ou de secret de production.

## Résultat de la nouvelle recette

**6/6 exécutions instrumentées réussies**, trois cas sur chacun des deux émulateurs. Les trois scénarios marqués en attente dans le [dossier historique d52a2810](../0.3.8-12-signature/README.md) sont désormais exécutés. Les 13 étapes du job sont réussies, nettoyage compris.

| Scénario, police à 200 % | API 26 | API 35 | Observation |
|---|---|---|---|
| Services, anglais, thème clair | Réussi | Réussi | L’œil annonce l’état sans le code dans le texte sémantique. Perte réelle de focus par dialogue sécurisé, retour masqué, fermeture de l’aperçu par annulation puis par interruption. Le nettoyage respecte un clip de remplacement du laboratoire. |
| Services, réponse de création perdue | Réussi | Réussi | Fermeture, réouverture dans la même session, même référence, une seule demande simulée. Relecture sans nouvelle création, récupération du code, copie ou partage. |
| 360, arabe RTL, thème sombre | Réussi | Réussi | Une création simulée avec exactement les deux sites du banc. Trois relectures au minimum, aperçu localisé avec identifiant et consignes sans code. Après interruption, disparition de l’aperçu et de la commande WhatsApp. |

Les deux exécutions utilisent le même couple d’APK, contrôlé par SHA-256.

- Application debug `a419362ed5c74c27e477e278721d338c2a61710f6a9cb09821730c7cdeba9e03`
- Instrumentation `344acabc65c491dc4055762a3ba8d5fcf89c3ecdc7c7f216fd80e3af71583bc0`

Le dialogue couvre le changement de focus dans la fenêtre protégée du banc. Aucun lancement de WhatsApp. Ni capture ni preuve d’audition physique ou de fonctionnement sur Honor. La reprise de demande ne couvre pas le redémarrage du processus. Les services hébergés et la consommation finale du code chez le client sont hors de ce banc.

**Décision.** Aucun défaut produit reproduit dans ce delta. Aucun changement des sources, du kit de signature, des segments ou de l’APK officiel. La version interne 11 reste distribuée. Le code 12 reste non signé et son contrôle de mise à niveau attend le créneau central. Le [registre privé précédent](../0.3.8-12-signature/CONTINUITE.md) conserve les conditions de publication et de raccordement.

## Accès Pages

La [documentation Wrangler](https://developers.cloudflare.com/workers/wrangler/commands/general/#use-wrangler-login-without-a-local-callback-server) prévoit une approbation sur appareil de cinq minutes maximum. Le poste Linux fourni est en lecture seule, sans Wrangler, sans secret-tool et sans bus de session D-Bus disponible. L’option persistante --use-keyring seule peut autoriser un repli en clair. Exiger CLOUDFLARE_AUTH_USE_KEYRING=true sur un poste compatible, vérifier les portées disponibles avant toute demande et arrêter si plus larges que le mandat. Aucune portée OAuth vérifiée localement, aucune authentification demandée, aucun code d’appareil généré ni autorisation à révoquer pour cette tentative. Aucun changement de Pages ou du dépôt privé de jetons. Contrôler impérativement protection et retour avant aperçu.
