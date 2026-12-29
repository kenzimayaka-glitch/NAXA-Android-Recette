# Vigil 0.1.4 (5) · revue préalable du relais privé

**Décision · conserver le gestionnaire 410.** Autorisation propriétaire strictement conditionnelle, une remise privée au plus, quinze minutes au maximum. Aucune autorisation de bascule pour ce créneau. La lecture ne vaut pas validation du circuit déployé. Ni dépôt de binaire ni création de droits ou de réservation.

## Ce qui est vérifié

- FAMILLE-NAXA, projet `idupfjbkwjcavyisxteo`, seule fonction `vigil-private-return`, POST `/functions/v1/vigil-private-return`. Le connecteur de gestion a retourné la version 72 ACTIVE, vérification JWT active, sans import map, un fichier index.ts de 84 octets. Le contenu renvoie 410 avec Cache-Control no-store, sans branche d’ouverture. Aucun appel HTTP vers le point de remise.
- [Sauvegarde du gestionnaire fermé](fermeture72.json). Empreinte SHA-256 UTF-8 du fichier `92c947e8c1a828d255752346ab935b89531c81cd674f6301db36a6868af49769`, options `8a4487da3ef56ba955ae582775da422455b539ba1fc5b38ae4ca2c9a9f263392`, ensemble ordonné `e6aa20a488f74ef7ed97a6654fd1d19c2171c76cdc6d83607c0a776b2ab0a7f8`. L’empreinte de bundle annoncée par la plateforme est distincte, `0111cb7d04d3c849cfef04e06eed40685fdc2d94f26bf144fb88dc937fac5e28`. Aucune prétention à reproduire le bundle distant depuis le fichier seul.
- Le stockage existant **vigil-release-private** est privé avec une limite de 49 000 000 octets et le MIME Android compatible. La seule référence code 4 constatée suit la forme `7434f200/52321057394-vigil-4.apk`. La lecture porte sur les métadonnées de livraison uniquement. Pas de téléchargement d’APK. Aucun accès aux objets média. La copie finale du code 4 est [documentée dans le bordereau historique](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/4e28d763ba4a3bf419031f2b91591c63ad8133c6/docs/naxa-security/release-preflight/VIGIL_ANDROID_DISTRIBUTION_0.1.3_4.json) et ne doit jamais être remplacée.
- [Contrôles de portée](admission.json). Sur storage.objects, RLS actif et index unique sur le couple bucket et nom pour les objets courants. Les neuf règles permissives examinées pour public, anon et authenticated requièrent des identifiants de bucket différents. Aucune ne vise cet espace. Les privilèges SQL de lecture, insertion et suppression du rôle de service existent. Ils ne prouvent pas que la fonction possède ou doit recevoir ces privilèges. Aucun essai d’écriture ou de lecture d’objet effectué.
- Les vérifications de catalogue sur les noms de relations, routines et colonnes de livraison n’ont pas identifié de réservation durable existante attribuable à ce flux. Un index d’unicité du nom ne lie pas sujet, audience et tentative de job. Il ne gère ni confirmation, ni péremption, ni quarantaine de rejeu après suppression. Ne pas utiliser le stockage comme substitut implicite à une réservation.

## Destination du code 5 et conditions bloquantes

Le chemin compatible avec la convention observée serait `vigil-release-private/4e28d763/{verified_run_id}-vigil-5.apk`. Aucun objet trouvé sous ce préfixe ni sous un nom identifiant la nouvelle version. Aucun chemin arbitraire choisi par le client. La valeur du run ne peut être connue avant attribution. Il s’agit d’un **gabarit sans objet créé**, pas d’une destination admise. Aucun identifiant de nouveau brouillon non publié identifié dans les preuves. Les accès de ce fil ne permettent pas d’énumérer directement les brouillons privés GitHub. L’actif 959228955 et son brouillon 501061728 sont réservés au code 4.

Le [workflow historique](https://github.com/kenzimayaka-glitch/NAXA/blob/6477569e3ad75ed25942ea85fe6b2a6ebfa181b1/.github/workflows/audrey-famille-vigil-by-naxa-prod1.yml#L725-L767) est identifié par le blob `cb095921f1db9e7365ca4355734a611d438619bb`. Le bearer de projet ne suffit pas à authentifier le job. Les permissions déclarées sont contents:read et actions:read. Aucune autorisation id-token:write déclarée. L’habilitation temporaire du code 4 ne doit pas être reprise. Ne pas demander ni émettre de nouveau justificatif pendant cette revue.

Avant toute attribution, obtenir du pilote le dernier gestionnaire ouvert approuvé et le contrat de sa réservation atomique. Le connecteur a renvoyé uniquement la version courante sans sélection de version antérieure. Le chemin habituel du gestionnaire est absent des références Audrey, Jobly et du kit privé consultées. Les recherches sur les fichiers enregistrés n’ont pas livré de source identifiable. Une recherche additionnelle dans les messages de commit Audrey a reçu HTTP 422 (GitHub, « User flagged as spammy »). Aucun nouvel essai de cette opération. La version 71 ne peut donc pas être désignée comme gestionnaire ouvert sur simple déduction.

Le contrôle à fournir doit lier une identité de job vérifiée indépendamment, son émetteur et son audience au dépôt Jobly exact, au workflow approuvé, à la tentative, au code 5, au paquet, à la révision `4e28d763ba4a3bf419031f2b91591c63ad8133c6`, à l’empreinte du manifeste, au certificat historique, à la somme et la longueur du futur APK signé, à la destination privée et à une réservation durable consommable une seule fois. Les champs non établis restent nuls dans le bordereau. L’empreinte du témoin non signé ne peut pas servir dans cette liaison.

**Décision requise si les composants ne préexistent pas.** Faire désigner un mécanisme d’identité et une réservation atomique déjà homologués, ainsi que la destination finale privée distincte. Si l’un manque, obtenir un accord séparé et ciblé pour le changement effectivement nécessaire (identité de job ou permission, réservation persistante, destination ou nouveau brouillon). Ne jamais étendre la portée de l’accord à une nouvelle table, un secret, une permission OIDC ou un autre service. Aucun besoin d’un nouveau bucket identifié.

## Comparaison locale et retour

[Épreuve de laboratoire existante](../lab-410-4e28d763/README.md) · [33/33](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52500189376) sur SQLite et stockage jetable. Aucun rejeu. Cette épreuve ne prouve aucune réservation ni passerelle réelle.

Le diff ci-dessous est un **schéma de revue non déployable**. L’adaptateur abstrait n’est volontairement pas fourni en l’absence du gestionnaire antérieur et des garanties de réservation. Aucun changement du projet, de JWT, du chemin, des permissions ou des autres fonctions. Une comparaison locale des octets a reconstruit le schéma et la source fermée depuis un delta bidirectionnel en mémoire. SHA-256 de la proposition textuelle `46d3556178e784ec70abaac832939d8046c785565693427f0772a47c0e852d7b`. Retour au fichier initial `92c947e8c1a828d255752346ab935b89531c81cd674f6301db36a6868af49769`, identique. Aucune exécution distante ni simulation d’identité de production.

```diff
--- closed-72/index.ts
+++ REVIEW_ONLY/index.ts
@@ -1 +1,11 @@
-Deno.serve(()=>new Response(null,{status:410,headers:{"cache-control":"no-store"}}))
+// NON-DEPLOYABLE REVIEW TEMPLATE. No runtime, credentials or storage adapter.
+const closed = () => new Response(null,{status:410,headers:{"cache-control":"no-store"}});
+Deno.serve(async request => {
+  if (!admittedWindow?.isOpen()) return closed();
+  // Grant verified independently of gateway. Identity and job are authority-derived.
+  const grant = await admittedWindow.verifyBoundJob(request);
+  if (!grant) return new Response(null,{status:403});
+  // Fixed destination, byte bound, digest, certificate, atomically reserved scope.
+  // Commit only after private read-back and second expiry/closure check.
+  return admittedWindow.acceptOnceOrQuarantine(request,grant);
+});
```

Au futur créneau expressément libéré, après admission UI et du canal, revérifier le numéro, le contenu et les options. Toute divergence impose un arrêt. Fixer T0 en UTC côté serveur, borne de fin exclusive au plus tard T0 + 900 s, coupe-circuit indépendant de la durée du job. Recontrôler la fermeture et l’expiration avant confirmation. Refuser une seconde demande même simultanée, imposer la création sans écrasement, relire les octets et vérifier l’empreinte avant confirmation. Au premier incident ou résultat ambigu, bloquer la réservation et ne rien réémettre. Fermer dès la première confirmation.

Restaurer le fichier sauvegardé et les options sans modification d’une autre fonction. Relire le contenu et recalculer les empreintes, vérifier JWT, absence d’import map et réponse 410 après authentification autorisée de passerelle sans dépôt. Ne pas prendre une réponse 401 pour la fermeture du gestionnaire. La plateforme peut créer un numéro de révision différent. Toute impossibilité de garantir une fermeture automatique et ce retour avant l’ouverture interdit la bascule.
