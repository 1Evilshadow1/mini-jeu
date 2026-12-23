package tn.client.space_invaders.patterns.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.services.GameLogger;
import tn.client.space_invaders.services.SoundManager;
import tn.client.space_invaders.view.HUD;

/** Pause : reprise, redemarrage ou retour au menu. */
public class PauseState implements GameState {

	private static final long INPUT_DELAY = 250;

	private final Game game;
	private final GameState previousState;
	private final HUD hud = new HUD();

	private final String[] options = { "REPRENDRE", "RECOMMENCER", "MENU" };
	private int currentSelection;
	private long lastInputTime;

	public PauseState(Game game, GameState previousState) {
		this.game = game;
		this.previousState = previousState;
	}

	@Override
	public void enter() {
		GameLogger.getInstance().info("--- PAUSE ---");
		currentSelection = 0;
		lastInputTime = System.currentTimeMillis();
	}

	@Override
	public void update() {
		long now = System.currentTimeMillis();
		if (now - lastInputTime < INPUT_DELAY) {
			return;
		}

		if (game.getInputHandler().isActionActive(GameConfig.Action.UP)) {
			currentSelection = (currentSelection - 1 + options.length) % options.length;
			SoundManager.getInstance().playSfx("select");
			lastInputTime = now;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.DOWN)) {
			currentSelection = (currentSelection + 1) % options.length;
			SoundManager.getInstance().playSfx("select");
			lastInputTime = now;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.SELECT)) {
			lastInputTime = now;
			SoundManager.getInstance().playSfx("select");
			switch (currentSelection) {
				case 0 -> game.changeState(previousState);
				case 1 -> {
					game.resetScore();
					game.resetLives();
					game.changeState(new PlayingState(game));
				}
				case 2 -> game.changeState(new MenuState(game));
				default -> {
				}
			}
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		hud.drawMessage(gc, "PAUSE", "");

		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 24));
		for (int i = 0; i < options.length; i++) {
			gc.setFill(i == currentSelection ? Color.YELLOW : Color.LIGHTGRAY);
			gc.fillText(i == currentSelection ? "> " + options[i] + " <" : options[i], Game.WIDTH / 2, 380 + i * 40);
		}
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
