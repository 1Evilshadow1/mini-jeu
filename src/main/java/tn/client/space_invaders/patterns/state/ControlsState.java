package tn.client.space_invaders.patterns.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.services.SoundManager;

/** Ecran des controles : rappel des touches du jeu. */
public class ControlsState implements GameState {

	private static final long INPUT_DELAY = 250;

	private final Game game;
	private final GameState previousState;
	private long lastInputTime;

	public ControlsState(Game game, GameState previousState) {
		this.game = game;
		this.previousState = previousState;
	}

	@Override
	public void enter() {
		lastInputTime = System.currentTimeMillis();
	}

	@Override
	public void update() {
		long now = System.currentTimeMillis();
		if (now - lastInputTime < INPUT_DELAY) {
			return;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.SELECT)) {
			lastInputTime = now;
			SoundManager.getInstance().playSfx("select");
			game.changeState(previousState);
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		GameConfig config = GameConfig.getInstance();

		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(Color.CYAN);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 40));
		gc.fillText("CONTROLES", Game.WIDTH / 2, 150);

		gc.setFont(Font.font("Consolas", 20));
		gc.setFill(Color.WHITE);
		gc.fillText("Se deplacer    : " + GameConfig.label(config.getKey(GameConfig.Action.LEFT)) + " / "
				+ GameConfig.label(config.getKey(GameConfig.Action.RIGHT)), Game.WIDTH / 2, 240);
		gc.fillText("Tirer         : " + GameConfig.label(config.getKey(GameConfig.Action.SHOOT)), Game.WIDTH / 2, 280);
		gc.fillText("Pause         : " + GameConfig.label(config.getKey(GameConfig.Action.PAUSE)), Game.WIDTH / 2, 320);
		gc.fillText("Valider       : " + GameConfig.label(config.getKey(GameConfig.Action.SELECT)), Game.WIDTH / 2, 360);

		gc.setFill(Color.LIGHTGRAY);
		gc.fillText("Les bonus (bouclier, tir rapide, tir triple, boost)", Game.WIDTH / 2, 410);
		gc.fillText("se ramassent en touchant les Pastilles qui tombent.", Game.WIDTH / 2, 440);

		gc.setFont(Font.font("Arial", 13));
		gc.setFill(Color.GRAY);
		gc.fillText("ENTREE pour revenir", Game.WIDTH / 2, Game.HEIGHT - 30);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
