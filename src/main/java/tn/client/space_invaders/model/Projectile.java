package tn.client.space_invaders.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Projectile tire par l'etudiant (stylo) ou par une distraction. */
public class Projectile extends GameObject {

	private final int dy;
	private final boolean enemyShot;
	private final boolean piercing;
	private boolean active = true;

	public Projectile(int x, int y, int dy, boolean enemyShot) {
		this(x, y, 5, 16, dy, enemyShot, false);
	}

	public Projectile(int x, int y, int width, int height, int dy, boolean enemyShot, boolean piercing) {
		super(x, y, width, height);
		this.dy = dy;
		this.enemyShot = enemyShot;
		this.piercing = piercing;
	}

	@Override
	public void update() {
		y += dy;
		if (y + height < 0 || y > 600) {
			active = false;
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		if (piercing) {
			gc.setFill(Color.web("#E63946"));
			gc.fillRect(x, y, width, height);
			gc.setFill(Color.WHITE);
			gc.fillRect(x + width * 0.25, y, Math.max(2, width * 0.5), height);
			return;
		}
		if (enemyShot) {
			// Projectile ennemi : notification / etincelle rouge-orange.
			gc.setFill(Color.ORANGERED);
			gc.fillOval(x - 1, y, width + 2, height - 4);
			gc.setFill(Color.GOLD);
			gc.fillOval(x + 1, y + 2, Math.max(2, width - 2), 4);
			return;
		}
		// Projectile du joueur : stylo bleu cartoon avec pointe doree.
		gc.save();
		if (dy > 0) {
			gc.translate(0, y * 2 + height);
			gc.scale(1, -1);
		}
		gc.setFill(Color.web("#1D63B8"));
		gc.fillRect(x, y + 5, width, height - 5);
		gc.setFill(Color.WHITE);
		gc.fillRect(x + 1, y + 7, Math.max(1, width - 2), 4);
		double[] tipX = { x + width / 2.0, x - 1, x + width + 1 };
		double[] tipY = { y - 2, y + 5, y + 5 };
		gc.setFill(Color.GOLD);
		gc.fillPolygon(tipX, tipY, 3);
		gc.setFill(Color.NAVY);
		gc.fillOval(x + width / 2.0 - 1, y - 2, 2, 2);
		gc.restore();
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public boolean isEnemyShot() {
		return enemyShot;
	}

	public boolean isPiercing() {
		return piercing;
	}

	public int getDy() {
		return dy;
	}
}
