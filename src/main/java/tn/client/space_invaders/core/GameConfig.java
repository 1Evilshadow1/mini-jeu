package tn.client.space_invaders.core;

import java.util.EnumMap;
import java.util.Map;

import javafx.scene.input.KeyCode;

/**
 * Singleton de configuration : touches par defaut et volumes audio.
 * Les bindings sont modifiables a chaud (ecran Options).
 */
public class GameConfig {

	private static GameConfig instance;

	/** Actions du jeu et touche associee par defaut. */
	public enum Action {
		UP, DOWN, LEFT, RIGHT, SHOOT, PAUSE, SELECT
	}

	private final Map<Action, KeyCode> keyBindings = new EnumMap<>(Action.class);

	private double musicVolume = 0.4;
	private double sfxVolume = 0.7;

	private GameConfig() {
		keyBindings.put(Action.UP, KeyCode.UP);
		keyBindings.put(Action.DOWN, KeyCode.DOWN);
		keyBindings.put(Action.LEFT, KeyCode.LEFT);
		keyBindings.put(Action.RIGHT, KeyCode.RIGHT);
		keyBindings.put(Action.SHOOT, KeyCode.SPACE);
		keyBindings.put(Action.PAUSE, KeyCode.ESCAPE);
		keyBindings.put(Action.SELECT, KeyCode.ENTER);
	}

	public static GameConfig getInstance() {
		if (instance == null) {
			instance = new GameConfig();
		}
		return instance;
	}

	public double getMusicVolume() {
		return musicVolume;
	}

	public void setMusicVolume(double volume) {
		this.musicVolume = clamp(volume);
	}

	public double getSfxVolume() {
		return sfxVolume;
	}

	public void setSfxVolume(double volume) {
		this.sfxVolume = clamp(volume);
	}

	public KeyCode getKey(Action action) {
		return keyBindings.get(action);
	}

	public void setKey(Action action, KeyCode key) {
		keyBindings.put(action, key);
	}

	/** Libelle lisible d'une touche, pour l'ecran "Controles". */
	public static String label(KeyCode key) {
		if (key == null) {
			return "-";
		}
		return switch (key) {
			case LEFT -> "GAUCHE";
			case RIGHT -> "DROITE";
			case UP -> "HAUT";
			case DOWN -> "BAS";
			case SPACE -> "ESPACE";
			case ENTER -> "ENTREE";
			case ESCAPE -> "ECHAP";
			default -> key.getName();
		};
	}

	private static double clamp(double value) {
		return Math.max(0, Math.min(1, value));
	}
}
