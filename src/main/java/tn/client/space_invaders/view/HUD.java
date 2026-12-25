package tn.client.space_invaders.view;

import java.util.Locale;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;

/** Affichage tete haute de "Revision Impossible" : Moyenne /20, Concentration et bonus. */
public class HUD {

	/** Convertit le score en moyenne sur 20 (plafonnee a 20.00). */
	public static double computeMoyenne(int score) {
		return Math.min(20.0, Math.max(0.0, score / 450.0));
	}

	public static String formatMoyenne(int score) {
		return String.format(Locale.US, "%.2f / 20", computeMoyenne(score));
	}

	public void drawGameHUD(GraphicsContext gc, int score, int level, int lives, PlayerStatus status) {
		gc.setFill(Color.rgb(10, 26, 48, 0.55));
		gc.fillRoundRect(16, 10, 210, 82, 10, 10);

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 15));
		gc.setTextAlign(TextAlignment.LEFT);
		gc.fillText("MOYENNE : " + formatMoyenne(score), 26, 32);
		gc.fillText("NIVEAU  : " + level, 26, 56);
		gc.fillText("CONCENTRATION : " + lives, 26, 80);

		gc.setTextAlign(TextAlignment.RIGHT);
		gc.setFill(Color.GOLD);
		gc.fillText("BONUS", Game.WIDTH - 22, 30);
		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));

		int y = 52;
		gc.setFill(Color.web("#00B4D8"));
		if (status.shield()) {
			gc.fillText("SIDI MEHREZ", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.ORANGERED);
		if (status.rapidFire()) {
			gc.fillText("TIR RAPIDE", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.MAGENTA);
		if (status.tripleShot()) {
			gc.fillText("TIR TRIPLE", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.YELLOW);
		if (status.speedBoost()) {
			gc.fillText("BOOST", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.VIOLET);
		if (status.teleport()) {
			gc.fillText("TELEPORT (CLIC)", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.web("#FF6B6B"));
		if (status.laser()) {
			gc.fillText("LASER", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.LIMEGREEN);
		if (status.defenseLine()) {
			gc.fillText("LIGNE DEFENSE", Game.WIDTH - 22, y);
			y += 18;
		}
		gc.setFill(Color.web("#2EC4B6"));
		if (status.diploma()) {
			gc.fillText("DIPLOME x2", Game.WIDTH - 22, y);
		}
		gc.setTextAlign(TextAlignment.LEFT);
	}

	/** Petit message ephemere en dialecte tunisien affiche au milieu-haut. */
	public void drawToast(GraphicsContext gc, String message) {
		if (message == null || message.isEmpty()) {
			return;
		}
		gc.save();
		gc.setFill(Color.rgb(196, 30, 58, 0.85));
		gc.fillRoundRect(Game.WIDTH / 2.0 - 160, 16, 320, 32, 16, 16);
		gc.setStroke(Color.GOLD);
		gc.setLineWidth(1.5);
		gc.strokeRoundRect(Game.WIDTH / 2.0 - 160, 16, 320, 32, 16, 16);
		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
		gc.setTextAlign(TextAlignment.CENTER);
		gc.fillText(message, Game.WIDTH / 2.0, 37);
		gc.restore();
	}

	/** Message centre a l'ecran (menu, pause, fin de partie). */
	public void drawMessage(GraphicsContext gc, String title, String subtitle) {
		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(Color.rgb(10, 26, 48, 0.65));
		gc.fillRoundRect(Game.WIDTH / 2.0 - 270, Game.HEIGHT / 2.0 - 80, 540, 160, 18, 18);

		gc.setFill(Color.GOLD);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 42));
		gc.fillText(title, Game.WIDTH / 2.0, Game.HEIGHT / 2.0 - 18);

		if (subtitle != null) {
			gc.setFill(Color.WHITE);
			gc.setFont(Font.font("Consolas", 16));
			gc.fillText(subtitle, Game.WIDTH / 2.0, Game.HEIGHT / 2.0 + 24);
		}
		gc.setTextAlign(TextAlignment.LEFT);
	}

	/** Etat des bonus actifs, resume pour le HUD. */
	public record PlayerStatus(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
			boolean teleport, boolean laser, boolean defenseLine, boolean diploma) {

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, false, false, false, false);
		}

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
				boolean teleport) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, teleport, false, false, false);
		}

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
				boolean teleport, boolean laser, boolean defenseLine) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, teleport, laser, defenseLine, false);
		}

		public static PlayerStatus of(boolean shield, boolean rapidFire, boolean tripleShot, boolean speedBoost,
				boolean teleport, boolean laser, boolean defenseLine, boolean diploma) {
			return new PlayerStatus(shield, rapidFire, tripleShot, speedBoost, teleport, laser, defenseLine, diploma);
		}
	}
}
