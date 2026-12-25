package tn.client.space_invaders.core;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import tn.client.space_invaders.controller.InputHandler;
import tn.client.space_invaders.model.Level;
import tn.client.space_invaders.patterns.state.GameState;
import tn.client.space_invaders.patterns.state.MenuState;
import tn.client.space_invaders.services.GameLogger;
import tn.client.space_invaders.view.SpaceBackground;

/**
 * Contexte du State Pattern : il possede l'etat courant, la boucle de jeu,
 * le score et les niveaux. Toute la logique de rendu est deleguee a l'etat.
 */
public class Game {

	public static final int WIDTH = 800;
	public static final int HEIGHT = 600;

	private GameState currentState;
	private final InputHandler inputHandler;
	private final SpaceBackground background;
	private AnimationTimer gameLoop;

	private boolean running;
	private int score;
	private int lives;
	private List<Level> levels;

	public Game() {
		this.score = 0;
		this.lives = 3;
		this.inputHandler = new InputHandler(this);
		this.background = new SpaceBackground();
		this.currentState = new MenuState(this);
		this.currentState.enter();
	}

	/** Demarre la boucle de jeu (60 images/seconde). */
	public void start(GraphicsContext gc) {
		GameLogger.getInstance().info("Initialisation du moteur de jeu...");
		if (running) {
			return;
		}
		gameLoop = new AnimationTimer() {
			@Override
			public void handle(long now) {
				update();
				render(gc);
			}
		};
		gameLoop.start();
		running = true;
	}

	public void stop() {
		GameLogger.getInstance().info("Arret du jeu.");
		if (running && gameLoop != null) {
			gameLoop.stop();
			running = false;
		}
	}

	private void update() {
		background.update();
		if (currentState != null) {
			currentState.update();
		}
	}

	private void render(GraphicsContext gc) {
		background.draw(gc);
		if (currentState != null) {
			currentState.draw(gc);
		}
	}

	/** Transition d'etat : l'ancien etat sort, le nouveau entre. */
	public void changeState(GameState newState) {
		if (currentState != null) {
			currentState.exit();
		}
		this.currentState = newState;
		this.currentState.enter();
	}

	/** Definit les niveaux du jeu (Factory des donnees de configuration). */
	public List<Level> initializeLevels() {
		levels = new ArrayList<>();
		levels.add(new Level(1, 3, 8, 90, 70, 70, 55, 1, 0.012, 100));
		levels.add(new Level(2, 2, 6, 150, 70, 80, 55, 1, 0.006, 150));
		levels.add(new Level(3, 2, 5, 180, 70, 90, 55, 1, 0.006, 200));
		return levels;
	}

	public List<Level> getLevels() {
		if (levels == null) {
			levels = initializeLevels();
		}
		return levels;
	}

	public void resetScore() {
		this.score = 0;
	}

	public void resetLives() {
		this.lives = 3;
	}

	public GameState getCurrentState() {
		return currentState;
	}

	public InputHandler getInputHandler() {
		return inputHandler;
	}

	public SpaceBackground getBackground() {
		return background;
	}

	public int getScore() {
		return score;
	}

	public void addScore(int points) {
		this.score += points;
	}

	public int getLives() {
		return lives;
	}

	public void loseLife() {
		if (lives > 0) {
			lives--;
		}
	}
}
