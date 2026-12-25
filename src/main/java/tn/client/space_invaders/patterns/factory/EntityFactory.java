package tn.client.space_invaders.patterns.factory;

import java.util.ArrayList;
import java.util.List;

import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.model.Level;
import tn.client.space_invaders.model.PowerUp;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.composite.Enemy;
import tn.client.space_invaders.patterns.composite.EnemyGroup;
import tn.client.space_invaders.patterns.decorator.Player;

/**
 * Factory centrale : le code client ne cree jamais directement une classe
 * concrete, il passe par cette fabrique.
 */
public class EntityFactory {

	private EntityFactory() {
	}

	public static Player createPlayer(Game game, int x, int y, int width, int height) {
		return new Player(game, x, y, width, height);
	}

	public static Enemy createEnemy(int x, int y, int width, int height, Enemy.Type type) {
		return new Enemy(x, y, width, height, type);
	}

	/** Construit toute la formation d'ennemis d'un niveau. */
	public static EnemyGroup createEnemyGrid(Level level) {
		EnemyGroup group = new EnemyGroup();
		group.setSpeed(level.enemySpeed);
		for (int row = 0; row < level.numRows; row++) {
			for (int col = 0; col < level.numCols; col++) {
				// La premiere rangee est composee de gros ennemis (3 points de vie).
				Enemy.Type type = row == 0 ? Enemy.Type.BIG : Enemy.Type.SMALL;
				group.add(createEnemy(level.startX + col * level.colSpacing,
						level.startY + row * level.rowSpacing, 42, 32, type));
			}
		}
		return group;
	}

	public static Projectile createProjectile(int x, int y) {
		return createProjectile(x, y, -12);
	}

	public static Projectile createProjectile(int x, int y, int dy) {
		return new Projectile(x, y, dy, false);
	}

	/** Rayon laser perforant : traverse plusieurs ennemis en ligne droite. */
	public static Projectile createLaserBeam(int x, int y, int dy) {
		return new Projectile(x, y, 8, 48, dy, false, true);
	}

	public static Projectile createEnemyProjectile(int x, int y) {
		return new Projectile(x, y, 6, true);
	}

	public static PowerUp createPowerUp(int x, int y, PowerUp.PowerUpType type) {
		return new PowerUp(x, y, type);
	}

	public static List<PowerUp.PowerUpType> powerUpTypes() {
		return new ArrayList<>(List.of(PowerUp.PowerUpType.values()));
	}
}
