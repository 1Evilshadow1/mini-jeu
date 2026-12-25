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
import tn.client.space_invaders.patterns.decorator.DiplomaDecorator;
import tn.client.space_invaders.patterns.decorator.LaserDecorator;
import tn.client.space_invaders.patterns.decorator.Player;
import tn.client.space_invaders.patterns.decorator.RapidFireDecorator;
import tn.client.space_invaders.patterns.decorator.TeleportDecorator;
import tn.client.space_invaders.patterns.decorator.TripleShotDecorator;
import tn.client.space_invaders.patterns.factory.EntityFactory;
import tn.client.space_invaders.view.HUD;

/** Tests des patterns Factory Method, Composite, Decorator et du theme tunisien. */
class PatternsTests {

	private Level level() {
		return new Level(1, 3, 8, 90, 70, 70, 55, 1, 0.012, 100);
	}

	// ---- Factory Method ---------------------------------------------------

	@Test
	void factoryBuildsTheWholeFormation() {
		Level level = level();
		EnemyGroup group = EntityFactory.createEnemyGrid(level);

		assertEquals(level.numRows * level.numCols, group.size(), "la formation contient toutes les distractions");
	}

	@Test
	void factoryCreatesBigEnemiesAndBosses() {
		Enemy enemy = EntityFactory.createEnemy(10, 20, 42, 32, Enemy.Type.BIG);
		Enemy small = EntityFactory.createEnemy(10, 20, 42, 32, Enemy.Type.SMALL);
		Enemy bed = EntityFactory.createEnemy(10, 20, 50, 34, Enemy.Type.BED);
		Enemy boss = EntityFactory.createEnemy(100, 90, 160, 74, Enemy.Type.BOSS_EXAM);

		assertEquals(3, enemy.getHp(), "le gros ennemi a 3 points de vie");
		assertEquals(1, small.getHp(), "le petit ennemi a 1 point de vie");
		assertEquals(4, bed.getHp(), "le lit est tres resistant");
		assertTrue(boss.isBoss(), "L'Examen est un boss");
	}

	@Test
	void factoryCreatesProjectilesWithTheRightDirection() {
		Projectile playerShot = EntityFactory.createProjectile(10, 20);
		Projectile enemyShot = EntityFactory.createEnemyProjectile(10, 20);

		assertTrue(!playerShot.isEnemyShot(), "le stylo du joueur n'est pas un tir ennemi");
		assertTrue(enemyShot.isEnemyShot(), "le tir ennemi est flagge");
	}

	// ---- Composite --------------------------------------------------------

	@Test
	void compositeRemovesTheEnemyHitByAProjectile() {
		EnemyGroup group = new EnemyGroup();
		group.add(EntityFactory.createEnemy(100, 100, 42, 32, Enemy.Type.COFFEE));

		Projectile bullet = EntityFactory.createProjectile(110, 110);
		assertTrue(group.checkCollision(bullet), "la collision est detectee");
		assertTrue(group.isEmpty(), "l'ennemi touche a ete retire du groupe");
	}

	@Test
	void compositeKeepsEnemiesThatAreNotHit() {
		EnemyGroup group = new EnemyGroup();
		group.add(EntityFactory.createEnemy(100, 100, 42, 32, Enemy.Type.PHONE));

		Projectile bullet = EntityFactory.createProjectile(500, 500);
		assertTrue(!group.checkCollision(bullet), "aucune collision au loin");
		assertEquals(1, group.size(), "l'ennemi est toujours dans le groupe");
	}

	@Test
	void da3wetElOmmClearsRegularEnemies() {
		EnemyGroup group = new EnemyGroup();
		group.add(EntityFactory.createEnemy(100, 100, 40, 32, Enemy.Type.COFFEE));
		group.add(EntityFactory.createEnemy(200, 100, 40, 32, Enemy.Type.PHONE));

		int cleared = group.clearByDa3wetElOmm();
		assertEquals(2, cleared, "toutes les distractions sont eliminees");
		assertTrue(group.isEmpty(), "l'ecran est vide");
	}

	// ---- Decorator --------------------------------------------------------

	@Test
	void basePlayerFiresASingleProjectile() {
		Player player = new Player(null, 100, 500, 46, 40);
		List<Projectile> shots = player.shoot();

		assertEquals(1, shots.size(), "l'etudiant tire un stylo");
	}

	@Test
	void tripleShotDecoratorAddsTwoProjectiles() {
		Player player = new TripleShotDecorator(new Player(null, 100, 500, 46, 40));
		List<Projectile> shots = player.shoot();

		assertEquals(3, shots.size(), "le decorateur tir triple ajoute deux stylos");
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
		assertEquals(400 - 23, player.getX(), "centre horizontalement");
		assertEquals(30 - 20, player.getY(), "centre verticalement");
	}

	@Test
	void laserAndDefenseLineAndDiplomaDecoratorsWork() {
		Player laserPlayer = new LaserDecorator(new Player(null, 100, 500, 46, 40));
		assertTrue(laserPlayer.shoot().get(0).isPiercing(), "le rayon laser est perforant");

		Player defensePlayer = new DefenseLineDecorator(new Player(null, 100, 500, 46, 40));
		assertEquals(DefenseLineDecorator.TURRET_COUNT, defensePlayer.shootDefenseVolley().size(),
				"toutes les tourelles tirent simultanement");

		Player diplomaPlayer = new DiplomaDecorator(new Player(null, 100, 500, 46, 40));
		assertTrue(diplomaPlayer.hasPowerUp(DiplomaDecorator.class), "le diplome est actif");
	}

	@Test
	void moyenneIsClampedBetweenZeroAndTwenty() {
		assertEquals(0.0, HUD.computeMoyenne(0));
		assertEquals(20.0, HUD.computeMoyenne(99999));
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
