package tn.client.space_invaders.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Projectile tire par le joueur ou par un ennemi. */
public class Projectile extends GameObject {

	private final int dy;
	private final boolean enemyShot;
	private boolean active = true;

	public Projectile(int x, int y, int dy, boolean enemyShot) {
		super(x, y, 4, 12);
		this.dy = dy;
		this.enemyShot = enemyShot;
	}

	@Override
	public void update() {
		y += dy;
		if (y < 0 || y > 600) {
			active = false;
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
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

	public int getDy() {
		return dy;
	}
}
