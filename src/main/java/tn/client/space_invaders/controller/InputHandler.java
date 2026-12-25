package tn.client.space_invaders.controller;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;

/**
 * Gestion des entrees clavier et souris : memorise les touches enfoncees,
 * la position du curseur et les clics pour la teleportation.
 */
public class InputHandler {

	private final Game game;
	private final Set<KeyCode> activeKeys = new HashSet<>();
	private KeyCode lastKey;
	private int mouseX = Game.WIDTH / 2;
	private int mouseY = Game.HEIGHT / 2;
	private boolean hasPendingClick;
	private int clickX;
	private int clickY;

	public InputHandler(Game game) {
		this.game = game;
	}

	/** Branche le gestionnaire sur la scene JavaFX. */
	public void attachToScene(Scene scene) {
		scene.setOnKeyPressed(event -> {
			activeKeys.add(event.getCode());
			lastKey = event.getCode();
		});
		scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));
		scene.setOnMouseMoved(event -> updateMousePosition(scene, event.getX(), event.getY()));
		scene.setOnMouseDragged(event -> updateMousePosition(scene, event.getX(), event.getY()));
		scene.setOnMousePressed(event -> {
			updateMousePosition(scene, event.getX(), event.getY());
			clickX = mouseX;
			clickY = mouseY;
			hasPendingClick = true;
		});
	}

	private void updateMousePosition(Scene scene, double sceneX, double sceneY) {
		double width = scene.getWidth() > 0 ? scene.getWidth() : Game.WIDTH;
		double height = scene.getHeight() > 0 ? scene.getHeight() : Game.HEIGHT;
		mouseX = (int) Math.round(sceneX * Game.WIDTH / width);
		mouseY = (int) Math.round(sceneY * Game.HEIGHT / height);
	}

	public int getMouseX() {
		return mouseX;
	}

	public int getMouseY() {
		return mouseY;
	}

	/** Consomme le dernier clic souris (null s'il n'y en a pas). */
	public int[] consumeMouseClick() {
		if (!hasPendingClick) {
			return null;
		}
		hasPendingClick = false;
		return new int[] { clickX, clickY };
	}

	public boolean isKeyPressed(KeyCode key) {
		return activeKeys.contains(key);
	}

	public boolean isActionActive(GameConfig.Action action) {
		return activeKeys.contains(GameConfig.getInstance().getKey(action));
	}

	/** Consomme le dernier evenement clavier (evite de le traiter deux fois). */
	public KeyCode consumeLastKey() {
		KeyCode key = lastKey;
		lastKey = null;
		return key;
	}

	public Game getGame() {
		return game;
	}
}
