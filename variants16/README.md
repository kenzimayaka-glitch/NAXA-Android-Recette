# NAXA 360 · Vérification des variantes 0.9.7 et suivi du défaut de découpe

Images de composants de démonstration sur émulateur et scripts privés de vérification. Aucun APK dans ce dossier. Chaque répertoire reprend le numéro de la recette Jobly. Les entrées de INDEX.tsv donnent le SHA-256 et la taille du PNG original, les dimensions et l’objet Git correspondant. Les archives de transport sont chiffrées. Leur empreinte diffère des empreintes des images.

## [Jobly 52481356436](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52481356436/job/162356450258)

- Source du module avant instrumentation `7e274cb4b7614a19ae8bec85cc9e9b3614ee7d6a`, arbre `06d7af05f472f7b19151f537cd3910746ec14b8d`.
- Workflow de la branche dédiée [version exacte](https://github.com/kenzimayaka-glitch/NAXA/blob/2b86e44c9770bc20cb1cccb27da0751b05f8de70/.github/workflows/naxa360-visual-097.yml), transféré sans sources en clair.
- Sondes probes.json SHA-256 `35ad59aaff62dedd7a1b44fc657421ee7744997aa39c4c296c76cdb96c740311`. Ce fichier contient les références des dépendances privées du contrat, sans leur contenu.
- `LAB_EDGE_PASS 13`
- `LAB_ORDER_PASS_7`
- `0a62ae06d037d4122721512f8c18b20f2b902927465da8a123e3634fcb393906  subject.apk`
- `04e45904c0c9227b75915d83ad61c0944dd720c069c2f2b7252d7706be1b7795  test.apk`
- `OK (18 tests)`
- `TEST_FRAMES 36`
- Archive vérifiée `sha256:db4c77932fb8052b0f91a9c431ac954515a610aea021c125e5fa3cb651b2ac3c`, 36 images.

## [Jobly 52481859693](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52481859693/job/162358153795)

- Source du module avant instrumentation `7e274cb4b7614a19ae8bec85cc9e9b3614ee7d6a`, arbre `06d7af05f472f7b19151f537cd3910746ec14b8d`.
- Workflow de la branche dédiée [version exacte](https://github.com/kenzimayaka-glitch/NAXA/blob/59486d5450f0160d71548fbce5c0dc322f9f46e0/.github/workflows/naxa360-visual-097.yml), transféré sans sources en clair.
- Sondes probes.json SHA-256 `764d0a5aff6531e0b887b9cae1db8afdb88016a8440e27a9e3cb9a4a74b13b97`. Ce fichier contient les références des dépendances privées du contrat, sans leur contenu.
- `0ad5d4ff994423b6c16444b0a862d5ff9fdaf33b029e103449972a50efe97bd2  subject.apk`
- `f1fddfe2ca4fe111e7d75ad789bb950ec966afab6ae3687300b599078c587c65  test.apk`
- `Verified reader APK 880a94859990ced77238b6eb0f2886e215860cdcb90653db8820057e4715de6b`
- `OK (1 test)`
- `AMOUNTS fr SUM 12`
- `AMOUNTS fr POS 12`
- `AMOUNTS fr NEG 12`
- `OK (1 test)`
- `AMOUNTS en SUM 12`
- `AMOUNTS en POS 12`
- `AMOUNTS en NEG 12`
- `OK (1 test)`
- `AMOUNTS ar SUM 12`
- `AMOUNTS ar POS 12`
- `AMOUNTS ar NEG 12`

## [Jobly 52482726026](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52482726026/job/162361093678)

- Source du module avant instrumentation `7e274cb4b7614a19ae8bec85cc9e9b3614ee7d6a`, arbre `06d7af05f472f7b19151f537cd3910746ec14b8d`.
- Workflow de la branche dédiée [version exacte](https://github.com/kenzimayaka-glitch/NAXA/blob/15eb7605822ad8f09b0e04b10ea987f2b9d7a6eb/.github/workflows/naxa360-visual-097.yml), transféré sans sources en clair.
- Sondes probes.json SHA-256 `b7c56ce2d51c6ef55392c50994cad40fc5ea1851323804a7fa85b8a6a633165b`. Ce fichier contient les références des dépendances privées du contrat, sans leur contenu.
- `d158c45f4b8b8e402cf599f333fd1645febba9597ec0e350c119803445f5d4a6  subject.apk`
- `1577a15b6eb7e2a529ed942a8058613abedbc3a7894d5b879501543b94c97b43  test.apk`
- `OK (12 tests)`
- `TEST_FRAMES 30`
- Archive vérifiée `sha256:7202ca3a774108efad03a3be084d0f309155a2fdc4115e63808ac357bb4edb28`, 30 images.

## [Jobly 52483606912](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52483606912/job/162364036692)

- Source du module avant instrumentation `7e274cb4b7614a19ae8bec85cc9e9b3614ee7d6a`, arbre `06d7af05f472f7b19151f537cd3910746ec14b8d`.
- Workflow de la branche dédiée [version exacte](https://github.com/kenzimayaka-glitch/NAXA/blob/ad28c29a9ea61b00b72396bbe83d78faabc5aa90/.github/workflows/naxa360-visual-097.yml), transféré sans sources en clair.
- Sondes probes.json SHA-256 `8bc9398d9cd41ce2fb424fa15e8d22cbe10fd4a75a1b6add4eb007040ebfadba`. Ce fichier contient les références des dépendances privées du contrat, sans leur contenu.
- `6545c1fce7b57963b7af03d5d575fc6a6abe6d7f73bfdc43cc9c8d022a65aae2  subject.apk`
- `92bfcacc2a2623d22fd60f6cf7c1fa5b513b23fab5808e9d6fe676502a51c014  test.apk`
- `TEST_FRAMES 12`
- Campagne en échec. Les six cas de revue de seuil ont produit leurs images. Les six cas de prévision se sont arrêtés en attente de la vue historique, car sept lignes utilisaient la date de consultation dans le jeu de test. Seul le sous-ensemble de prévision est repris dans la campagne suivante.
- Archive vérifiée `sha256:24869ec509dda1475ca42fe719e6bfb6358a058d632077d6bb3b8d82ffe6b5a1`, 12 images.

## [Jobly 52485020267](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52485020267/job/162368728176)

- Source du module avant instrumentation `7e274cb4b7614a19ae8bec85cc9e9b3614ee7d6a`, arbre `06d7af05f472f7b19151f537cd3910746ec14b8d`.
- Workflow de la branche dédiée [version exacte](https://github.com/kenzimayaka-glitch/NAXA/blob/eeb1a2bdefbaee7af9e099c7c0c3422665537504/.github/workflows/naxa360-visual-097.yml), transféré sans sources en clair.
- Sondes probes.json SHA-256 `d0f0941482521bcea98f0eefaf203b2d0b527af718516392780ad22c4d555430`. Ce fichier contient les références des dépendances privées du contrat, sans leur contenu.
- `ee75624ad5dfcade448a0b4abd0bed3e4f5f560dada700c663e532d7a8b4edc2  subject.apk`
- `dea1ee4c7d5b1ca06a7959dd0cb77a5e8680f398a88efb3c9c418df729a8691d  test.apk`
- `OK (6 tests)`
- `TEST_FRAMES 18`
- Archive vérifiée `sha256:03af272fb6b3ad2402b3ffb80eb43162e48c223b747033b045f6fbc453445547`, 18 images.

## [Jobly 52483157801](https://github.com/kenzimayaka-glitch/NAXA/actions/runs/52483157801/job/162362529513)

- Source du module avant instrumentation `9acd20348c97b88440e8ddfd53ef0fcd99957a76`, arbre `8f0559b9176af919ee5a025378378a5106fe3676`.
- Workflow de la branche dédiée [version exacte](https://github.com/kenzimayaka-glitch/NAXA/blob/407023524c4a6b4bb3746c2a2506d7192bd880e0/.github/workflows/naxa360-visual-097.yml), transféré sans sources en clair.
- Sondes probes.json SHA-256 `bd843459b93c1cb8548325f3560f94bf54096cdbe589652cb08f85b88c68457e`. Ce fichier contient les références des dépendances privées du contrat, sans leur contenu.
- `62bd2abfa0b8410d0635efea11dfc2e953d247e6514ca54c3123e67e845474b2  subject.apk`
- `8c46113828087f332e98d7931fcf7ffb0136be83ae885099e09dfebadbb7371d  test.apk`
- `OK (6 tests)`
- `OK (6 tests)`
- `TEST_FRAMES 36`
- Archive vérifiée `sha256:f6e9e1f87b40e284870392550147526ff6d7cf27faee28d3c5fe43638d0adac2`, 36 images.

Les images du contrôle de découpe après correction appartiennent seulement à la branche postérieure au code 16. Les noms de langue et de thème désignent la configuration du composant, pas la langue des données métier synthétiques. Les tests de lecture sont effectués avec un moteur silencieux.
