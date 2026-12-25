package tn.client.space_invaders.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Projectile tire par le joueur ou par un ennemi. */
public class Projectile extends GameObject {

	private final int dy;
	private final boolean enemyShot;
	private final boolean piercing;
	private boolean active = true;

	public Projectile(int x, int y, int dy, boolean enemyShot) {
		this(x, y, 4, 12, dy, enemyShot, false);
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
			gc.setFill(Color.RED);
			gc.fillRect(x, y, width, height);
			gc.setFill(Color.WHITE);
			gc.fillRect(x + width * 0.25, y, Math.max(2, width * 0.5), height);
			return;
		}
		gc.setFill(enemyShot ? Color.ORANGERED : Color.YELLOW);
		gc.fillRect(x, y, width, height);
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
