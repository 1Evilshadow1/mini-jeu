package tn.client.space_invaders.view;

import java.io.InputStream;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import tn.client.space_invaders.core.Game;

/**
 * Fond anime inspire de la Tunisie (Sidi Bou Said, medina de Tunis et
 * motifs de carreaux traditionnels), avec un voile sobre pour garder une
 * excellente lisibilite des entites.
 */
public class SpaceBackground {

	private static final String BG_RESOURCE = "/tn/client/space_invaders/images/sidi_bou_said.jpg";
	private static final double TILE_SIZE = 32;

	private Image sidiBouSaid;
	private double scrollY;

	public SpaceBackground() {
		try (InputStream stream = getClass().getResourceAsStream(BG_RESOURCE)) {
			if (stream != null) {
				sidiBouSaid = new Image(stream);
			}
		} catch (Exception ignored) {
			sidiBouSaid = null;
		}
	}

	public void update() {
		scrollY = (scrollY + 0.45) % (TILE_SIZE * 2);
	}

	public void draw(GraphicsContext gc) {
		if (sidiBouSaid != null && !sidiBouSaid.isError()) {
			drawParallaxImage(gc);
		} else {
			drawFallbackMedina(gc);
		}

		// Voile leger bleu nuit pour assurer un bon contraste avec le jeu.
		gc.setFill(Color.rgb(12, 34, 62, 0.42));
		gc.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

		// Frises laterales discretes inspirees des carreaux tunisiens (faience).
		drawTileBorder(gc, 0);
		drawTileBorder(gc, Game.WIDTH - 14);
	}

	private void drawParallaxImage(GraphicsContext gc) {
		double imgW = sidiBouSaid.getWidth();
		double imgH = sidiBouSaid.getHeight();
		if (imgW <= 0 || imgH <= 0) {
			drawFallbackMedina(gc);
			return;
		}
		// Ajuste en mode "cover" avec un tres leger defilement vertical.
		double scale = Math.max(Game.WIDTH / imgW, (Game.HEIGHT + 40) / imgH);
		double drawW = imgW * scale;
		double drawH = imgH * scale;
		double offsetX = (Game.WIDTH - drawW) / 2.0;
		double wave = Math.sin(scrollY * 0.049) * 14.0;
		double offsetY = (Game.HEIGHT - drawH) / 2.0 + wave;
		gc.drawImage(sidiBouSaid, offsetX, offsetY, drawW, drawH);
	}

	private void drawFallbackMedina(GraphicsContext gc) {
		gc.setFill(Color.rgb(120, 185, 232));
		gc.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

		// Silhouettes blanches et bleues de Sidi Bou Said.
		gc.setFill(Color.rgb(245, 245, 240));
		gc.fillRect(0, 420, 220, 180);
		gc.fillRect(580, 400, 220, 200);
		gc.fillRect(200, 470, 400, 130);

		gc.setFill(Color.rgb(34, 112, 184));
		gc.fillOval(50, 460, 46, 80);
		gc.fillOval(680, 440, 52, 90);
	}

	private void drawTileBorder(GraphicsContext gc, double x) {
		double offset = scrollY % TILE_SIZE;
		for (double y = -TILE_SIZE + offset; y < Game.HEIGHT + TILE_SIZE; y += TILE_SIZE) {
			gc.setFill(Color.rgb(245, 248, 252, 0.35));
			gc.fillRect(x, y, 14, TILE_SIZE);

			gc.setFill(Color.rgb(24, 96, 172, 0.62));
			double[] dx = { x + 7, x + 13, x + 7, x + 1 };
			double[] dy = { y + 4, y + TILE_SIZE / 2, y + TILE_SIZE - 4, y + TILE_SIZE / 2 };
			gc.fillPolygon(dx, dy, 4);

			gc.setFill(Color.rgb(235, 192, 66, 0.55));
			gc.fillOval(x + 5, y + TILE_SIZE / 2 - 2, 4, 4);
		}
	}
}
