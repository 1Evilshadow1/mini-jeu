package tn.client.space_invaders.patterns.decorator;

import java.util.Collections;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.model.GameObject;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.factory.EntityFactory;
import tn.client.space_invaders.view.Assets;

/**
 * Joueur de base (composant "Concrete" du Decorator Pattern).
 * Toutes les capacites sont exposees sous forme de methodes surchargeables
 * (createProjectiles, getShootCooldown...) pour que les decorateurs
 * puissent les modifier a l'execution.
 */
public class Player extends GameObject {

	protected final Game game;
	protected int speed = 6;
	protected int hp = 1;
	protected int lastDirection;

	protected long lastShotTime;
	protected long shootCooldown = 450;

	public Player(Game game, int x, int y, int width, int height) {
		super(x, y, width, height);
		this.game = game;
	}

	@Override
	public void update() {
		if (game == null || game.getInputHandler() == null) {
			return;
		}
		lastDirection = 0;
		if (game.getInputHandler().isActionActive(GameConfig.Action.LEFT)) {
			x -= speed;
			lastDirection = -1;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.RIGHT)) {
			x += speed;
			lastDirection = 1;
		}
		x = clampX(x);
	}

	/** Deplacement supplementaire (utilise par le decorateur Speed Boost). */
	public void boost(int extraSpeed) {
		if (lastDirection != 0) {
			x = clampX(x + lastDirection * extraSpeed);
		}
	}

	private int clampX(int value) {
		return Math.max(0, Math.min(Game.WIDTH - width, value));
	}

	/** Tir : respecte le temps de recharge, puis delegue aux decorateurs. */
	public List<Projectile> shoot() {
		long now = System.currentTimeMillis();
		if (now - lastShotTime > getShootCooldown()) {
			lastShotTime = now;
			return createProjectiles();
		}
		return Collections.emptyList();
	}

	public long getShootCooldown() {
		return shootCooldown;
	}

	protected List<Projectile> createProjectiles() {
		return List.of(EntityFactory.createProjectile(x + width / 2 - 2, y - 12));
	}

	/** Applique un degat : renvoie true si le joueur est detruit. */
	public boolean takeHit() {
		hp--;
		return hp <= 0;
	}

	public boolean isAlive() {
		return hp > 0;
	}

	public void resetPosition(int x, int y) {
		this.x = x;
		this.y = y;
		this.hp = 1;
	}

	// ---- Hooks utilises par les decorateurs -------------------------------

	public boolean hasPowerUp(Class<?> type) {
		return false;
	}

	public Player getBasePlayer() {
		return this;
	}

	public Player processExpiration() {
		return this;
	}

	public void refreshPowerUp(Class<?> type) {
		// Rien a rafraichir sur le joueur de base.
	}

	@Override
	public void draw(GraphicsContext gc) {
		Assets.drawPlayer(gc, x, y, width, height);
	}
}
