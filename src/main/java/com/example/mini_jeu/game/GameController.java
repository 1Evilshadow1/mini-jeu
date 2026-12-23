package com.example.mini_jeu.game;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST du classement et de la configuration du jeu.
 * Le client (canvas) appelle /api/game/config au demarrage et /api/leaderboard
 * quand une partie se termine.
 */
@RestController
@RequestMapping("/api")
public class GameController {

	private final GameProperties properties;

	private final LeaderboardService leaderboard;

	public GameController(GameProperties properties, LeaderboardService leaderboard) {
		this.properties = properties;
		this.leaderboard = leaderboard;
	}

	/** Configuration du jeu : le client s'en sert pour dimensionner le canvas. */
	@GetMapping("/game/config")
	public GameConfig config() {
		return new GameConfig(properties.getTitle(), properties.getWidth(), properties.getHeight(),
				properties.getPlayerSpeed(), properties.getBulletSpeed(), List.of(
						"ENTREE : jouer / rejouer",
						"Fleches : bouger",
						"ESPACE : tirer",
						"1 : double tir",
						"2 : tir puissant"));
	}

	/** Les meilleurs scores. */
	@GetMapping("/leaderboard")
	public List<LeaderboardService.Score> leaderboard() {
		return leaderboard.top();
	}

	/** Enregistre un score et renvoie sa position. */
	@PostMapping("/leaderboard")
	public SubmitResult submit(@RequestBody ScoreRequest request) {
		if (request == null || request.name() == null || request.name().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom du joueur est obligatoire");
		}
		if (request.score() < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le score ne peut pas etre negatif");
		}
		String name = request.name().strip();
		if (name.length() > 20) {
			name = name.substring(0, 20);
		}
		leaderboard.submit(name, request.score());
		return new SubmitResult(name, request.score(), leaderboard.rankOf(request.score()));
	}

	/** Vide le classement (utile pour les tests et la demonstration). */
	@DeleteMapping("/leaderboard")
	public void clear() {
		leaderboard.clear();
	}

	public record GameConfig(String title, int width, int height, int playerSpeed, int bulletSpeed,
			List<String> controls) {
	}

	public record ScoreRequest(String name, int score) {
	}

	public record SubmitResult(String name, int score, int rank) {
	}
}
