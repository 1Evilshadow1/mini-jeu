# 🚀 Space Invaders - Projet Design Patterns

> **Module** : Design Patterns
> **Année Universitaire** : 2025 - 2026
> **Langage** : Java (JavaFX)

---

## 👥 Membres du Groupe

* **Mohamed Aziz Taalouch GrpB**
* **Aziz Benothmen GrpB**

---

## 📝 Description du Projet

Ce projet est une réimplémentation complète du jeu d'arcade **Space Invaders**. L'objectif principal est la mise en pratique de l'architecture logicielle orientée objet et l'utilisation pertinente de **Design Patterns** pour résoudre des problèmes de conception courants (gestion des états, hiérarchie d'objets, création d'entités et extension dynamique).

Le jeu propose une gestion fluide des phases de jeu (menu, options, contrôles, partie, pause, victoire, game over), des **PowerUps** appliqués via des décorateurs (Bouclier, Tir rapide, Tir triple, Boost de vitesse), une structure d'objets hiérarchique (Composite) et une **fabrique d'entités** qui centralise la création des objets.

Le projet est accompagné d'un **module serveur Spring Boot** (`server/`) qui expose une API REST de classement des scores : le client JavaFX envoie son score final au serveur, qui conserve les meilleurs scores en mémoire.

---

## 🏗️ Architecture & Design Patterns

Le projet est structuré autour de **4 Design Patterns majeurs** situés dans le package `tn.client.space_invaders.patterns` :

### 1. State Pattern (Patron État)
* **Localisation :** `patterns.state`
* **Problème :** Gérer les différentes phases du jeu (Menu, En Jeu, Pause, Victoire, Game Over) sans utiliser de multiples conditions complexes (`if/else`).
* **Solution :** Le contexte (`Game`) délègue le comportement à un objet état actuel.
* **Implémentation :** Permet de passer fluidement de l'écran `MenuState` à `PlayingState` ou `WinState` via un simple appel à `game.changeState(...)` ; chaque état implémente `enter()`, `update()`, `draw()` et `exit()`.

### 2. Composite Pattern (Patron Composite)
* **Localisation :** `patterns.composite` & `model.GameComponent`
* **Problème :** Traiter de manière uniforme les objets simples (un ennemi, un projectile) et les groupes d'objets (une escouade d'ennemis, le niveau entier).
* **Solution :** Utilisation de l'interface `GameComponent` (dans `model`) qui permet de manipuler une feuille ou un nœud composite de la même façon (ex: appeler `update()` ou `draw()` sur tout le niveau d'un coup).
* **Implémentation :** `EnemyGroup` contient une liste d'`Enemy` et propage chaque appel ; c'est lui qui gère le déplacement de l'escouade, le rebond sur les bords et la détection des collisions.

### 3. Factory Pattern (Patron Fabrique)
* **Localisation :** `patterns.factory`
* **Problème :** Instancier des objets complexes (Ennemis, Projectiles, PowerUps) sans coupler le code client aux classes concrètes.
* **Solution :** Une classe Factory centrale gère la création des entités avec leurs configurations par défaut.
* **Implémentation :** `EntityFactory.createEnemyGrid(level)` construit toute la formation d'un niveau (gros ennemis sur la première rangée), `createProjectile()` / `createEnemyProjectile()` les tirs, `createPowerUp()` les bonus.

### 4. Decorator Pattern (Patron Décorateur)
* **Localisation :** `patterns.decorator`
* **Problème :** Ajouter dynamiquement des responsabilités ou des capacités au vaisseau du joueur (Bouclier, Tir Rapide, Tir Triple, Vitesse) sans modifier la classe `Player` originale ni créer une explosion de sous-classes.
* **Solution :** Les PowerUps "enveloppent" l'entité joueur pour modifier son comportement (ex: changer la cadence de tir ou la vitesse de déplacement) au moment de l'exécution.
* **Implémentation :** `PlayerDecorator` délègue tout au joueur enveloppé et expire au bout de 8 secondes ; les bonus peuvent s'empiler (`TripleShotDecorator(RapidFireDecorator(Player))`).

---

## 📂 Structure du Projet

Voici l'arborescence exacte du code source :

```text
mini_jeu/
├── src/main/java/tn/client/space_invaders/
│   ├── controller/
│   │   └── InputHandler.java       # Gestion des entrées clavier
│   ├── core/
│   │   ├── Game.java               # Classe principale (Context du State Pattern)
│   │   └── GameConfig.java         # Singleton de configuration
│   ├── main/
│   │   └── Main.java               # Point d'entrée de l'application
│   ├── model/
│   │   ├── GameComponent.java      # Interface (Component du Composite)
│   │   ├── GameObject.java         # Classe de base
│   │   ├── Level.java              # Gestion des niveaux
│   │   ├── PowerUp.java            # Entité bonus
│   │   └── Projectile.java         # Gestion des tirs
│   ├── patterns/
│   │   ├── composite/              # Implémentation Composite (Enemy, EnemyGroup)
│   │   ├── decorator/              # Implémentation Decorator (Player + PowerUps)
│   │   ├── factory/                # Implémentation Factory (Création entités)
│   │   └── state/                  # Implémentation State (Menu, Play, Win...)
│   ├── services/
│   │   ├── GameLogger.java         # Service de logs
│   │   ├── LeaderboardClient.java  # Envoi du score au serveur Spring Boot
│   │   └── SoundManager.java       # Gestionnaire de sons
│   └── view/
│       ├── Assets.java             # Dessin des sprites (vaisseau, aliens, bonus)
│       ├── HUD.java                # Affichage Tête Haute (Score, Vies)
│       └── SpaceBackground.java    # Gestion du fond animé
├── src/main/resources/tn/client/space_invaders/
│   └── sounds/                     # Effets sonores et musique (WAV générés)
├── src/test/java/tn/client/space_invaders/
│   └── patterns/
│       └── PatternsTests.java      # Tests des patterns (Factory, Composite, Decorator)
├── server/                         # Module Spring Boot : API REST du classement
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/mini_jeu/
│       │   ├── MiniJeuApplication.java
│       │   └── game/
│       │       ├── GameController.java      # API REST (config + classement)
│       │       ├── GameProperties.java      # Configuration du jeu
│       │       └── LeaderboardService.java  # Classement des scores
│       └── resources/
│           ├── application.properties
│           └── static/                      # Version web (HTML5 canvas) du jeu
├── tools/
│   └── generate_sounds.py          # Script de génération des sons
├── pom.xml                         # Dépendances Maven (JavaFX 25.0.2)
└── README.md
```

---

## 🎮 Commandes de Jeu

Les contrôles sont gérés par le module `InputHandler` et sont configurables via le Singleton `GameConfig`. Voici la configuration par défaut :

| Action | Touche (Défaut) |
| :--- | :--- |
| **Se Déplacer** | `←` (Gauche) / `→` (Droite) |
| **Tirer** | `Espace` |
| **Pause** | `Echap` (ESC) |
| **Valider / Démarrer** | `Entrée` |

Les bonus (Bouclier, Tir rapide, Tir triple, Boost de vitesse) tombent après la destruction d'un ennemi : il suffit de les toucher pour les activer.

---

## 🔌 Serveur du classement (module `server/`)

| Méthode | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/api/game/config` | Titre, dimensions, vitesses et commandes du jeu |
| `GET` | `/api/leaderboard` | Liste des meilleurs scores |
| `POST` | `/api/leaderboard` | Enregistre un score : `{"name":"Alex","score":120}` → score + rang |
| `DELETE` | `/api/leaderboard` | Vide le classement |

> ℹ️ Le serveur est **optionnel** : le jeu reste parfaitement jouable sans lui, le score est simplement ignoré.

---

## 🛠️ Installation et Lancement

1.  **Prérequis :**
    * **JDK 21** ou version supérieure (le projet est compilé avec `release 25`).
    * **Maven** (inclus via le wrapper `mvnw`).
    * Un IDE (IntelliJ IDEA recommandé ou Eclipse).

2.  **Cloner le dépôt :**
    ```bash
    git clone https://github.com/1Evilshadow1/mini-jeu.git
    cd mini-jeu
    ```

3.  **Compiler et Lancer le jeu :**
    * Ouvrez le projet dans votre IDE.
    * Laissez Maven télécharger les dépendances.
    * Localisez la classe principale : `src/main/java/tn/client/space_invaders/main/Main.java`.
    * Exécutez la méthode `main()`, ou en ligne de commande :
      ```bash
      export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
      ./mvnw javafx:run
      ```

4.  **Lancer le serveur de classement (optionnel) :**
    ```bash
    cd server
    ../mvnw spring-boot:run
    ```
    puis ouvrez <http://localhost:8080> pour la version web du jeu.

5.  **Lancer les tests :**
    ```bash
    ./mvnw test               # tests des design patterns
    cd server && ../mvnw test  # tests de l'API REST
    ```
# mini-jeu
