package tn.client.space_invaders.patterns.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.services.GameLogger;
import tn.client.space_invaders.services.LeaderboardClient;
import tn.client.space_invaders.services.SoundManager;
import tn.client.space_invaders.view.HUD;

/** Victoire : "Mabrouk, najaht !" avec affichage de la Moyenne /20. */
public class WinState implements GameState {

	private final Game game;
	private final int score;
	private final HUD hud = new HUD();
	private final LeaderboardClient leaderboard = new LeaderboardClient();

	private long lastInputTime;

	public WinState(Game game, int score) {
		this.game = game;
		this.score = score;
	}

	@Override
	public void enter() {
		GameLogger.getInstance().info("--- MABROUK, NAJAHT ! (Moyenne : " + HUD.formatMoyenne(score) + ") ---");
		new Thread(() -> leaderboard.submit("Etudiant", score), "leaderboard").start();
		lastInputTime = System.currentTimeMillis();
	}

	@Override
	public void update() {
		long now = System.currentTimeMillis();
		if (now - lastInputTime < 300) {
			return;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.SELECT)) {
			lastInputTime = now;
			SoundManager.getInstance().playSfx("select");
			game.resetScore();
			game.resetLives();
			game.changeState(new PlayingState(game));
		} else if (game.getInputHandler().isKeyPressed(KeyCode.M)) {
			lastInputTime = now;
			game.changeState(new MenuState(game));
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		hud.drawMessage(gc, "Mabrouk, najaht !",
				"Moyenne : " + HUD.formatMoyenne(score) + "  -  ENTREE pour rejouer");

		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(javafx.scene.paint.Color.WHITE);
		gc.fillText("M : retour au menu", Game.WIDTH / 2.0, Game.HEIGHT / 2.0 + 62);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
