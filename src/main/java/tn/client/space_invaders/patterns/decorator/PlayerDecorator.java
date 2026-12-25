package tn.client.space_invaders.patterns.decorator;

import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.services.GameLogger;

/**
 * Decorateur abstrait : il enveloppe un joueur et lui ajoute une capacite
 * temporaire (8 secondes par defaut) sans modifier la classe Player.
 */
public abstract class PlayerDecorator extends Player {

	protected Player decoratedPlayer;
	protected long startTime;
	protected long duration = 8000;

	protected PlayerDecorator(Player decoratedPlayer) {
		super(decoratedPlayer.game, decoratedPlayer.getX(), decoratedPlayer.getY(),
				decoratedPlayer.getWidth(), decoratedPlayer.getHeight());
		this.decoratedPlayer = decoratedPlayer;
		this.startTime = System.currentTimeMillis();
	}

	@Override
	public void update() {
		decoratedPlayer.update();
	}

	/** La position reelle est celle du joueur decore. */
	@Override
	public int getX() {
		return decoratedPlayer.getX();
	}

	@Override
	public int getY() {
		return decoratedPlayer.getY();
	}

	@Override
	public int getWidth() {
		return decoratedPlayer.getWidth();
	}

	@Override
	public int getHeight() {
		return decoratedPlayer.getHeight();
	}

	@Override
	public void setX(int x) {
		decoratedPlayer.setX(x);
	}

	@Override
	public void setY(int y) {
		decoratedPlayer.setY(y);
	}

	/** Retire le decorateur une fois sa duree ecoulee. */
	@Override
	public Player processExpiration() {
		if (System.currentTimeMillis() - startTime > duration) {
			GameLogger.getInstance().info("Bonus expire : " + getClass().getSimpleName());
			return decoratedPlayer.processExpiration();
		}
		decoratedPlayer = decoratedPlayer.processExpiration();
		return this;
	}

	@Override
	public void refreshPowerUp(Class<?> type) {
		if (type.isInstance(this)) {
			startTime = System.currentTimeMillis();
			GameLogger.getInstance().info("Timer reinitialise pour : " + type.getSimpleName());
		} else {
			decoratedPlayer.refreshPowerUp(type);
		}
	}

	@Override
	public boolean hasPowerUp(Class<?> type) {
		return type.isInstance(this) || decoratedPlayer.hasPowerUp(type);
	}

	@Override
	public Player getBasePlayer() {
		return decoratedPlayer.getBasePlayer();
	}

	@Override
	public boolean takeHit() {
		return decoratedPlayer.takeHit();
	}

	@Override
	public boolean isAlive() {
		return decoratedPlayer.isAlive();
	}

	@Override
	public void resetPosition(int x, int y) {
		decoratedPlayer.resetPosition(x, y);
	}

	@Override
	public void teleportTo(int targetCenterX, int targetCenterY) {
		decoratedPlayer.teleportTo(targetCenterX, targetCenterY);
	}

	@Override
	public boolean isFacingDown() {
		return decoratedPlayer.isFacingDown();
	}

	@Override
	public void setFacingDown(boolean facingDown) {
		decoratedPlayer.setFacingDown(facingDown);
	}

	@Override
	public int getShotOriginY() {
		return decoratedPlayer.getShotOriginY();
	}

	@Override
	public int getShotDy() {
		return decoratedPlayer.getShotDy();
	}

	@Override
	public void applySlow(long durationMs) {
		decoratedPlayer.applySlow(durationMs);
	}

	@Override
	public boolean isSlowed() {
		return decoratedPlayer.isSlowed();
	}

	@Override
	public long getShootCooldown() {
		return decoratedPlayer.getShootCooldown();
	}

	@Override
	protected List<Projectile> createProjectiles() {
		return decoratedPlayer.createProjectiles();
	}

	@Override
	public List<Projectile> shootDefenseVolley() {
		return decoratedPlayer.shootDefenseVolley();
	}

	@Override
	public void draw(GraphicsContext gc) {
		decoratedPlayer.draw(gc);
	}
}
