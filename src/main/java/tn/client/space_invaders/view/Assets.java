package tn.client.space_invaders.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import tn.client.space_invaders.model.PowerUp;
import tn.client.space_invaders.patterns.composite.Enemy;

/**
 * Dessin des elements du jeu (vaisseau, aliens, bonus). Centralise les
 * formes pour que les vues ne contiennent que de la mise en page.
 */
public class Assets {

	public static final Color PLAYER_COLOR = Color.CYAN;
	public static final Color PLAYER_LIGHT = Color.LIGHTBLUE;
	public static final Color ENEMY_SMALL = Color.LIME;
	public static final Color ENEMY_BIG = Color.MEDIUMVIOLETRED;

	private Assets() {
	}

	/** Vaisseau du joueur. */
	public static void drawPlayer(GraphicsContext gc, int x, int y, int width, int height) {
		drawPlayer(gc, x, y, width, height, false);
	}

	/** Vaisseau du joueur (retourne verticalement s'il tire vers le bas). */
	public static void drawPlayer(GraphicsContext gc, int x, int y, int width, int height, boolean facingDown) {
		gc.save();
		if (facingDown) {
			gc.translate(0, y * 2 + height);
			gc.scale(1, -1);
		}
		gc.setFill(PLAYER_COLOR);
		gc.fillRect(x + width * 0.35, y + height * 0.3, width * 0.3, height * 0.55);

		gc.setFill(PLAYER_LIGHT);
		double[] cockpitX = { x + width * 0.5, x + width * 0.38, x + width * 0.62 };
		double[] cockpitY = { y, y + height * 0.35, y + height * 0.35 };
		gc.fillPolygon(cockpitX, cockpitY, 3);

		gc.setFill(Color.DARKBLUE);
		gc.fillOval(x + width * 0.44, y + height * 0.12, width * 0.12, height * 0.2);

		gc.setFill(Color.DEEPSKYBLUE);
		double[] leftWingX = { x, x + width * 0.35, x + width * 0.35, x + width * 0.12 };
		double[] leftWingY = { y + height * 0.6, y + height * 0.4, y + height * 0.7, y + height * 0.85 };
		gc.fillPolygon(leftWingX, leftWingY, 4);

		double[] rightWingX = { x + width, x + width * 0.65, x + width * 0.65, x + width * 0.88 };
		double[] rightWingY = { y + height * 0.6, y + height * 0.4, y + height * 0.7, y + height * 0.85 };
		gc.fillPolygon(rightWingX, rightWingY, 4);

		gc.setFill(Color.ORANGE);
		gc.fillOval(x + width * 0.18, y + height * 0.92, width * 0.14, height * 0.1);
		gc.fillOval(x + width * 0.68, y + height * 0.92, width * 0.14, height * 0.1);
		gc.restore();
	}

	/** Cible de teleportation affichee a la position du curseur. */
	public static void drawTeleportTarget(GraphicsContext gc, int x, int y) {
		gc.save();
		gc.setStroke(Color.VIOLET);
		gc.setLineWidth(1.5);
		gc.strokeOval(x - 14, y - 14, 28, 28);
		gc.strokeLine(x - 20, y, x - 8, y);
		gc.strokeLine(x + 8, y, x + 20, y);
		gc.strokeLine(x, y - 20, x, y - 8);
		gc.strokeLine(x, y + 8, x, y + 20);
		gc.restore();
	}

	/** Alien : les petits sont verts, les gros violets avec des points de vie. */
	public static void drawEnemy(GraphicsContext gc, int x, int y, int width, int height, Enemy.Type type,
			int hp) {
		Color color = type == Enemy.Type.BIG ? ENEMY_BIG : ENEMY_SMALL;

		gc.setFill(color);
		gc.fillOval(x + width * 0.15, y, width * 0.7, height * 0.45);

		gc.fillRect(x, y + height * 0.35, width, height * 0.35);

		gc.setFill(Color.BLACK);
		gc.fillOval(x + width * 0.25, y + height * 0.12, width * 0.15, height * 0.25);
		gc.fillOval(x + width * 0.6, y + height * 0.12, width * 0.15, height * 0.25);

		gc.setFill(color);
		gc.fillRect(x + width * 0.2, y + height * 0.68, width * 0.16, height * 0.3);
		gc.fillRect(x + width * 0.64, y + height * 0.68, width * 0.16, height * 0.3);

		if (type == Enemy.Type.BIG) {
			gc.setFill(Color.WHITE);
			gc.setFont(javafx.scene.text.Font.font("Consolas", 11));
			gc.fillText(String.valueOf(hp), x + width / 2 - 4, y + height * 0.55);
		}
	}

	/** Bonus : disque colore avec une icone selon le type. */
	public static void drawPowerUp(GraphicsContext gc, int x, int y, int width, int height,
			PowerUp.PowerUpType type) {
		Color color = PowerUp.colorOf(type);

		gc.setFill(color);
		gc.fillOval(x, y, width, height);
		gc.setStroke(Color.WHITE);
		gc.setLineWidth(2);
		gc.strokeOval(x, y, width, height);

		gc.setFill(Color.WHITE);
		switch (type) {
			case RAPID_FIRE -> gc.fillRect(x + width * 0.42, y + height * 0.2, width * 0.16, height * 0.6);
			case SHIELD -> {
				gc.setStroke(Color.WHITE);
				gc.strokeOval(x + width * 0.3, y + height * 0.3, width * 0.4, height * 0.4);
			}
			case TRIPLE_SHOT -> {
				gc.fillRect(x + width * 0.18, y + height * 0.35, width * 0.12, height * 0.35);
				gc.fillRect(x + width * 0.44, y + height * 0.35, width * 0.12, height * 0.35);
				gc.fillRect(x + width * 0.7, y + height * 0.35, width * 0.12, height * 0.35);
			}
			case SPEED_BOOST -> {
				double[] arrowX = { x + width * 0.5, x + width * 0.25, x + width * 0.75 };
				double[] arrowY = { y + height * 0.2, y + height * 0.6, y + height * 0.6 };
				gc.fillPolygon(arrowX, arrowY, 3);
			}
			case TELEPORT -> {
				gc.setStroke(Color.WHITE);
				gc.strokeOval(x + width * 0.22, y + height * 0.22, width * 0.56, height * 0.56);
				gc.fillOval(x + width * 0.4, y + height * 0.4, width * 0.2, height * 0.2);
			}
			case LASER -> {
				gc.fillRect(x + width * 0.42, y + height * 0.14, width * 0.16, height * 0.72);
				gc.setStroke(Color.WHITE);
				gc.strokeLine(x + width * 0.28, y + height * 0.35, x + width * 0.72, y + height * 0.35);
			}
			case DEFENSE_LINE -> {
				gc.setStroke(Color.WHITE);
				gc.strokeLine(x + width * 0.15, y + height * 0.58, x + width * 0.85, y + height * 0.58);
				gc.fillOval(x + width * 0.18, y + height * 0.42, width * 0.18, height * 0.24);
				gc.fillOval(x + width * 0.41, y + height * 0.42, width * 0.18, height * 0.24);
				gc.fillOval(x + width * 0.64, y + height * 0.42, width * 0.18, height * 0.24);
			}
		}
	}
}
