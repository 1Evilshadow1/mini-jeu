package tn.client.space_invaders.services;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Singleton de logs : centralise les messages du jeu (demarrage, bonus
 * actifs, fin de partie...).
 */
public class GameLogger {

	private static GameLogger instance;

	private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

	private GameLogger() {
	}

	public static GameLogger getInstance() {
		if (instance == null) {
			instance = new GameLogger();
		}
		return instance;
	}

	public void info(String message) {
		log("INFO ", message);
	}

	public void warn(String message) {
		log("WARN ", message);
	}

	public void error(String message) {
		log("ERROR", message);
	}

	private void log(String level, String message) {
		System.out.println("[" + LocalTime.now().format(FORMAT) + "] [" + level + "] " + message);
	}
}
