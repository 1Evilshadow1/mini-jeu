# 🚀 Space Game - Projet Design Patterns (Spring Boot)

> **Module** : Design Patterns / Back-End Java
> **Année Universitaire** : 2025 - 2026
> **Langage** : Java (Spring Boot) + JavaScript (HTML5 Canvas)

---

## 👥 Membres du Groupe

* **À compléter — Nom Prénom GrpX**
* **À compléter — Nom Prénom GrpX**

---

## 📝 Description du Projet

Ce projet est une réimplémentation complète du jeu d'arcade **Space Invaders**, migrée en **application web Spring Boot**. L'objectif principal est la mise en pratique de l'architecture logicielle orientée objet et l'utilisation pertinente de **Design Patterns** pour résoudre des problèmes de conception courants (gestion des états, hiérarchie d'objets, création d'entités et extension dynamique).

Le jeu propose une gestion fluide des phases de jeu, des bonus (double tir, tir puissant) appliqués via des décorateurs, une structure d'objets hiérarchique, ainsi qu'un **classement des scores** persisté côté serveur et exposé via une API REST.

Le serveur Spring Boot sert le client (HTML5 Canvas) et fournit deux services :

* la **configuration du jeu** (dimensions, vitesses, commandes), centralisée dans `application.properties` ;
* le **classement des meilleurs scores** (API REST), alimenté automatiquement à chaque fin de partie.

> 📌 Le projet est né d'une version **Swing** (`Game`, `GameState`, `Wave`, `Weapon`...) dont la logique a été réécrite en JavaScript pour être jouable dans un navigateur, puis integrated à une base Spring Boot.

---

## 🏗️ Architecture & Design Patterns

Le client est structuré autour de **4 Design Patterns majeurs**, situés dans `src/main/resources/static/js/` :

### 1. State Pattern (Patron État)
* **Localisation :** `js/GameState.js`
* **Problème :** Gérer les différentes phases du jeu (Menu, En Jeu, Fin de partie) sans utiliser de multiples conditions complexes (`if/else`).
* **Solution :** Le contexte (`Game`) délègue le comportement à un objet état actuel.
* **Implémentation :** Permet de passer fluidement de l'écran `MenuState` à `PlayingState` ou `EndState` via un simple appel à `game.changeState(...)`.

### 2. Composite Pattern (Patron Composite)
* **Localisation :** `js/Wave.js` & `js/Enemy.js`
* **Problème :** Traiter de manière uniforme les objets simples (un alien) et les groupes d'objets (une vague d'alaliens).
* **Solution :** La classe `Wave` expose exactement les mêmes méthodes que `Alien` (`draw`, `move`, `hit`, `isDead`, `bounds`), ce qui permet de manipuler une feuille ou un nœud composite de la même façon (ex: `army.move(speed, 0)` fait avancer toute l'escouade en un seul appel).
* **Implémentation :** `Wave` agrège une liste d'aliens et propage chaque appel à ses enfants.

### 3. Factory Method (Patron Fabrique)
* **Localisation :** `js/EnemyFactory.js`
* **Problème :** Instancier des aliens sans coupler le code client aux classes concrètes (`new SmallAlien()` / `new BigAlien()`).
* **Solution :** Une classe abstraite `EnemyFactory` définit la méthode fabrique `createEnemy(x, y)`, et chaque sous-classe (`SmallFactory`, `BigFactory`) choisit l'alien à créer. La méthode `createRow(y)` construit une rangée complète.
* **Implémentation :** Le jeu n'écrit jamais `new SmallAlien()` : il appelle `new SmallFactory().createRow(90)`.

### 4. Decorator Pattern (Patron Décorateur)
* **Localisation :** `js/Weapon.js`
* **Problème :** Ajouter dynamiquement des capacités à l'arme du joueur (double tir, tir puissant) sans modifier la classe `BasicGun` ni créer une explosion de sous-classes.
* **Solution :** Les bonus "enveloppent" l'arme de base (`WeaponDecorator`), empilant les comportements à l'exécution.
* **Implémentation :** `DoubleShot` dédouble chaque projectile, `PowerShot` augmente ses dégâts ; les touches `1` et `2` reconstruisent la pile de décorateurs en cours de partie.

---

## 📂 Structure du Projet

Voici l'arborescence exacte du code source :

```text
mini_jeu/
├── src/main/java/com/example/mini_jeu/
│   ├── MiniJeuApplication.java          # Point d'entrée de l'application Spring Boot
│   └── game/
│       ├── GameController.java           # API REST (config du jeu + classement)
│       ├── GameProperties.java           # Configuration du jeu (@ConfigurationProperties)
│       └── LeaderboardService.java       # Classement des scores (stockage en mémoire)
├── src/main/resources/
│   ├── application.properties            # Configuration serveur + paramètres du jeu
│   └── static/
│       ├── index.html                    # Page du jeu (canvas + panneaux)
│       ├── css/
│       │   └── style.css                 # Thème spatial de l'interface
│       └── js/
│           ├── app.js                    # Point d'entrée client (config + classement)
│           ├── Enemy.js                  # Aliens (SmallAlien, BigAlien) + Rectangle
│           ├── EnemyFactory.js           # Implémentation Factory (Création aliens)
│           ├── Game.js                   # Contexte du State Pattern (boucle + clavier)
│           ├── GameState.js              # Implémentation State (Menu, Playing, End)
│           ├── Wave.js                   # Implémentation Composite (Vague d'aliens)
│           └── Weapon.js                 # Implémentation Decorator (Bonus d'arme)
├── src/test/java/com/example/mini_jeu/
│   ├── MiniJeuApplicationTests.java      # Test de chargement du contexte
│   └── game/
│       └── GameControllerTests.java      # Tests de l'API REST (MockMvc)
├── pom.xml                               # Dépendances Maven (Spring Boot 4.2.1)
├── HELP.md
└── README.md
```

---

## 🎮 Commandes de Jeu

Les contrôles sont gérés par `js/Game.js` (événements `keydown` / `keyup`) et la liste des commandes est exposée par le serveur via `/api/game/config` :

| Action | Touche (Défaut) |
| :--- | :--- |
| **Se Déplacer** | `←` (Gauche) / `→` (Droite) |
| **Tirer** | `Espace` |
| **Double tir** | `1` |
| **Tir puissant** | `2` |
| **Valider / Démarrer / Rejouer** | `Entrée` |

---

## 🔌 API REST

| Méthode | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/api/game/config` | Titre, dimensions, vitesses et commandes du jeu |
| `GET` | `/api/leaderboard` | Liste des meilleurs scores |
| `POST` | `/api/leaderboard` | Enregistre un score : `{"name":"Alex","score":120}` → score + rang |
| `DELETE` | `/api/leaderboard` | Vide le classement |

> ℹ️ Le classement est stocké **en mémoire** : un redémarrage du serveur le réinitialise.

---

## 🛠️ Installation et Lancement

1.  **Prérequis :**
    * **JDK 25** (version imposée par `pom.xml` : `java.version=25`) — le JDK 17 est suffisant si vous remplacez cette valeur par `17`.
    * **Maven** (inclus via le wrapper `mvnw`).
    * Un navigateur web moderne (le client utilise les modules ES et `requestAnimationFrame`).

2.  **Cloner le dépôt :**
    ```bash
    git clone <url-du-depot>
    cd mini_jeu
    ```

3.  **Compiler et Lancer :**
    * Ouvrez le projet dans votre IDE.
    * Laissez Maven télécharger les dépendances.
    * Lancez la classe principale : `src/main/java/com/example/mini_jeu/MiniJeuApplication.java`.
    * En ligne de commande :
      ```bash
      export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
      ./mvnw spring-boot:run
      ```
    * Ouvrez ensuite **http://localhost:8080** dans votre navigateur.

4.  **Lancer les tests :**
    ```bash
    export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
    ./mvnw test
    ```
# mini-jeu
