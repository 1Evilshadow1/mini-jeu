package tn.client.space_invaders.patterns.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.services.GameLogger;
import tn.client.space_invaders.services.LeaderboardClient;
import tn.client.space_invaders.services.SoundManager;
import tn.client.space_invaders.view.HUD;

/** Game Over : le score est envoye au serveur de classement (si disponible). */
public class GameOverState implements GameState {

	private final Game game;
	private final int score;
	private final HUD hud = new HUD();
	private final LeaderboardClient leaderboard = new LeaderboardClient();

	private long lastInputTime;

	public GameOverState(Game game, int score) {
		this.game = game;
		this.score = score;
	}

	@Override
	public void enter() {
		GameLogger.getInstance().info("--- GAME OVER (score : " + score + ") ---");
		new Thread(() -> leaderboard.submit("Joueur", score), "leaderboard").start();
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
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		hud.drawMessage(gc, "GAME OVER", "Score : " + score + "   -   ENTREE pour rejouer");

		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(javafx.scene.paint.Color.LIGHTGRAY);
		gc.fillText("M : retour au menu", Game.WIDTH / 2, Game.HEIGHT / 2 + 70);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
