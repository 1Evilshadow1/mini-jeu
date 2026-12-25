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
 * Etudiant tunisien (composant "Concrete" du Decorator Pattern).
 * Toutes les capacites sont exposees sous forme de methodes surchargeables
 * pour que les decorateurs puissent les modifier a l'execution.
 */
public class Player extends GameObject {

	protected final Game game;
	protected int speed = 6;
	protected int hp = 1;
	protected int lastDirection;
	protected boolean facingDown;
	private long slowedUntil;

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
		int moveSpeed = isSlowed() ? Math.max(2, speed / 2) : speed;
		if (game.getInputHandler().isActionActive(GameConfig.Action.LEFT)) {
			x -= moveSpeed;
			lastDirection = -1;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.RIGHT)) {
			x += moveSpeed;
			lastDirection = 1;
		}
		x = clampX(x);
	}

	/** Ralentit temporairement le joueur (au contact d'un lit/oreiller). */
	public void applySlow(long durationMs) {
		this.slowedUntil = Math.max(this.slowedUntil, System.currentTimeMillis() + durationMs);
	}

	public boolean isSlowed() {
		return System.currentTimeMillis() < slowedUntil;
	}

	/** Deplacement supplementaire (utilise par le decorateur Speed Boost). */
	public void boost(int extraSpeed) {
		if (lastDirection != 0) {
			x = clampX(x + lastDirection * extraSpeed);
		}
	}

	private int clampX(int value) {
		return Math.max(14, Math.min(Game.WIDTH - 14 - width, value));
	}

	private int clampY(int value) {
		return Math.max(0, Math.min(Game.HEIGHT - height, value));
	}

	/** Teleporte le joueur vers une position cible (centree sur le curseur). */
	public void teleportTo(int targetCenterX, int targetCenterY) {
		this.x = Math.max(0, Math.min(Game.WIDTH - width, targetCenterX - width / 2));
		this.y = clampY(targetCenterY - height / 2);
	}

	public boolean isFacingDown() {
		return facingDown;
	}

	public void setFacingDown(boolean facingDown) {
		this.facingDown = facingDown;
	}

	public int getShotOriginY() {
		return facingDown ? y + height : y - 16;
	}

	public int getShotDy() {
		return facingDown ? 12 : -12;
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
		return List.of(EntityFactory.createProjectile(x + width / 2 - 2, getShotOriginY(), getShotDy()));
	}

	/** Applique un degat : renvoie true si le joueur perd sa concentration. */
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
		this.facingDown = false;
		this.slowedUntil = 0;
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

	/** Salve automatique generee par une ligne de defense active. */
	public List<Projectile> shootDefenseVolley() {
		return Collections.emptyList();
	}

	@Override
	public void draw(GraphicsContext gc) {
		Assets.drawPlayer(gc, x, y, width, height, facingDown);
	}
}
