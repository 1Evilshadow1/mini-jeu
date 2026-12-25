# 🇹🇳 Révision Impossible — Édition Tunisienne

> *« Rakez ya m3allem ! La veille de l'examen… »*

**Space Invaders** a troqué l'espace intergalactique pour une nuit blanche de révision à **Sidi Bou Saïd**, sur un fond de **Fawzi Ben Gamra — Om Sefseri**. Ta mission : défendre ta **Concentration**, esquiver les distractions tunisiennes, terrasser l'Examen final… et décrocher le **Mabrouk, najaht !** plutôt que le **Rattrapage !**

![Aperçu du jeu Révision Impossible](<./Capture d'écran 2026-12-25 215245.png>)

| Branche | Java | JavaFX | Design Patterns |
| :---: | :---: | :---: | :---: |
| **`Tunisie`** | **`25`** | **`25.0.2`** | **`4 + Singletons`** |

> **Module** : Design Patterns  
> **Année Universitaire** : 2025 - 2026  
> **Équipe** : **Mohamed Aziz Taalouch** & **Aziz BenOthmen**

---

## 🎯 Le Pitch

Tu es un étudiant déterminé la veille des partiels. Ta **Moyenne /20** se joue ici, vague après vague.  
Face à toi, toutes les tentations classiques d'une révision tunisienne :

| Distraction | Type (`Enemy.Type`) | Particularité |
| :--- | :--- | :--- |
| ☕ **Kahwa** | `COFFEE` | Descend tranquillement te tenter |
| 🎮 **Manette** | `CONTROLLER` | L'appel irrésistible du FIFA |
| 🛏️ **Lit** | `BED` | Tank à **4 PV** (très dur de ne pas dormir) |
| 📱 **Téléphone** | `PHONE` | Une notification et c'est fini |
| ⚽ **Ballon** | `FOOTBALL` | Rebondit de façon indépendante partout à l'écran |
| 👹 **Boss Examen** | `BOSS_EXAM` | Le boss ultime à **10 PV** |
| 💀 **Boss Rattrapage** | `BOSS_RATTRAPAGE` | La seconde chance à **8 PV** |

---

## ✨ Arsenal & Bonus Tunisiens (PowerUps)

Chaque distraction détruite peut laisser tomber un bonus (**25 %** de chance). Empile-les sans modération grâce au **Decorator Pattern** !

| Bonus | Effet en jeu | Message Toast |
| :--- | :--- | :--- |
| 🛡️ **Bouclier Sidi Mehrez** | Protège contre les impacts ennemis | *« Bouclier Sidi Mehrez ! »* |
| 🔥 **Tir rapide** | Cadence de tir boostée | *« Tir rapide ! »* |
| ✒️ **Triple stylo** | Tire 3 projectiles à la fois | *« Triple stylo ! »* |
| ☕ **Vitesse kahwa** | Déplacement turbo | *« Vitesse kahwa ! »* |
| 🌀 **Téléportation** | Clic souris pour se téléporter n'importe où (**10 s**) | *« Teleportation : clic ! »* |
| 🔴 **Laser** | Rayon perforant qui traverse tous les ennemis | *« Laser active ! »* |
| 🟢 **Ligne de défense** | Déploie **6 tourelles** horizontales en feu nourri (**8 s**) | *« Ligne de defense ! »* |
| 🎓 **Diplôme** | Double tous les points gagnés (**Moyenne x2**, **10 s**) | *« Mabrouk ! Moyenne x2 ! »* |
| ✨ **Da3wet el omm** | Flash doré légendaire : **élimine tous les ennemis à l'écran** | *« Da3wet el omm ! »* |

---

## 🎨 Ambiance & Bande-Son

- **Décor** : Fond parallaxe de **Sidi Bou Saïd** (`sidi_bou_said.jpg`) encadré de frises latérales façon faïence tunisienne, avec un voile bleu nuit pour garder l'action ultra-lisible.
- **Musique de fond** : *Fawzi Ben Gamra — Om Sefseri (فوزي بن قمرة - ام السفساري)* jouée en boucle.
- **Effets sonores** : Support `AudioClip` et lecture média (MP4/MP3/M4A), dont le son spécial `defense_line`.
- **Interface (HUD)** : Compteur **MOYENNE /20**, **NIVEAU**, **CONCENTRATION**, liste des bonus actifs et toasts éphémères en dialecte tunisien.
- **Fins de partie** :
  - Victoire : **« Mabrouk, najaht ! »** 🎉
  - Défaite : **« Rattrapage ! »** 😬

---

## 🏗️ Architecture & Design Patterns

Le projet repose sur **4 Design Patterns majeurs** (dans `tn.client.space_invaders.patterns`), complétés par des Singletons (`GameConfig`, `SoundManager`, `GameLogger`) :

```mermaid
flowchart LR
    Game["Game (Context)"] --> State["State Pattern\nMenu / Playing / Pause\nWin / GameOver"]
    State --> Factory["Factory Pattern\nEntityFactory"]
    State --> Composite["Composite Pattern\nEnemyGroup & Enemy"]
    State --> Decorator["Decorator Pattern\nPlayer + 8 Decorators"]
```

1. **State Pattern (`patterns.state`)** — `Game` délègue chaque écran (`MenuState`, `PlayingState`, `OptionsState`, `ControlsState`, `WinState`, `GameOverState`, …) à un état dédié.
2. **Composite Pattern (`patterns.composite` & `model.GameComponent`)** — `EnemyGroup` regroupe les `Enemy` (distractions et boss), pilote le déplacement de l'escouade, les mouvements indépendants (`FOOTBALL`), le rebond et `clearByDa3wetElOmm()`.
3. **Factory Pattern (`patterns.factory`)** — `EntityFactory` centralise la création du joueur, des formations d'ennemis, des projectiles (classiques et laser) et des 9 types de PowerUps.
4. **Decorator Pattern (`patterns.decorator`)** — `PlayerDecorator` enveloppe dynamiquement `Player` pour cumuler les effets à l'exécution (`Shield`, `RapidFire`, `TripleShot`, `SpeedBoost`, `Teleport`, `Laser`, `DefenseLine`, `Diploma`).

---

## 🎮 Commandes

| Action | Touche / Entrée |
| :--- | :--- |
| **Se déplacer** | `←` / `→` |
| **Tirer** | `Espace` |
| **Téléportation** *(bonus actif)* | `Clic souris` |
| **Pause** | `Échap` (`ESC`) |
| **Valider / Rejouer** | `Entrée` |
| **Retour au menu** *(fin de partie)* | `M` |

---

## 📂 Fichiers Clés de la Branche `Tunisie`

```text
mini-jeu/
├── Capture d'écran 2026-12-25 215245.png
├── src/main/java/tn/client/space_invaders/
│   ├── main/
│   │   ├── Launcher.java                # Lanceur direct sans --module-path
│   │   └── Main.java                    # Scène JavaFX + chargement sons/musique
│   ├── controller/
│   │   └── InputHandler.java            # Clavier + souris (téléportation)
│   ├── patterns/
│   │   ├── composite/                   # Enemy (distractions & boss), EnemyGroup
│   │   ├── decorator/                   # DefenseLine, Diploma, Laser, Teleport, Shield...
│   │   ├── factory/                     # EntityFactory
│   │   └── state/                       # Menu, Playing, Win, GameOver...
│   ├── services/                        # GameLogger, LeaderboardClient, SoundManager
│   └── view/                            # Assets, HUD (Moyenne /20 + Toasts), SpaceBackground
├── src/main/resources/tn/client/space_invaders/
│   ├── images/sidi_bou_said.jpg         # Arrière-plan Sidi Bou Saïd
│   └── sounds/                          # Fawzi Ben Gamra (MP3) + SFX defense_line (MP4)
├── server/                              # API REST Spring Boot optionnelle (classement)
└── pom.xml                              # JavaFX 25.0.2 / release 25
```

---

## 🚀 Installation & Lancement

### Prérequis
- **JDK 25** (ou compatible avec `<release>25</release>`)
- **Maven** (inclus via `mvnw` / `mvnw.cmd`)

### 1. Cloner et basculer sur la branche
```bash
git clone https://github.com/1Evilshadow1/mini-jeu.git
cd mini-jeu
git checkout Tunisie
```

### 2. Lancer le jeu
- **Via IDE** : exécute `src/main/java/tn/client/space_invaders/main/Launcher.java` (aucune option `--module-path` nécessaire).
- **Via Maven** :
  ```bash
  ./mvnw javafx:run
  ```
  *(Sur Windows PowerShell : `.\mvnw.cmd javafx:run`)*

### 3. Lancer le serveur de classement *(optionnel)*
```bash
cd server
../mvnw spring-boot:run
```
| Méthode | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/api/game/config` | Configuration du jeu |
| `GET` | `/api/leaderboard` | Liste des meilleurs scores |
| `POST` | `/api/leaderboard` | Enregistre un score (`{"name":"Etudiant","score":120}`) |
| `DELETE` | `/api/leaderboard` | Vide le classement |

> ℹ️ Le jeu fonctionne parfaitement sans serveur : si l'API n'est pas lancée, l'envoi du score est simplement ignoré.

### 4. Lancer les tests
```bash
./mvnw test                # Tests des Design Patterns
cd server && ../mvnw test  # Tests de l'API REST
```

---

*Yalla, bon jeu… et n'oublie pas de réviser pour de vrai après !* 🇹🇳🎓
