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
	private final Map<String, Media> mediaEffects = new HashMap<>();
	private final Map<String, MediaPlayer> activeMediaPlayers = new HashMap<>();
	private MediaPlayer musicPlayer;

	private SoundManager() {
	}

	public static SoundManager getInstance() {
		if (instance == null) {
			instance = new SoundManager();
		}
		return instance;
	}

	/** Charge un effet sonore (AudioClip ou piste audio d'une video MP4/MP3). */
	public void loadSfx(String name, String resourcePath) {
		try {
			String lower = resourcePath.toLowerCase();
			String uri = SoundManager.class.getResource(resourcePath).toURI().toASCIIString();
			if (lower.endsWith(".mp4") || lower.endsWith(".mp3") || lower.endsWith(".m4a")) {
				mediaEffects.put(name, new Media(uri));
				return;
			}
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
			return;
		}
		Media media = mediaEffects.get(name);
		if (media != null) {
			MediaPlayer existing = activeMediaPlayers.get(name);
			if (existing != null && existing.getStatus() == MediaPlayer.Status.PLAYING) {
				// Evite de lancer deux fois le meme son en meme temps.
				return;
			}
			MediaPlayer sfxPlayer = new MediaPlayer(media);
			activeMediaPlayers.put(name, sfxPlayer);
			sfxPlayer.setVolume(GameConfig.getInstance().getSfxVolume());
			Runnable cleanup = () -> {
				activeMediaPlayers.remove(name, sfxPlayer);
				sfxPlayer.dispose();
			};
			sfxPlayer.setOnEndOfMedia(cleanup);
			sfxPlayer.setOnError(cleanup);
			sfxPlayer.play();
		}
	}

	/** Demarre la musique en boucle. */
	public void startMusic(String resourcePath) {
		try {
			stopMusic();
			Media media = new Media(SoundManager.class.getResource(resourcePath).toURI().toASCIIString());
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
