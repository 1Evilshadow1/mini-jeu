package com.example.mini_jeu.game;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Classement des scores du jeu, stocke en memoire.
 * Les methodes sont synchronisees : le client peut envoyer plusieurs scores
 * en parallele.
 */
@Service
public class LeaderboardService {

	private final List<Score> scores = new ArrayList<>();

	private final int maxEntries;

	public LeaderboardService(GameProperties properties) {
		this.maxEntries = properties.getMaxLeaderboardEntries();
	}

	/** Les meilleurs scores, du plus haut au plus bas. */
	public synchronized List<Score> top() {
		return scores.stream()
				.sorted(Comparator.comparingInt(Score::score).reversed())
				.limit(maxEntries)
				.toList();
	}

	/** Enregistre un score et renvoie sa position dans le classement (1 = meilleur). */
	public synchronized Score submit(String name, int score) {
		Score entry = new Score(name, score, Instant.now());
		scores.add(entry);
		scores.sort(Comparator.comparingInt(Score::score).reversed());
		return entry;
	}

	/** Position d'un score dans le classement (hors de liste = -1). */
	public synchronized int rankOf(int score) {
		int rank = 1;
		for (Score s : scores) {
			if (s.score() > score) {
				rank++;
			}
		}
		return rank;
	}

	public synchronized void clear() {
		scores.clear();
	}

	/** Une entree du classement. */
	public record Score(String name, int score, Instant date) {
	}
}
