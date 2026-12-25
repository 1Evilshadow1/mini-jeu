package tn.client.space_invaders.patterns.composite;

import javafx.scene.canvas.GraphicsContext;
import tn.client.space_invaders.model.GameObject;
import tn.client.space_invaders.view.Assets;

/**
 * Feuille du Composite Pattern : une distraction tunisienne ou un boss.
 * Les types SMALL et BIG sont conserves pour compatibilite.
 */
public class Enemy extends GameObject {

	public enum Type {
		SMALL,
		BIG,
		COFFEE,
		CONTROLLER,
		BED,
		PHONE,
		FOOTBALL,
		BOSS_EXAM,
		BOSS_RATTRAPAGE
	}

	private final Type type;
	private int hp;
	private final int maxHp;

	private int vx;
	private int vy;
	private double phase;

	public Enemy(int x, int y, int width, int height, Type type) {
		super(x, y, width, height);
		this.type = type;
		this.maxHp = defaultHp(type);
		this.hp = this.maxHp;
		this.phase = (x * 0.05) + (y * 0.03);
		if (type == Type.FOOTBALL) {
			this.vx = 3;
			this.vy = 2;
		} else if (type == Type.COFFEE) {
			this.vx = 0;
			this.vy = 2;
		}
	}

	private static int defaultHp(Type type) {
		return switch (type) {
			case BIG -> 3;
			case BED -> 4;
			case BOSS_EXAM -> 18;
			case BOSS_RATTRAPAGE -> 26;
			default -> 1;
		};
	}

	@Override
	public void update() {
		// Le deplacement principal est pilote par EnemyGroup.
	}

	@Override
	public void draw(GraphicsContext gc) {
		Assets.drawEnemy(gc, x, y, width, height, type, hp, maxHp);
	}

	public int getHp() {
		return hp;
	}

	public int getMaxHp() {
		return maxHp;
	}

	public boolean isBoss() {
		return type == Type.BOSS_EXAM || type == Type.BOSS_RATTRAPAGE;
	}

	public boolean isIndependentMover() {
		return type == Type.FOOTBALL;
	}

	public int getVx() {
		return vx;
	}

	public void setVx(int vx) {
		this.vx = vx;
	}

	public int getVy() {
		return vy;
	}

	public void setVy(int vy) {
		this.vy = vy;
	}

	public double getPhase() {
		return phase;
	}

	public void advancePhase(double delta) {
		this.phase += delta;
	}

	/** Applique les degats et renvoie true si l'ennemi est detruit. */
	public boolean takeDamage(int damage) {
		hp -= damage;
		return hp <= 0;
	}

	public Type getType() {
		return type;
	}
}
