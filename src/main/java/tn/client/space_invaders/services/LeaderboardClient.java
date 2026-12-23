package tn.client.space_invaders.services;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Envoie le score final au serveur Spring Boot (module "server/") si celui-ci
 * est demarre. Le jeu reste jouable hors ligne : en cas d'echec, l'erreur est
 * simplement journalisee.
 */
public class LeaderboardClient {

	private static final String BASE_URL = "http://localhost:8080";

	private final HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(2))
			.build();

	/** Enregistre un score ; renvoie true si le serveur a repondu. */
	public boolean submit(String name, int score) {
		try {
			String payload = "{\"name\":\"" + escape(name) + "\",\"score\":" + score + "}";
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(BASE_URL + "/api/leaderboard"))
					.timeout(Duration.ofSeconds(3))
					.header("Content-Type", "application/json")
					.POST(HttpRequest.BodyPublishers.ofString(payload))
					.build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() == 200) {
				GameLogger.getInstance().info("Score enregistre sur le serveur : " + response.body());
				return true;
			}
			GameLogger.getInstance().warn("Le serveur a repondu " + response.statusCode());
			return false;
		} catch (Exception e) {
			GameLogger.getInstance().warn("Serveur de classement indisponible (" + e.getMessage() + ")");
			return false;
		}
	}

	private static String escape(String value) {
		return value == null ? "" : value.replace("\\", "").replace("\"", "'");
	}
}
