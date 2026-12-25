package tn.client.space_invaders.patterns.composite;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.model.GameComponent;
import tn.client.space_invaders.model.GameObject;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.factory.EntityFactory;

/**
 * Noeud composite : une escouade d'ennemis manipulee comme un seul objet.
 * L'escalade descend quand le groupe atteint un bord de l'ecran.
 */
public class EnemyGroup implements GameComponent {

	private final List<GameComponent> children = new ArrayList<>();
	private final Random random = new Random();

	private int direction = 1;
	private int speed = 1;
	private int dropAmount = 18;

	public void add(GameComponent component) {
		children.add(component);
	}

	public void remove(GameComponent component) {
		children.remove(component);
	}

	public int size() {
		return children.size();
	}

	@Override
	public void update() {
		boolean hitWall = false;

		for (GameComponent child : children) {
			if (child instanceof GameObject enemy) {
				enemy.setX(enemy.getX() + speed * direction);
				if (enemy.getX() <= 0 || enemy.getX() + enemy.getWidth() >= Game.WIDTH) {
					hitWall = true;
				}
			}
		}

		if (hitWall) {
			direction *= -1;
			for (GameComponent child : children) {
				if (child instanceof GameObject enemy) {
					enemy.setY(enemy.getY() + dropAmount);
					enemy.setX(enemy.getX() + speed * direction);
				}
			}
		}
	}

	/**
	 * Verifie la collision avec un projectile : retire l'ennemi touche et
	 * renvoie true si le projectile a atteint sa cible.
	 */
	public boolean checkCollision(Projectile projectile) {
		Iterator<GameComponent> iterator = children.iterator();
		while (iterator.hasNext()) {
			GameComponent child = iterator.next();
			if (!(child instanceof GameObject enemy)) {
				continue;
			}
			if (projectile.getX() < enemy.getX() + enemy.getWidth()
					&& projectile.getX() + projectile.getWidth() > enemy.getX()
					&& projectile.getY() < enemy.getY() + enemy.getHeight()
					&& projectile.getY() + projectile.getHeight() > enemy.getY()) {

				if (child instanceof Enemy foe && !foe.takeDamage(1)) {
					// L'ennemi est touche mais resiste : le projectile est consomme.
					return true;
				}
				iterator.remove();
				return true;
			}
		}
		return false;
	}

	/** Tir d'un ennemi choisi au hasard dans la formation. */
	public Projectile shootRandom() {
		if (children.isEmpty()) {
			return null;
		}
		GameComponent shooter = children.get(random.nextInt(children.size()));
		if (shooter instanceof GameObject enemy) {
			return EntityFactory.createEnemyProjectile(enemy.getX() + enemy.getWidth() / 2 - 2,
					enemy.getY() + enemy.getHeight());
		}
		return null;
	}

	public boolean isEmpty() {
		return children.isEmpty();
	}

	/** Position du bas de la formation : sert a detecter la defaite. */
	public int getBottomY() {
		int bottom = 0;
		for (GameComponent child : children) {
			bottom = Math.max(bottom, child.getY() + child.getHeight());
		}
		return bottom;
	}

	/** Position verticale du haut de la formation. */
	public int getTopY() {
		if (children.isEmpty()) {
			return 0;
		}
		int top = Integer.MAX_VALUE;
		for (GameComponent child : children) {
			top = Math.min(top, child.getY());
		}
		return top;
	}

	/** Position verticale moyenne de la formation (permet d'orienter le tir). */
	public int getCenterY() {
		if (children.isEmpty()) {
			return Game.HEIGHT / 2;
		}
		return (getTopY() + getBottomY()) / 2;
	}

	@Override
	public void draw(GraphicsContext gc) {
		for (GameComponent child : children) {
			child.draw(gc);
		}
	}

	@Override
	public int getX() {
		return 0;
	}

	@Override
	public int getY() {
		return 0;
	}

	@Override
	public int getWidth() {
		return 0;
	}

	@Override
	public int getHeight() {
		return getBottomY();
	}

	public void setSpeed(int speed) {
		this.speed = speed;
	}
}
