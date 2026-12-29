# Quatre dossiers de revue · Aide au rapprochement

[Champs français, anglais et arabes](champs.tsv) · [Support vierge](revues-vierges.json) · [Source CaseCatalog](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/3bf6ac6bc239b16e3ea9bcac0d0145edb697b03c/apps/android/naxa-collect/app/src/main/java/CaseCatalog.kt) · [Mesure Android 35](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52489029693/job/162382203446)

Ce support privé décrit les champs de saisie dans l’ordre du client. Les valeurs sont vides et ne servent ni d’autorisation ni de modèle réglementaire. Ne pas déposer de pièces nominatives dans le dépôt, ni injecter le JSON dans l’application. L’établissement conserve ses dossiers dans son circuit habilité.

| Fiche | Ce que l’interface calcule ou vérifie | Ce que le responsable doit établir |
| --- | --- | --- |
| P001 | Référence, catégorie, périmètre, contrôle humain déclaré, ordre des trois dates et intervalle entre revue et échéance. Une journée unique reste licite. | Authenticité de la source, territoire, activités couvertes, restrictions et situation à la date de la revue. Aucun droit activé. |
| P030 | Disponibilité en XAF sur une même période, revenus moins charges et dettes, puis montant restant après l’échéance. Une valeur négative reste affichée avec son signe. | Justificatifs réels, périodicité, capacité, risques et décision motivée de l’analyste. Une fiche locale même enregistrée ne constitue ni décision ni décaissement. |
| P075 | Version déclarée, deux comptes distincts présents dans la liste, montants entiers et somme strictement positive identique des deux côtés. | Plan de comptes applicable, correspondance avec les pièces et la période, visa comptable distinct. Aucun enregistrement au grand livre réel. |
| P078 | Version déclarée, applicabilité confirmée, rubrique unique par montant, rapprochement du total et date d’arrêté. Une rubrique à zéro reste possible. | Canevas prudentiel réellement applicable et sa version, correspondances avec la balance, revue et validation humaine. Aucun dépôt. |

Le schéma métier reste celui de la 0.34. Les résultats traduits sont présentés après calcul canonique réussi. Le libellé affiché ne modifie ni identifiant, ni historique, ni document exporté. Le contrôle local « OUI » reste une déclaration. Les quatre dossiers n’introduisent aucun pouvoir de décision supplémentaire.

## Étendue exacte des mesures

- L’émulateur a ouvert les quatre dossiers dans CaseDesk depuis le registre, sur données synthétiques. Huit combinaisons mesurées à 200 %, anglais clair et arabe sombre en RTL. Le test vérifie notamment le premier libellé accessible, toutes les valeurs des champs, le résultat et l’empreinte dépliable. Les 26 correspondances de libellés figurent dans le tableau.
- Le même scénario a comparé les exports JSON et les valeurs relues avant et après changement de langue. Il couvre aussi l’expiration le jour même, une disponibilité négative, un total à 19 chiffres et une rubrique à zéro. Les attestations réelles restent hors banc.
- La révision testée est a5afd19574b4f99781e50c04ebfaa55d4f9ffe4a. La seule différence d’arbre Android avec 3bf6ac6bc239b16e3ea9bcac0d0145edb697b03c est FirstJoin.kt, le message terminal d’adhésion. Les 181 observations historiques restent attribuées à leurs révisions. Le test de sémantique ne vaut pas écoute de TalkBack ou validation de toutes les combinaisons linguistiques.
