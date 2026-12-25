package tn.client.space_invaders.patterns.state;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.model.Level;
import tn.client.space_invaders.model.PowerUp;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.composite.EnemyGroup;
import tn.client.space_invaders.patterns.decorator.DefenseLineDecorator;
import tn.client.space_invaders.patterns.decorator.DiplomaDecorator;
import tn.client.space_invaders.patterns.decorator.LaserDecorator;
import tn.client.space_invaders.patterns.decorator.Player;
import tn.client.space_invaders.patterns.decorator.RapidFireDecorator;
import tn.client.space_invaders.patterns.decorator.ShieldDecorator;
import tn.client.space_invaders.patterns.decorator.SpeedBoostDecorator;
import tn.client.space_invaders.patterns.decorator.TeleportDecorator;
import tn.client.space_invaders.patterns.decorator.TripleShotDecorator;
import tn.client.space_invaders.patterns.factory.EntityFactory;
import tn.client.space_invaders.services.GameLogger;
import tn.client.space_invaders.services.SoundManager;
import tn.client.space_invaders.view.Assets;
import tn.client.space_invaders.view.HUD;

/** Etat principal : la partie de "Revision Impossible" en cours. */
public class PlayingState implements GameState {

	private static final int PLAYER_Y = 520;
	private static final int PLAYER_WIDTH = 48;
	private static final int PLAYER_HEIGHT = 44;
	private static final double POWERUP_DROP_RATE = 0.25;

	private final Game game;
	private final HUD hud = new HUD();
	private final Random random = new Random();

	private Player player;
	private EnemyGroup enemies;
	private final List<Projectile> projectiles = new ArrayList<>();
	private final List<PowerUp> powerUps = new ArrayList<>();

	private int currentLevel;
	private boolean bossSpawned;
	private boolean loadNextLevel;
	private long lastPauseTime;

	private String toastMessage;
	private long toastUntil;
	private long flashUntil;

	public PlayingState(Game game) {
		this.game = game;
	}

	@Override
	public void enter() {
		Level level = game.getLevels().get(currentLevel);

		enemies = EntityFactory.createEnemyGrid(level);
		projectiles.clear();
		powerUps.clear();
		bossSpawned = false;
		loadNextLevel = false;

		if (player == null) {
			player = EntityFactory.createPlayer(game, (Game.WIDTH - PLAYER_WIDTH) / 2, PLAYER_Y,
					PLAYER_WIDTH, PLAYER_HEIGHT);
			GameLogger.getInstance().info("Demarrage du niveau " + (currentLevel + 1));
		} else {
			player = player.getBasePlayer();
			player.resetPosition((Game.WIDTH - PLAYER_WIDTH) / 2, PLAYER_Y);
			GameLogger.getInstance().info("Chargement du niveau " + (currentLevel + 1));
		}
		showToast(currentLevel == 0 ? "Yalla, rakez !" : "Niveau " + (currentLevel + 1) + " - Sahha !");
		lastPauseTime = System.currentTimeMillis();
	}

	private void showToast(String message) {
		this.toastMessage = message;
		this.toastUntil = System.currentTimeMillis() + 2200;
	}

	@Override
	public void update() {
		if (loadNextLevel) {
			loadNextLevel = false;
			enter();
			return;
		}

		// Pause
		if (game.getInputHandler().isKeyPressed(KeyCode.ESCAPE)) {
			long now = System.currentTimeMillis();
			if (now - lastPauseTime > 250) {
				lastPauseTime = now;
				game.changeState(new PauseState(game, this));
				return;
			}
		}

		player.update();
		player = player.processExpiration();
		enemies.update();

		// Contact avec un lit/oreiller : ralentit l'etudiant
		if (enemies.isTouchingBed(player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
			player.applySlow(800);
			showToast("Barcha nawm ! Fayaq !");
		}

		// Teleportation au clic souris quand le bonus est actif
		int[] click = game.getInputHandler().consumeMouseClick();
		if (click != null && player.hasPowerUp(TeleportDecorator.class)) {
			player.teleportTo(click[0], click[1]);
			SoundManager.getInstance().playSfx("powerup");
			showToast("Teleportation !");
		}

		// Oriente le tir vers le bas si l'etudiant est passe derriere les distractions
		if (!enemies.isEmpty()) {
			boolean behindEnemies = player.getY() + player.getHeight() / 2 < enemies.getCenterY();
			player.setFacingDown(behindEnemies);
		}

		// Tir de stylos
		if (game.getInputHandler().isActionActive(GameConfig.Action.SHOOT)) {
			List<Projectile> shots = player.shoot();
			if (!shots.isEmpty()) {
				projectiles.addAll(shots);
				SoundManager.getInstance().playSfx("shoot");
			}
		}

		// Tir simultane de la ligne de defense si active
		List<Projectile> defenseShots = player.shootDefenseVolley();
		if (!defenseShots.isEmpty()) {
			projectiles.addAll(defenseShots);
			SoundManager.getInstance().playSfx("shoot");
		}

		// Tir des distractions / boss
		Level level = game.getLevels().get(currentLevel);
		double fireRate = bossSpawned ? level.enemyFireRate * 1.1 : level.enemyFireRate;
		if (Math.random() < fireRate) {
			Projectile shot = enemies.shootRandom();
			if (shot != null) {
				projectiles.add(shot);
			}
		}

		Iterator<Projectile> it = projectiles.iterator();
		while (it.hasNext()) {
			Projectile projectile = it.next();
			projectile.update();

			if (!projectile.isEnemyShot()) {
				if (enemies.checkCollision(projectile)) {
					if (!projectile.isPiercing()) {
						projectile.setActive(false);
					}
					addScoreWithMultiplier(level.scorePerEnemy);
					SoundManager.getInstance().playSfx("invaderkilled");
					if (Math.random() < POWERUP_DROP_RATE) {
						spawnPowerUp(projectile.getX(), projectile.getY());
					}
				}
			} else if (checkPlayerCollision(projectile)) {
				projectile.setActive(false);
				boolean destroyed = player.takeHit();
				if (destroyed) {
					SoundManager.getInstance().playSfx("explosion");
					handlePlayerDeath();
					return;
				} else {
					showToast("Bouclier Sidi Mehrez !");
				}
			}

			if (!projectile.isActive()) {
				it.remove();
			}
		}

		Iterator<PowerUp> powerUpIt = powerUps.iterator();
		while (powerUpIt.hasNext()) {
			PowerUp powerUp = powerUpIt.next();
			powerUp.update();

			if (powerUp.checkCollision(player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
				activatePowerUp(powerUp.getType());
				powerUp.setActive(false);
				boolean useSpecialSfx = powerUp.getType() == PowerUp.PowerUpType.DEFENSE_LINE
						|| powerUp.getType() == PowerUp.PowerUpType.LASER
						|| powerUp.getType() == PowerUp.PowerUpType.DA3WET_EL_OMM;
				SoundManager.getInstance().playSfx(useSpecialSfx ? "defense_line" : "powerup");
			}
			if (!powerUp.isActive()) {
				powerUpIt.remove();
			}
		}

		// Les distractions ont atteint le joueur : perte de concentration.
		if (enemies.getBottomY() >= PLAYER_Y - 20 && !bossSpawned) {
			SoundManager.getInstance().playSfx("explosion");
			handlePlayerDeath();
			return;
		}

		if (enemies.isEmpty()) {
			if (!bossSpawned) {
				bossSpawned = true;
				enemies = EntityFactory.createBossWave(currentLevel + 1, game.getLevels().size());
				boolean finalBoss = (currentLevel + 1) >= game.getLevels().size();
				showToast(finalBoss ? "Le Rattrapage jey !" : "L'Examen jey ! Rakez !");
			} else {
				currentLevel++;
				if (currentLevel >= game.getLevels().size()) {
					game.changeState(new WinState(game, game.getScore()));
				} else {
					showToast("Sa7it ! Niveau suivant");
					loadNextLevel = true;
				}
			}
		}
	}

	private void addScoreWithMultiplier(int basePoints) {
		int points = player.hasPowerUp(DiplomaDecorator.class) ? basePoints * 2 : basePoints;
		game.addScore(points);
	}

	private void handlePlayerDeath() {
		game.loseLife();
		GameLogger.getInstance().error("Concentration perdue ! Restant : " + game.getLives());
		if (game.getLives() <= 0) {
			game.changeState(new GameOverState(game, game.getScore()));
		} else {
			player = player.getBasePlayer();
			player.resetPosition((Game.WIDTH - PLAYER_WIDTH) / 2, PLAYER_Y);
			projectiles.clear();
			showToast("Chwaya sbar, rakez !");
		}
	}

	private boolean checkPlayerCollision(Projectile projectile) {
		return projectile.getX() < player.getX() + player.getWidth()
				&& projectile.getX() + projectile.getWidth() > player.getX()
				&& projectile.getY() < player.getY() + player.getHeight()
				&& projectile.getY() + projectile.getHeight() > player.getY();
	}

	private void spawnPowerUp(int x, int y) {
		List<PowerUp.PowerUpType> types = EntityFactory.powerUpTypes();
		PowerUp.PowerUpType type = types.get(random.nextInt(types.size()));
		powerUps.add(EntityFactory.createPowerUp(x, y, type));
	}

	/** Applique le bonus tunisien ou le decorateur correspondant. */
	private void activatePowerUp(PowerUp.PowerUpType type) {
		GameLogger.getInstance().info("Bonus actif : " + type);
		switch (type) {
			case SHIELD -> {
				player = new ShieldDecorator(player);
				showToast("Bouclier Sidi Mehrez !");
			}
			case RAPID_FIRE -> {
				player = new RapidFireDecorator(player);
				showToast("Tir rapide !");
			}
			case TRIPLE_SHOT -> {
				player = new TripleShotDecorator(player);
				showToast("Triple stylo !");
			}
			case SPEED_BOOST -> {
				player = new SpeedBoostDecorator(player);
				showToast("Vitesse kahwa !");
			}
			case TELEPORT -> {
				player = new TeleportDecorator(player);
				showToast("Teleportation : clic !");
			}
			case LASER -> {
				player = new LaserDecorator(player);
				showToast("Laser active !");
			}
			case DEFENSE_LINE -> {
				player = new DefenseLineDecorator(player);
				showToast("Ligne de defense !");
			}
			case DIPLOMA -> {
				player = new DiplomaDecorator(player);
				showToast("Mabrouk ! Moyenne x2 !");
			}
			case DA3WET_EL_OMM -> {
				int cleared = enemies.clearByDa3wetElOmm();
				addScoreWithMultiplier(cleared * game.getLevels().get(currentLevel).scorePerEnemy);
				flashUntil = System.currentTimeMillis() + 350;
				showToast("Da3wet el omm !");
			}
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		if (player != null) {
			player.draw(gc);
		}
		if (enemies != null) {
			enemies.draw(gc);
		}
		for (Projectile projectile : projectiles) {
			projectile.draw(gc);
		}
		for (PowerUp powerUp : powerUps) {
			powerUp.draw(gc);
		}

		boolean hasTeleport = player.hasPowerUp(TeleportDecorator.class);
		if (hasTeleport) {
			Assets.drawTeleportTarget(gc, game.getInputHandler().getMouseX(), game.getInputHandler().getMouseY());
		}

		// Flash dore pour Da3wet el omm
		if (System.currentTimeMillis() < flashUntil) {
			gc.setFill(Color.rgb(255, 223, 100, 0.35));
			gc.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
		}

		hud.drawGameHUD(gc, game.getScore(), currentLevel + 1, game.getLives(),
				HUD.PlayerStatus.of(
						player.hasPowerUp(ShieldDecorator.class),
						player.hasPowerUp(RapidFireDecorator.class),
						player.hasPowerUp(TripleShotDecorator.class),
						player.hasPowerUp(SpeedBoostDecorator.class),
						hasTeleport,
						player.hasPowerUp(LaserDecorator.class),
						player.hasPowerUp(DefenseLineDecorator.class),
						player.hasPowerUp(DiplomaDecorator.class)));

		if (toastMessage != null && System.currentTimeMillis() < toastUntil) {
			hud.drawToast(gc, toastMessage);
		}
	}

	@Override
	public void exit() {
	}
}
