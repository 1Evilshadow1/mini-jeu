package tn.client.space_invaders.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.model.PowerUp;
import tn.client.space_invaders.patterns.composite.Enemy;

/**
 * Dessin 2D cartoon des elements de "Revision Impossible" (etudiant a la
 * chechia rouge, distractions tunisiennes, boss et bonus).
 * Chaque methode peut etre facilement remplacee par une image PNG.
 */
public class Assets {

	public static final Color PLAYER_COLOR = Color.web("#C41E3A"); // Chechia rouge
	public static final Color PLAYER_LIGHT = Color.web("#F4EBD0"); // Jebba claire
	public static final Color ENEMY_SMALL = Color.web("#6F4E37"); // Kahwa
	public static final Color ENEMY_BIG = Color.web("#7B2CBF"); // Boss / gros

	private Assets() {
	}

	/** Joueur (par defaut oriente vers le haut). */
	public static void drawPlayer(GraphicsContext gc, int x, int y, int width, int height) {
		drawPlayer(gc, x, y, width, height, false);
	}

	/** Etudiant tunisien 2D cartoon portant une chechia rouge et tenant un stylo. */
	public static void drawPlayer(GraphicsContext gc, int x, int y, int width, int height, boolean facingDown) {
		gc.save();
		if (facingDown) {
			gc.translate(0, y * 2 + height);
			gc.scale(1, -1);
		}
		double cx = x + width * 0.5;

		// Corps (jebba beige claire)
		gc.setFill(PLAYER_LIGHT);
		gc.fillRoundRect(x + width * 0.2, y + height * 0.44, width * 0.6, height * 0.52, 10, 10);
		gc.setStroke(Color.web("#2B2D42"));
		gc.setLineWidth(1.5);
		gc.strokeRoundRect(x + width * 0.2, y + height * 0.44, width * 0.6, height * 0.52, 10, 10);

		// Broderie bleue tunisienne
		gc.setFill(Color.web("#1D63B8"));
		gc.fillRect(cx - 3, y + height * 0.47, 6, height * 0.26);

		// Cahier de revision a gauche
		gc.setFill(Color.web("#1D63B8"));
		gc.fillRoundRect(x + width * 0.02, y + height * 0.48, width * 0.2, height * 0.28, 3, 3);
		gc.setFill(Color.WHITE);
		gc.fillRect(x + width * 0.05, y + height * 0.52, width * 0.14, height * 0.05);

		// Stylo brandi a droite
		gc.setFill(Color.ROYALBLUE);
		gc.fillRect(x + width * 0.8, y + height * 0.16, 4.5, height * 0.34);
		gc.setFill(Color.GOLD);
		double[] tipX = { x + width * 0.822, x + width * 0.78, x + width * 0.865 };
		double[] tipY = { y + height * 0.05, y + height * 0.16, y + height * 0.16 };
		gc.fillPolygon(tipX, tipY, 3);

		// Visage
		gc.setFill(Color.web("#E8BE9E"));
		gc.fillOval(x + width * 0.24, y + height * 0.16, width * 0.52, height * 0.38);
		gc.setStroke(Color.web("#2B2D42"));
		gc.strokeOval(x + width * 0.24, y + height * 0.16, width * 0.52, height * 0.38);

		// Yeux et sourire
		gc.setFill(Color.web("#1B1F3B"));
		gc.fillOval(x + width * 0.37, y + height * 0.29, 4, 4);
		gc.fillOval(x + width * 0.55, y + height * 0.29, 4, 4);
		gc.setStroke(Color.web("#8D4F3E"));
		gc.setLineWidth(1.2);
		gc.strokeArc(cx - 5, y + height * 0.33, 10, 7, 200, 140, ArcType.OPEN);

		// Chechia rouge emblematique
		gc.setFill(PLAYER_COLOR);
		gc.fillRoundRect(x + width * 0.22, y + height * 0.04, width * 0.56, height * 0.2, 8, 8);
		gc.setStroke(Color.web("#7A0E22"));
		gc.setLineWidth(1.4);
		gc.strokeRoundRect(x + width * 0.22, y + height * 0.04, width * 0.56, height * 0.2, 8, 8);

		// Fleur de jasmin blanc sur l'oreille
		gc.setFill(Color.WHITE);
		gc.fillOval(x + width * 0.72, y + height * 0.14, 7, 7);
		gc.setFill(Color.GOLD);
		gc.fillOval(x + width * 0.745, y + height * 0.165, 2, 2);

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

	/** Overload historique conserve pour compatibilite. */
	public static void drawEnemy(GraphicsContext gc, int x, int y, int width, int height, Enemy.Type type, int hp) {
		drawEnemy(gc, x, y, width, height, type, hp, hp);
	}

	/** Dessin 2D cartoon des distractions tunisiennes et des boss. */
	public static void drawEnemy(GraphicsContext gc, int x, int y, int width, int height, Enemy.Type type,
			int hp, int maxHp) {
		gc.save();
		switch (type) {
			case COFFEE -> drawCoffee(gc, x, y, width, height);
			case CONTROLLER -> drawController(gc, x, y, width, height);
			case BED -> drawBed(gc, x, y, width, height, hp);
			case PHONE -> drawPhone(gc, x, y, width, height);
			case FOOTBALL -> drawFootball(gc, x, y, width, height);
			case BOSS_EXAM -> drawBoss(gc, x, y, width, height, "L'EXAMEN", Color.web("#9B2226"), hp, maxHp);
			case BOSS_RATTRAPAGE -> drawBoss(gc, x, y, width, height, "LE RATTRAPAGE", Color.web("#5A189A"), hp, maxHp);
			case BIG -> drawBed(gc, x, y, width, height, hp);
			case SMALL -> drawCoffee(gc, x, y, width, height);
		}
		gc.restore();
	}

	private static void drawCoffee(GraphicsContext gc, int x, int y, int w, int h) {
		// Vapeur
		gc.setStroke(Color.rgb(255, 255, 255, 0.75));
		gc.setLineWidth(1.5);
		gc.strokeLine(x + w * 0.35, y + h * 0.22, x + w * 0.4, y + 2);
		gc.strokeLine(x + w * 0.6, y + h * 0.22, x + w * 0.65, y + 2);
		// Tasse blanche cartoon
		gc.setFill(Color.web("#FFFDF7"));
		gc.fillRoundRect(x + w * 0.16, y + h * 0.28, w * 0.62, h * 0.58, 8, 8);
		gc.setStroke(Color.web("#3D2B1F"));
		gc.setLineWidth(1.5);
		gc.strokeRoundRect(x + w * 0.16, y + h * 0.28, w * 0.62, h * 0.58, 8, 8);
		// Anse
		gc.strokeArc(x + w * 0.68, y + h * 0.38, w * 0.22, h * 0.32, 270, 180, ArcType.OPEN);
		// Cafe sombre
		gc.setFill(Color.web("#4A2C2A"));
		gc.fillOval(x + w * 0.2, y + h * 0.24, w * 0.54, h * 0.18);
		// Soucoupe
		gc.setFill(Color.web("#1D63B8"));
		gc.fillOval(x + w * 0.08, y + h * 0.8, w * 0.78, h * 0.16);
	}

	private static void drawController(GraphicsContext gc, int x, int y, int w, int h) {
		gc.setFill(Color.web("#3A506B"));
		gc.fillRoundRect(x + 2, y + h * 0.2, w - 4, h * 0.6, 14, 14);
		gc.setStroke(Color.WHITE);
		gc.setLineWidth(1.4);
		gc.strokeRoundRect(x + 2, y + h * 0.2, w - 4, h * 0.6, 14, 14);
		// Croix directionnelle
		gc.setFill(Color.LIGHTGRAY);
		gc.fillRect(x + w * 0.2, y + h * 0.36, 4, h * 0.28);
		gc.fillRect(x + w * 0.12, y + h * 0.45, w * 0.22, 4);
		// Boutons colores
		gc.setFill(Color.web("#FF4D6D"));
		gc.fillOval(x + w * 0.72, y + h * 0.36, 6, 6);
		gc.setFill(Color.web("#52B788"));
		gc.fillOval(x + w * 0.62, y + h * 0.48, 6, 6);
		gc.setFill(Color.GOLD);
		gc.fillOval(x + w * 0.8, y + h * 0.48, 6, 6);
	}

	private static void drawBed(GraphicsContext gc, int x, int y, int w, int h, int hp) {
		// Cadre bois
		gc.setFill(Color.web("#8D5524"));
		gc.fillRoundRect(x, y + h * 0.45, w, h * 0.5, 5, 5);
		// Couverture bleue
		gc.setFill(Color.web("#1D63B8"));
		gc.fillRoundRect(x + 3, y + h * 0.28, w - 6, h * 0.48, 6, 6);
		gc.setStroke(Color.WHITE);
		gc.setLineWidth(1.2);
		gc.strokeRoundRect(x + 3, y + h * 0.28, w - 6, h * 0.48, 6, 6);
		// Oreiller moelleux blanc
		gc.setFill(Color.web("#FFF8E7"));
		gc.fillRoundRect(x + 4, y + h * 0.12, w * 0.36, h * 0.28, 6, 6);
		// Zzz
		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
		gc.setTextAlign(TextAlignment.CENTER);
		gc.fillText(String.valueOf(hp), x + w * 0.65, y + h * 0.58);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	private static void drawPhone(GraphicsContext gc, int x, int y, int w, int h) {
		double pw = w * 0.62;
		double px = x + (w - pw) / 2.0;
		gc.setFill(Color.web("#1B263B"));
		gc.fillRoundRect(px, y + 1, pw, h - 2, 6, 6);
		gc.setStroke(Color.WHITE);
		gc.setLineWidth(1.3);
		gc.strokeRoundRect(px, y + 1, pw, h - 2, 6, 6);
		// Ecran lumineux
		gc.setFill(Color.web("#4CC9F0"));
		gc.fillRect(px + 3, y + 6, pw - 6, h - 14);
		// Badge notification rouge "!"
		gc.setFill(Color.web("#E63946"));
		gc.fillOval(px + pw - 9, y - 1, 13, 13);
		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("Arial", FontWeight.BOLD, 9));
		gc.fillText("!", px + pw - 4, y + 9);
	}

	private static void drawFootball(GraphicsContext gc, int x, int y, int w, int h) {
		gc.setFill(Color.WHITE);
		gc.fillOval(x, y, w, h);
		gc.setStroke(Color.web("#1B1F3B"));
		gc.setLineWidth(1.6);
		gc.strokeOval(x, y, w, h);
		// Pentagone noir central
		double cx = x + w / 2.0;
		double cy = y + h / 2.0;
		gc.setFill(Color.web("#1B1F3B"));
		double r = Math.min(w, h) * 0.22;
		double[] px = { cx, cx + r, cx + r * 0.6, cx - r * 0.6, cx - r };
		double[] py = { cy - r, cy - r * 0.2, cy + r * 0.8, cy + r * 0.8, cy - r * 0.2 };
		gc.fillPolygon(px, py, 5);
		// Petites taches sur les bords
		gc.fillOval(x + 4, cy - 3, 5, 5);
		gc.fillOval(x + w - 9, cy - 3, 5, 5);
	}

	private static void drawBoss(GraphicsContext gc, int x, int y, int w, int h, String label,
			Color color, int hp, int maxHp) {
		// Feuille d'examen geante en colere
		gc.setFill(Color.web("#FFFDF7"));
		gc.fillRoundRect(x, y, w, h, 10, 10);
		gc.setStroke(color);
		gc.setLineWidth(3.5);
		gc.strokeRoundRect(x, y, w, h, 10, 10);

		// Bandeau titre
		gc.setFill(color);
		gc.fillRoundRect(x + 3, y + 3, w - 6, 22, 6, 6);
		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
		gc.setTextAlign(TextAlignment.CENTER);
		gc.fillText(label, x + w / 2.0, y + 18);

		// Yeux severes
		gc.setFill(Color.web("#1B1F3B"));
		gc.fillOval(x + w * 0.3, y + 33, 10, 10);
		gc.fillOval(x + w * 0.62, y + 33, 10, 10);
		gc.setStroke(color);
		gc.setLineWidth(2.2);
		gc.strokeLine(x + w * 0.26, y + 30, x + w * 0.4, y + 34);
		gc.strokeLine(x + w * 0.72, y + 30, x + w * 0.58, y + 34);

		// Bouche + barre de vie
		gc.strokeArc(x + w * 0.42, y + 48, w * 0.16, 12, 20, 140, ArcType.OPEN);

		double ratio = maxHp > 0 ? Math.max(0, (double) hp / maxHp) : 0;
		gc.setFill(Color.rgb(0, 0, 0, 0.5));
		gc.fillRoundRect(x + 12, y - 13, w - 24, 8, 4, 4);
		gc.setFill(ratio > 0.4 ? Color.LIMEGREEN : Color.ORANGERED);
		gc.fillRoundRect(x + 12, y - 13, (w - 24) * ratio, 8, 4, 4);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	/** Bonus : disque colore cartoon avec une icone lisible selon le type. */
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
				// Bouclier Sidi Mehrez (aura + symbole protecteur)
				gc.setStroke(Color.GOLD);
				gc.setLineWidth(2);
				gc.strokeOval(x + width * 0.24, y + height * 0.24, width * 0.52, height * 0.52);
				gc.setFill(Color.WHITE);
				gc.fillOval(x + width * 0.42, y + height * 0.42, width * 0.16, height * 0.16);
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
			case DA3WET_EL_OMM -> {
				// Etoile / croissant de lumiere
				gc.setFill(Color.WHITE);
				gc.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
				gc.setTextAlign(TextAlignment.CENTER);
				gc.fillText("★", x + width / 2.0, y + height * 0.68);
				gc.setTextAlign(TextAlignment.LEFT);
			}
			case DIPLOMA -> {
				// Parchemin diplome "x2"
				gc.setFill(Color.WHITE);
				gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
				gc.setTextAlign(TextAlignment.CENTER);
				gc.fillText("x2", x + width / 2.0, y + height * 0.65);
				gc.setTextAlign(TextAlignment.LEFT);
			}
		}
	}
}
