package tn.client.space_invaders.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import tn.client.space_invaders.core.Game;

/** Fond spatial anime : un champ d'etoiles qui descend lentement. */
public class SpaceBackground {

	private static class Star {
		double x;
		double y;
		final double size;
		final double speed;

		Star(double x, double y, double size, double speed) {
			this.x = x;
			this.y = y;
			this.size = size;
			this.speed = speed;
		}
	}

	private final List<Star> stars = new ArrayList<>();
	private final Random random = new Random();

	public SpaceBackground() {
		for (int i = 0; i < 90; i++) {
			stars.add(new Star(random.nextDouble() * Game.WIDTH, random.nextDouble() * Game.HEIGHT,
					1 + random.nextDouble() * 2, 0.15 + random.nextDouble() * 0.9));
		}
	}

	public void update() {
		for (Star star : stars) {
			star.y += star.speed;
			if (star.y > Game.HEIGHT) {
				star.y = 0;
				star.x = random.nextDouble() * Game.WIDTH;
			}
		}
	}

	public void draw(GraphicsContext gc) {
		gc.setFill(Color.BLACK);
		gc.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

		for (Star star : stars) {
			gc.setFill(star.size > 2 ? Color.WHITE : Color.LIGHTBLUE);
			gc.fillOval(star.x, star.y, star.size, star.size);
		}
	}
}
