package com.example.mini_jeu.game;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration du jeu lue depuis application.properties (prefixe "mini-game").
 * Le client web recupere ces valeurs via /api/game/config pour dimensionner
 * le canvas et afficher l'aide.
 */
@Component
@ConfigurationProperties(prefix = "mini-game")
public class GameProperties {

	private String title = "Space Game - 4 Design Patterns";
	private int width = 600;
	private int height = 550;
	private int playerSpeed = 5;
	private int bulletSpeed = 8;
	private int maxLeaderboardEntries = 10;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getPlayerSpeed() {
		return playerSpeed;
	}

	public void setPlayerSpeed(int playerSpeed) {
		this.playerSpeed = playerSpeed;
	}

	public int getBulletSpeed() {
		return bulletSpeed;
	}

	public void setBulletSpeed(int bulletSpeed) {
		this.bulletSpeed = bulletSpeed;
	}

	public int getMaxLeaderboardEntries() {
		return maxLeaderboardEntries;
	}

	public void setMaxLeaderboardEntries(int maxLeaderboardEntries) {
		this.maxLeaderboardEntries = maxLeaderboardEntries;
	}
}
