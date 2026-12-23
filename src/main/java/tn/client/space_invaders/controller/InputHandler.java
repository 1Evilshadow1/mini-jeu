package tn.client.space_invaders.controller;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;

/**
 * Gestion des entrees clavier : memorise les touches enfoncees et les
 * translate en actions du jeu via le Singleton GameConfig.
 */
public class InputHandler {

	private final Game game;
	private final Set<KeyCode> activeKeys = new HashSet<>();
	private KeyCode lastKey;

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
