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
 * Noeud composite : une escouade de distractions manipulee comme un seul objet.
 * Gere aussi les comportements speciaux (zigzag manette, ballon rebondissant,
 * vitesse rapide du cafe, contact ralentissant avec le lit/oreiller).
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
			if (!(child instanceof GameObject obj)) {
				continue;
			}
			if (child instanceof Enemy enemy) {
				switch (enemy.getType()) {
					case FOOTBALL -> {
						// Rebondit librement sur les bords de l'ecran.
						int nx = enemy.getX() + enemy.getVx();
						int ny = enemy.getY() + enemy.getVy();
						if (nx <= 14 || nx + enemy.getWidth() >= Game.WIDTH - 14) {
							enemy.setVx(-enemy.getVx());
							nx = Math.max(14, Math.min(Game.WIDTH - 14 - enemy.getWidth(), nx));
						}
						if (ny <= 24 || ny + enemy.getHeight() >= Game.HEIGHT - 95) {
							enemy.setVy(-enemy.getVy());
							ny = Math.max(24, Math.min(Game.HEIGHT - 95 - enemy.getHeight(), ny));
						}
						enemy.setX(nx);
						enemy.setY(ny);
					}
					case CONTROLLER -> {
						// Se deplace en zigzag.
						enemy.advancePhase(0.12);
						int zigzag = (int) Math.round(Math.sin(enemy.getPhase()) * 2.5);
						enemy.setX(enemy.getX() + speed * direction + zigzag);
						if (enemy.getX() <= 14 || enemy.getX() + enemy.getWidth() >= Game.WIDTH - 14) {
							hitWall = true;
						}
					}
					case COFFEE -> {
						// Petit et rapide : fonce plus vite.
						enemy.setX(enemy.getX() + (speed + 1) * direction);
						if (enemy.getX() <= 14 || enemy.getX() + enemy.getWidth() >= Game.WIDTH - 14) {
							hitWall = true;
						}
					}
					case BED -> {
						// Lent mais tres resistant.
						enemy.advancePhase(0.05);
						int drift = ((int) Math.floor(enemy.getPhase() * 10) % 2 == 0) ? speed * direction : 0;
						enemy.setX(enemy.getX() + drift);
						if (enemy.getX() <= 14 || enemy.getX() + enemy.getWidth() >= Game.WIDTH - 14) {
							hitWall = true;
						}
					}
					default -> {
						enemy.setX(enemy.getX() + speed * direction);
						if (enemy.getX() <= 14 || enemy.getX() + enemy.getWidth() >= Game.WIDTH - 14) {
							hitWall = true;
						}
					}
				}
			} else {
				obj.setX(obj.getX() + speed * direction);
				if (obj.getX() <= 14 || obj.getX() + obj.getWidth() >= Game.WIDTH - 14) {
					hitWall = true;
				}
			}
		}

		if (hitWall) {
			direction *= -1;
			for (GameComponent child : children) {
				if (child instanceof Enemy enemy && enemy.isIndependentMover()) {
					continue;
				}
				if (child instanceof GameObject obj) {
					if (child instanceof Enemy enemy && enemy.isBoss()) {
						obj.setX(Math.max(14, Math.min(Game.WIDTH - 14 - obj.getWidth(),
								obj.getX() + speed * direction)));
					} else {
						obj.setY(obj.getY() + dropAmount);
						obj.setX(Math.max(14, Math.min(Game.WIDTH - 14 - obj.getWidth(),
								obj.getX() + speed * direction)));
					}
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
					return true;
				}
				iterator.remove();
				return true;
			}
		}
		return false;
	}

	/** Verifie si le joueur touche un lit/oreiller (le ralentit temporairement). */
	public boolean isTouchingBed(int px, int py, int pw, int ph) {
		for (GameComponent child : children) {
			if (child instanceof Enemy enemy && enemy.getType() == Enemy.Type.BED) {
				if (px < enemy.getX() + enemy.getWidth()
						&& px + pw > enemy.getX()
						&& py < enemy.getY() + enemy.getHeight()
						&& py + ph > enemy.getY()) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Da3wet el omm : elimine tous les ennemis normaux a l'ecran et inflige
	 * de gros degats aux boss. Renvoie le nombre d'ennemis detruits.
	 */
	public int clearByDa3wetElOmm() {
		int eliminated = 0;
		Iterator<GameComponent> iterator = children.iterator();
		while (iterator.hasNext()) {
			GameComponent child = iterator.next();
			if (child instanceof Enemy enemy && enemy.isBoss()) {
				if (enemy.takeDamage(8)) {
					iterator.remove();
					eliminated++;
				}
			} else {
				iterator.remove();
				eliminated++;
			}
		}
		return eliminated;
	}

	public boolean hasBoss() {
		for (GameComponent child : children) {
			if (child instanceof Enemy enemy && enemy.isBoss()) {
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
