# Finance · Qualification de reprise 0.38

[Continuité et empreintes par révision](https://github.com/audreymendomo23-netizen/FAMILLE-NAXA/blob/11781b071c618921eed5af731fd23c27278a4b92/docs/apps/naxa-finance/recensement/REPRISE_ANDROID_038.md).

| Recette | Source | Étapes de test propres au banc | Travail |
| --- | --- | --- | --- |
| SR1 | `019bf952156a4d3e5b477b3619c93c79bf3f4cf3` | [Cinq méthodes dans l’ordre de la recette](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/669aac653185aaf9e02918dcca1618ca8959809c/kits/naxa-finance/reprise-038/) | [10 exécutions sur deux API](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52631173184/job/162869641873) |
| SR2 | `eb91f3caed194289a8c15aea8c602126bdad9e2c` | [Scénario de sortie et de refus distant](https://github.com/kenzimayaka-glitch/NAXA-Android-Recette/tree/44b96b3f97264ccfa1eb95b77759abfee7205eaa/kits/naxa-finance/reprise-038/) | [2 exécutions sur deux API](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52632974540/job/162875700128) |

Les identifiants, jetons et réponses sont synthétiques. Le fichier runner.json appartient exclusivement aux ressources debug de la recette. Les tests sont sous androidTest. Ne pas les intégrer au profil de distribution. La continuité de stockage est volontaire entre les cinq étapes SR1 sur chaque émulateur. Un arrêt du processus est vérifié avant chaque étape. Les deux essais SR2 utilisent des installations vierges. Ce dossier ne remplace pas le kit de signature historique et ne contient aucun binaire de diffusion.
