# MassFrançais

Jeu éducatif Android pour apprendre et perfectionner son français, du grand
débutant (A1.1) à la maîtrise (C2). Publiable sur le Google Play Store.

## Organisation des niveaux

| Niveau | Cadre | Contenu |
|--------|-------|---------|
| 1 | A1.1 | Grand débutant : premiers mots, se présenter, vocabulaire de base |
| 2 | A1 | Débutant : vie quotidienne, verbes essentiels, présent simple |
| 3 | B1 | Intermédiaire : temps du passé, opinions, société et médias |
| 4 | B2 | Avancé : subjonctif, argumentation, expressions idiomatiques |
| 5 | C1 | Autonome : nuances, registres, vocabulaire abstrait et professionnel |
| 6 | C2 | Maîtrise : figures de style, culture littéraire, finesse lexicale |

Chaque niveau contient **12 étapes** qui se débloquent l'une après l'autre :
une étape est validée avec au moins **70 %** de réussite, et donne droit à
1, 2 ou 3 étoiles (≥ 70 %, ≥ 80 %, ≥ 95 %).

Chaque étape propose **10 exercices** de trois types :

- **QCM** — questions de grammaire, vocabulaire et civilisation ;
- **Associations** — relier chaque mot à sa définition ;
- **Texte à trous** — compléter une phrase avec le bon mot ;
- plus des QCM de vocabulaire générés automatiquement à partir du lexique de l'étape.

Fonctionnalités de jeu :

- **Mode chronométré** (optionnel) — 20 secondes par exercice, activable depuis
  l'écran d'accueil ; le temps écoulé compte comme une erreur ;
- **Effets sonores** — succès, erreur et victoire (générés par script dans
  `tools/generate_sounds.py`), désactivables depuis l'écran d'accueil.

La progression, les réglages (sons, chronomètre) sont sauvegardés localement
sur l'appareil (SharedPreferences).

## Technologie

- **Kotlin** + **Jetpack Compose** (Material 3), aucune dépendance externe
  en dehors d'AndroidX ;
- **minSdk 26 / targetSdk 34**, Gradle 8.9, AGP 8.5.2, JDK 17 ;
- contenu pédagogique embarqué dans `app/src/main/assets/fr_content.json`.

## Structure du projet

```
app/src/main/java/com/massfrancais/app/
├── MainActivity.kt            # point d'entrée, navigation entre écrans
├── data/
│   ├── Models.kt              # Exercise, StepContent, LevelContent
│   ├── ContentRepository.kt   # lecture et assemblage du contenu JSON
│   └── ProgressStore.kt       # scores, déblocage des étapes
├── game/
│   └── AppViewModel.kt        # état du jeu et de la navigation
└── ui/
    ├── Theme.kt               # thème Material 3
    ├── Common.kt              # en-tête, étoiles
    ├── SoundPlayer.kt         # effets sonores (SoundPool)
    ├── LevelScreens.kt        # liste des niveaux, des étapes et réglages
    ├── PlayScreen.kt          # écran de jeu (QCM, texte à trous, associations, chrono)
    └── ResultScreen.kt        # score, étoiles, rejouer
```

## Générer / modifier le contenu pédagogique

Le contenu source se trouve dans `tools/content/` (un fichier par niveau).
Pour régénérer le JSON embarqué :

```bash
cd tools
python3 generate_content.py
```

Le script valide chaque étape (6 mots de vocabulaire, 3 phrases à trous,
2 questions, options uniques, index de réponse correct) avant d'écrire
`app/src/main/assets/fr_content.json`.

Pour régénérer les effets sonores (WAV dans `app/src/main/res/raw/`) :

```bash
cd tools
python3 generate_sounds.py
```

## Compiler et tester

1. Ouvrir le dossier dans **Android Studio** (Ladybug ou plus récent) ;
2. Laisser Android Studio configurer le wrapper Gradle (ou installer
   Gradle 8.9+ puis exécuter `gradle wrapper`) ;
3. Lancer la configuration `app` sur un appareil ou un émulateur (API 26+).

Pour produire le bundle de publication :

```bash
./gradlew bundleRelease   # génère app-release.aab pour le Play Store
```

Le bundle doit être signé avec votre clé de publication
(Play App Signing recommandé).

## Publier sur le Google Play Store

- [ ] Créer l'application dans la [Play Console](https://play.google.com/console) ;
- [ ] Renseigner la fiche : nom, description courte et complète, captures d'écran,
      icône 512×512, bannière ;
- [ ] Compléter le questionnaire **Sécurité des données** (l'app ne collecte
      aucune donnée : progression stockée localement uniquement) ;
- [ ] Classer le contenu (tout public) et déclarer la publicité (aucune) ;
- [ ] Signer avec la clé de publication et téléverser le `.aab` en test interne
      avant l'ouverture à la production ;
- [ ] Fixer `versionCode`/`versionName` dans `app/build.gradle.kts` à chaque mise à jour.

## Ajouter des niveaux ou des étapes

1. Créer ou compléter un fichier dans `tools/content/` avec le tuple
   `(titre, vocab, phrases, questions)` ;
2. Enregistrer le niveau dans la liste `LEVELS` de `tools/generate_content.py` ;
3. Régénérer le JSON : les écrans s'adaptent automatiquement au nombre
   de niveaux et d'étapes.
