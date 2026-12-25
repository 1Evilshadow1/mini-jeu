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

	/** Construit toute la formation de distractions tunisiennes d'un niveau. */
	public static EnemyGroup createEnemyGrid(Level level) {
		EnemyGroup group = new EnemyGroup();
		group.setSpeed(level.enemySpeed);
		for (int row = 0; row < level.numRows; row++) {
			for (int col = 0; col < level.numCols; col++) {
				Enemy.Type type = pickTypeForRow(row, col, level.levelNumber);
				int w = type == Enemy.Type.BED ? 50 : (type == Enemy.Type.COFFEE ? 34 : 42);
				int h = type == Enemy.Type.BED ? 34 : (type == Enemy.Type.COFFEE ? 34 : 34);
				group.add(createEnemy(level.startX + col * level.colSpacing,
						level.startY + row * level.rowSpacing, w, h, type));
			}
		}
		// Ajoute un ballon de foot rebondissant sur les niveaux >= 2.
		if (level.levelNumber >= 2) {
			group.add(createEnemy(Game.WIDTH / 2 - 20, level.startY + level.numRows * level.rowSpacing + 10,
					36, 36, Enemy.Type.FOOTBALL));
		}
		return group;
	}

	private static Enemy.Type pickTypeForRow(int row, int col, int levelNumber) {
		if (row == 0) {
			return (col % 2 == 0) ? Enemy.Type.BED : Enemy.Type.CONTROLLER;
		}
		if (row == 1) {
			return (levelNumber >= 2 && col % 3 == 0) ? Enemy.Type.CONTROLLER : Enemy.Type.PHONE;
		}
		if (row == 2) {
			return Enemy.Type.COFFEE;
		}
		return (col % 3 == 0) ? Enemy.Type.FOOTBALL : Enemy.Type.PHONE;
	}

	/** Cree le boss de fin de niveau ("L'Examen" ou "Le Rattrapage"). */
	public static EnemyGroup createBossWave(int levelNumber, int totalLevels) {
		EnemyGroup group = new EnemyGroup();
		boolean finalBoss = levelNumber >= totalLevels;
		group.setSpeed(finalBoss ? 3 : 2);
		Enemy.Type bossType = finalBoss ? Enemy.Type.BOSS_RATTRAPAGE : Enemy.Type.BOSS_EXAM;
		group.add(createEnemy(Game.WIDTH / 2 - 80, 95, 160, 74, bossType));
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
