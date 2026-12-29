# Finance 0.37 · Banc de restauration institutionnelle

[Compte rendu et limites](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/768a141760fa27527d1891c60868ce54fc8a860b/docs/apps/naxa-finance/recensement/ARCHIVE_INSTITUTION_037.md) · [Continuité](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/768a141760fa27527d1891c60868ce54fc8a860b/docs/apps/naxa-finance/CONTRE_AUDIT_ET_CONTINUITE_NAXA_FINANCE.md) · [Preuve Android DR1](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52623310992/job/162843062787).

## Provenance

- Candidat `c94975c6635e9acf0a21710aa8a8deea1cd052ab`, arbre applicatif `61bae94c6557fd20b14ba5879e1dafe098c6cc2e`, sans modification. Le banc utilise les sources de compilation debug. Il ne contient aucun profil de production.
- [Test Finance figé](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/5b55c19863a69504b38934c8d316b8cd06a4b207/kits/naxa-finance/recette-archive-037/FinanceInstitutionArchiveTest.kt) au commit `5b55c19863a69504b38934c8d316b8cd06a4b207`, objet `e7740132b496090b72321b9e0a5190bab9b332d0`.
- [Transport natif commun](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/blob/b1cff904cab4ac6fa6ce66cdf448784a311b481c/laboratoire/my-naxa/extensions-14/drive-saf/ArchiveTransfer.java) au commit `b1cff904cab4ac6fa6ce66cdf448784a311b481c`, objet `4bcf46bdd58382fe9ed89441b0c11c617237feae`. Le sélecteur SAF est exclu. La destination de recette est un fichier privé neuf du bac à sable, sans compte Google.
- Ces deux fichiers sont limités à `app/src/androidTest/java` et ne figurent dans aucun kit de diffusion. Le test utilise MockWebServer 4.12.0 sur boucle locale pour le contrôle de refus sans configuration. Les contrôles de rôles sont synthétiques.
- Workflow historique de preuve `31bf4969fad964e978d9c90968fdb3e8484cc4ed`, entrée de 184 fichiers et SHA-256 `4e1b2cb9efd4113e0bf452e6aa2ca4c017152cb1441a5d17c9a5cb45db0a40e8`. Aucun artefact d’installation à distribuer. La branche de recette est nettoyée.

La preuve couvre une restauration de contrôle sur le même appareil et le contrôle des refus. Elle ne confère aucun droit de transfert d’archives vers un Drive personnel et ne démontre pas une récupération distante en cas de perte de l’appareil.
