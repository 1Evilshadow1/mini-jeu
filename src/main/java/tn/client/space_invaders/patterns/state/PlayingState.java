package tn.client.space_invaders.patterns.state;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.model.Level;
import tn.client.space_invaders.model.PowerUp;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.composite.EnemyGroup;
import tn.client.space_invaders.patterns.decorator.DefenseLineDecorator;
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

/** Etat principal : la partie en cours (ennemis, tirs, bonus, niveaux). */
public class PlayingState implements GameState {

	private static final int PLAYER_Y = 520;
	private static final int PLAYER_WIDTH = 46;
	private static final int PLAYER_HEIGHT = 40;
	private static final double POWERUP_DROP_RATE = 0.25;

	private final Game game;
	private final HUD hud = new HUD();
	private final Random random = new Random();

	private Player player;
	private EnemyGroup enemies;
	private final List<Projectile> projectiles = new ArrayList<>();
	private final List<PowerUp> powerUps = new ArrayList<>();

	private int currentLevel;
	private boolean loadNextLevel;
	private long lastPauseTime;

	public PlayingState(Game game) {
		this.game = game;
	}

	@Override
	public void enter() {
		Level level = game.getLevels().get(currentLevel);

		enemies = EntityFactory.createEnemyGrid(level);
		projectiles.clear();
		powerUps.clear();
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
		lastPauseTime = System.currentTimeMillis();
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

		// Teleportation au clic souris quand le bonus est actif
		int[] click = game.getInputHandler().consumeMouseClick();
		if (click != null && player.hasPowerUp(TeleportDecorator.class)) {
			player.teleportTo(click[0], click[1]);
			SoundManager.getInstance().playSfx("powerup");
			GameLogger.getInstance().info("Teleportation vers (" + click[0] + ", " + click[1] + ")");
		}

		// Oriente le tir vers le bas si le joueur est passe derriere les ennemis
		if (!enemies.isEmpty()) {
			boolean behindEnemies = player.getY() + player.getHeight() / 2 < enemies.getCenterY();
			player.setFacingDown(behindEnemies);
		}

		// Tir du joueur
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

		// Tir des ennemis
		Level level = game.getLevels().get(currentLevel);
		if (Math.random() < level.enemyFireRate) {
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
					game.addScore(level.scorePerEnemy);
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
				SoundManager.getInstance().playSfx("powerup");
			}
			if (!powerUp.isActive()) {
				powerUpIt.remove();
			}
		}

		// Les ennemis ont atteint le joueur : nouvelle vie perdue.
		if (enemies.getBottomY() >= PLAYER_Y - 20) {
			SoundManager.getInstance().playSfx("explosion");
			handlePlayerDeath();
			return;
		}

		if (enemies.isEmpty()) {
			currentLevel++;
			if (currentLevel >= game.getLevels().size()) {
				game.changeState(new WinState(game, game.getScore()));
			} else {
				loadNextLevel = true;
			}
		}
	}

	private void handlePlayerDeath() {
		game.loseLife();
		GameLogger.getInstance().error("Joueur detruit ! Vies restantes : " + game.getLives());
		if (game.getLives() <= 0) {
			game.changeState(new GameOverState(game, game.getScore()));
		} else {
			player = player.getBasePlayer();
			player.resetPosition((Game.WIDTH - PLAYER_WIDTH) / 2, PLAYER_Y);
			projectiles.clear();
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

	/** Applique le decorateur correspondant au bonus ramasse. */
	private void activatePowerUp(PowerUp.PowerUpType type) {
		GameLogger.getInstance().info("Bonus actif : " + type);
		switch (type) {
			case SHIELD -> player = new ShieldDecorator(player);
			case RAPID_FIRE -> player = new RapidFireDecorator(player);
			case TRIPLE_SHOT -> player = new TripleShotDecorator(player);
			case SPEED_BOOST -> player = new SpeedBoostDecorator(player);
			case TELEPORT -> player = new TeleportDecorator(player);
			case LASER -> player = new LaserDecorator(player);
			case DEFENSE_LINE -> player = new DefenseLineDecorator(player);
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

		hud.drawGameHUD(gc, game.getScore(), currentLevel + 1, game.getLives(),
				HUD.PlayerStatus.of(
						player.hasPowerUp(ShieldDecorator.class),
						player.hasPowerUp(RapidFireDecorator.class),
						player.hasPowerUp(TripleShotDecorator.class),
						player.hasPowerUp(SpeedBoostDecorator.class),
						hasTeleport,
						player.hasPowerUp(LaserDecorator.class),
						player.hasPowerUp(DefenseLineDecorator.class)));
	}

	@Override
	public void exit() {
	}
}
