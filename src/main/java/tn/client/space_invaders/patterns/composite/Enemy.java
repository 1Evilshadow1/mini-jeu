package tn.client.space_invaders.patterns.composite;

import tn.client.space_invaders.model.GameObject;
import tn.client.space_invaders.view.Assets;
import javafx.scene.canvas.GraphicsContext;

/**
 * Feuille du Composite Pattern : un ennemi concret.
 * Les petits ennemis ont 1 point de vie, les gros 3.
 */
public class Enemy extends GameObject {

	public enum Type {
		SMALL, BIG
	}

	private final Type type;
	private int hp;

	public Enemy(int x, int y, int width, int height, Type type) {
		super(x, y, width, height);
		this.type = type;
		this.hp = type == Type.BIG ? 3 : 1;
	}

	@Override
	public void update() {
		// Le deplacement de l'ennemi est pilote par le composite (EnemyGroup).
	}

	@Override
	public void draw(GraphicsContext gc) {
		Assets.drawEnemy(gc, x, y, width, height, type, hp);
	}

	public int getHp() {
		return hp;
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
