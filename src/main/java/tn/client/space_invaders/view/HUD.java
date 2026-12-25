package tn.client.space_invaders.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.patterns.decorator.RapidFireDecorator;
import tn.client.space_invaders.patterns.decorator.ShieldDecorator;
import tn.client.space_invaders.patterns.decorator.SpeedBoostDecorator;
import tn.client.space_invaders.patterns.decorator.TripleShotDecorator;

/** Affichage tete haute : score, niveau, vies et bonus actifs. */
public class HUD {

	public void drawGameHUD(GraphicsContext gc, int score, int level, int lives, PlayerStatus status) {
		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
		gc.setTextAlign(TextAlignment.LEFT);
		gc.fillText("SCORE : " + score, 15, 30);
		gc.fillText("NIVEAU : " + level, 15, 55);
		gc.fillText("VIES : " + lives, 15, 80);

		gc.setTextAlign(TextAlignment.RIGHT);
		gc.fillText("BONUS", Game.WIDTH - 15, 30);
		gc.setFont(Font.font("Consolas", 13));

		int y = 55;
		gc.setFill(Color.CYAN);
		if (status.shield()) {
			gc.fillText("BOUCLIER", Game.WIDTH - 15, y);
			y += 20;
		}
		gc.setFill(Color.ORANGERED);
		if (status.rapidFire()) {
			gc.fillText("TIR RAPIDE", Game.WIDTH - 15, y);
			y += 20;
		}
		gc.setFill(Color.MAGENTA);
		if (status.tripleShot()) {
			gc.fillText("TIR TRIPLE", Game.WIDTH - 15, y);
			y += 20;
		}
		gc.setFill(Color.YELLOW);
		if (status.speedBoost()) {
			gc.fillText("BOOST", Game.WIDTH - 15, y);
			y += 20;
		}
		gc.setFill(Color.VIOLET);
		if (status.teleport()) {
			gc.fillText("TELEPORT (CLIC)", Game.WIDTH - 15, y);
			y += 20;
		}
		gc.setFill(Color.RED);
		if (status.laser()) {
			gc.fillText("LASER", Game.WIDTH - 15, y);
			y += 20;
		}
		gc.setFill(Color.LIMEGREEN);
		if (status.defenseLine()) {
			gc.fillText("LIGNE DEFENSE", Game.WIDTH - 15, y);
		}
	}

	/** Message centre a l'ecran (menu, pause, fin de partie). */
	public void drawMessage(GraphicsContext gc, String title, String subtitle) {
		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(Color.CYAN);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 42));
		gc.fillText(title, Game.WIDTH / 2, Game.HEIGHT / 2 - 20);

		if (subtitle != null) {
			gc.setFill(Color.LIGHTGRAY);
			gc.setFont(Font.font("Consolas", 16));
			gc.fillText(subtitle, Game.WIDTH / 2, Game.HEIGHT / 2 + 20);
		}
		gc.setTextAlign(TextAlignment.LEFT);
	}

	/** Etat des bonus actifs, resume pour le HUD. */
	public record PlayerStatus(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
			boolean teleport, boolean laser, boolean defenseLine) {

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, false, false, false);
		}

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
				boolean teleport) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, teleport, false, false);
		}

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
				boolean teleport, boolean laser, boolean defenseLine) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, teleport, laser, defenseLine);
		}
	}
}
