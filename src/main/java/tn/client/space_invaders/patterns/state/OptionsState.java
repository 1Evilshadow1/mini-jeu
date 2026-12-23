package tn.client.space_invaders.patterns.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.core.GameConfig;
import tn.client.space_invaders.services.SoundManager;

/** Ecran des options : volumes audio et touches. */
public class OptionsState implements GameState {

	private static final long INPUT_DELAY = 200;

	private final Game game;
	private final GameState previousState;
	private final String[] options = { "MUSIQUE", "EFFETS SONORES", "RETOUR" };
	private int currentSelection;
	private long lastInputTime;

	public OptionsState(Game game, GameState previousState) {
		this.game = game;
		this.previousState = previousState;
	}

	@Override
	public void enter() {
		currentSelection = 0;
		lastInputTime = System.currentTimeMillis();
	}

	@Override
	public void update() {
		long now = System.currentTimeMillis();
		if (now - lastInputTime < INPUT_DELAY) {
			return;
		}
		GameConfig config = GameConfig.getInstance();

		if (game.getInputHandler().isActionActive(GameConfig.Action.UP)) {
			currentSelection = (currentSelection - 1 + options.length) % options.length;
			lastInputTime = now;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.DOWN)) {
			currentSelection = (currentSelection + 1) % options.length;
			lastInputTime = now;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.LEFT)) {
			adjust(config, -0.1);
			lastInputTime = now;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.RIGHT)) {
			adjust(config, 0.1);
			lastInputTime = now;
		}
		if (game.getInputHandler().isActionActive(GameConfig.Action.SELECT)) {
			lastInputTime = now;
			SoundManager.getInstance().playSfx("select");
			if (currentSelection == options.length - 1) {
				game.changeState(previousState);
			}
		}
	}

	private void adjust(GameConfig config, double delta) {
		switch (currentSelection) {
			case 0 -> {
				config.setMusicVolume(config.getMusicVolume() + delta);
				SoundManager.getInstance().applyVolumes();
			}
			case 1 -> {
				config.setSfxVolume(config.getSfxVolume() + delta);
				SoundManager.getInstance().applyVolumes();
			}
			default -> {
			}
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		GameConfig config = GameConfig.getInstance();

		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(Color.CYAN);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 40));
		gc.fillText("OPTIONS", Game.WIDTH / 2, 170);

		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 22));
		gc.fillText("MUSIQUE        : " + Math.round(config.getMusicVolume() * 100) + " %",
				Game.WIDTH / 2, 280);
		gc.fillText("EFFETS SONORES : " + Math.round(config.getSfxVolume() * 100) + " %",
				Game.WIDTH / 2, 325);

		gc.setFont(Font.font("Consolas", 20));
		for (int i = 0; i < options.length; i++) {
			gc.setFill(i == currentSelection ? Color.YELLOW : Color.LIGHTGRAY);
			gc.fillText(i == currentSelection ? "> " + options[i] + " <" : options[i], Game.WIDTH / 2, 400 + i * 35);
		}

		gc.setFont(Font.font("Arial", 13));
		gc.setFill(Color.GRAY);
		gc.fillText("Fleches gauche/droite pour ajuster le volume", Game.WIDTH / 2, Game.HEIGHT - 30);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
