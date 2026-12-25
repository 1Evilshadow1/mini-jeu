package tn.client.space_invaders.patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.model.Level;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.composite.Enemy;
import tn.client.space_invaders.patterns.composite.EnemyGroup;
import tn.client.space_invaders.patterns.decorator.DefenseLineDecorator;
import tn.client.space_invaders.patterns.decorator.LaserDecorator;
import tn.client.space_invaders.patterns.decorator.Player;
import tn.client.space_invaders.patterns.decorator.RapidFireDecorator;
import tn.client.space_invaders.patterns.decorator.TeleportDecorator;
import tn.client.space_invaders.patterns.decorator.TripleShotDecorator;
import tn.client.space_invaders.patterns.factory.EntityFactory;

/** Tests des patterns Factory Method, Composite et Decorator. */
class PatternsTests {

	private Level level() {
		return new Level(1, 3, 8, 90, 70, 70, 55, 1, 0.012, 100);
	}

	// ---- Factory Method ---------------------------------------------------

	@Test
	void factoryBuildsTheWholeFormation() {
		Level level = level();
		EnemyGroup group = EntityFactory.createEnemyGrid(level);

		assertEquals(level.numRows * level.numCols, group.size(), "la formation contient une ligne complete");
	}

	@Test
	void factoryCreatesBigEnemiesOnTheFirstRow() {
		Enemy enemy = EntityFactory.createEnemy(10, 20, 42, 32, Enemy.Type.BIG);
		Enemy small = EntityFactory.createEnemy(10, 20, 42, 32, Enemy.Type.SMALL);

		assertEquals(3, enemy.getHp(), "le gros ennemi a 3 points de vie");
		assertEquals(1, small.getHp(), "le petit ennemi a 1 point de vie");
	}

	@Test
	void factoryCreatesProjectilesWithTheRightDirection() {
		Projectile playerShot = EntityFactory.createProjectile(10, 20);
		Projectile enemyShot = EntityFactory.createEnemyProjectile(10, 20);

		assertTrue(!playerShot.isEnemyShot(), "le tir du joueur n'est pas un tir ennemi");
		assertTrue(enemyShot.isEnemyShot(), "le tir ennemi est flagged");
	}

	// ---- Composite --------------------------------------------------------

	@Test
	void compositeRemovesTheEnemyHitByAProjectile() {
		EnemyGroup group = new EnemyGroup();
		group.add(EntityFactory.createEnemy(100, 100, 42, 32, Enemy.Type.SMALL));

		Projectile bullet = EntityFactory.createProjectile(110, 110);
		assertTrue(group.checkCollision(bullet), "la collision est detectee");
		assertTrue(group.isEmpty(), "l'ennemi touche a ete retire du groupe");
	}

	@Test
	void compositeKeepsEnemiesThatAreNotHit() {
		EnemyGroup group = new EnemyGroup();
		group.add(EntityFactory.createEnemy(100, 100, 42, 32, Enemy.Type.SMALL));

		Projectile bullet = EntityFactory.createProjectile(500, 500);
		assertTrue(!group.checkCollision(bullet), "aucune collision au loin");
		assertEquals(1, group.size(), "l'ennemi est toujours dans le groupe");
	}

	// ---- Decorator --------------------------------------------------------

	@Test
	void basePlayerFiresASingleProjectile() {
		Player player = new Player(null, 100, 500, 46, 40);
		List<Projectile> shots = player.shoot();

		assertEquals(1, shots.size(), "le joueur de base tire une seule balle");
	}

	@Test
	void tripleShotDecoratorAddsTwoProjectiles() {
		Player player = new TripleShotDecorator(new Player(null, 100, 500, 46, 40));
		List<Projectile> shots = player.shoot();

		assertEquals(3, shots.size(), "le decorateur tir triple ajoute deux balles");
	}

	@Test
	void rapidFireDecoratorShortensTheCooldown() {
		Player player = new RapidFireDecorator(new Player(null, 100, 500, 46, 40));

		assertTrue(player.getShootCooldown() < 450, "le tir rapide reduit le temps de recharge");
	}

	@Test
	void decoratorsCanBeStacked() {
		Player player = new TripleShotDecorator(new RapidFireDecorator(new Player(null, 100, 500, 46, 40)));

		assertTrue(player.hasPowerUp(TripleShotDecorator.class), "le bonus tir triple est detecte");
		assertTrue(player.hasPowerUp(RapidFireDecorator.class), "le bonus tir rapide est detecte");
		assertEquals(3, player.shoot().size(), "les bonus s'empilent");
	}

	@Test
	void teleportDecoratorMovesAndClampsPlayer() {
		Player player = new TeleportDecorator(new Player(null, 100, 500, 46, 40));

		assertTrue(player.hasPowerUp(TeleportDecorator.class), "le bonus teleportation est detecte");
		player.teleportTo(400, 30);
		assertEquals(400 - 23, player.getX(), "le vaisseau est centre horizontalement sur la cible");
		assertEquals(30 - 20, player.getY(), "le vaisseau est centre verticalement sur la cible");

		player.teleportTo(-50, -50);
		assertEquals(0, player.getX(), "la position X reste dans l'ecran");
		assertEquals(0, player.getY(), "la position Y reste dans l'ecran");
	}

	@Test
	void playerBehindEnemiesFiresDownward() {
		Player player = new TripleShotDecorator(new Player(null, 100, 20, 46, 40));
		player.setFacingDown(true);

		List<Projectile> shots = player.shoot();
		assertEquals(3, shots.size(), "le tir triple fonctionne aussi vers le bas");
		assertTrue(shots.stream().allMatch(p -> p.getDy() > 0), "tous les projectiles vont vers le bas");
	}

	@Test
	void laserDecoratorFiresPiercingBeam() {
		Player player = new LaserDecorator(new Player(null, 100, 500, 46, 40));

		assertTrue(player.hasPowerUp(LaserDecorator.class), "le bonus laser est detecte");
		List<Projectile> shots = player.shoot();
		assertEquals(1, shots.size(), "le laser tire un rayon");
		assertTrue(shots.get(0).isPiercing(), "le rayon laser est perforant");
		assertTrue(shots.get(0).getDy() < 0, "le laser monte par defaut");
	}

	@Test
	void defenseLineDecoratorFiresSimultaneousVolley() {
		Player player = new DefenseLineDecorator(new Player(null, 100, 500, 46, 40));

		assertTrue(player.hasPowerUp(DefenseLineDecorator.class), "le bonus ligne de defense est detecte");
		List<Projectile> volley = player.shootDefenseVolley();
		assertEquals(DefenseLineDecorator.TURRET_COUNT, volley.size(),
				"toutes les tourelles tirent simultanement");
		assertTrue(player.shootDefenseVolley().isEmpty(), "respecte le temps de recharge entre deux salves");
	}

	@Test
	void gameExposesItsLevelsAndScore() {
		Game game = new Game();

		assertEquals(3, game.getLevels().size(), "le jeu propose 3 niveaux");
		game.addScore(150);
		assertEquals(150, game.getScore(), "le score est incremente");
		assertNotNull(game.getCurrentState(), "le jeu demarre dans un etat");
	}
}
