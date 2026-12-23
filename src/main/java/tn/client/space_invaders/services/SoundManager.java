package tn.client.space_invaders.services;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import tn.client.space_invaders.core.GameConfig;

/**
 * Singleton de gestion des sons : effets courts (AudioClip) et musique
 * de fond (MediaPlayer en boucle). Les volumes proviennent du Singleton
 * GameConfig.
 */
public class SoundManager {

	private static SoundManager instance;

	private final Map<String, AudioClip> effects = new HashMap<>();
	private MediaPlayer musicPlayer;

	private SoundManager() {
	}

	public static SoundManager getInstance() {
		if (instance == null) {
			instance = new SoundManager();
		}
		return instance;
	}

	/** Charge un effet sonore (chemin relatif aux ressources). */
	public void loadSfx(String name, String resourcePath) {
		try {
			File file = new File(SoundManager.class.getResource(resourcePath).toURI());
			AudioClip clip = new AudioClip(file.toURI().toString());
			clip.setVolume(GameConfig.getInstance().getSfxVolume());
			effects.put(name, clip);
		} catch (Exception e) {
			GameLogger.getInstance().warn("Effet sonore non charge : " + name + " (" + e.getMessage() + ")");
		}
	}

	public void playSfx(String name) {
		AudioClip clip = effects.get(name);
		if (clip != null) {
			clip.setVolume(GameConfig.getInstance().getSfxVolume());
			clip.play();
		}
	}

	/** Demarre la musique en boucle. */
	public void startMusic(String resourcePath) {
		try {
			stopMusic();
			Media media = new Media(SoundManager.class.getResource(resourcePath).toURI().toString());
			musicPlayer = new MediaPlayer(media);
			musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
			musicPlayer.setVolume(GameConfig.getInstance().getMusicVolume());
			musicPlayer.play();
		} catch (Exception e) {
			GameLogger.getInstance().warn("Musique non chargee (" + e.getMessage() + ")");
		}
	}

	public void stopMusic() {
		if (musicPlayer != null) {
			musicPlayer.stop();
			musicPlayer = null;
		}
	}

	/** Applique les volumes a jour (ecran Options). */
	public void applyVolumes() {
		if (musicPlayer != null) {
			musicPlayer.setVolume(GameConfig.getInstance().getMusicVolume());
		}
		for (AudioClip clip : effects.values()) {
			clip.setVolume(GameConfig.getInstance().getSfxVolume());
		}
	}
}
