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

/** Menu principal de "Revision Impossible". */
public class MenuState implements GameState {

	private static final long INPUT_DELAY = 250;

	private final Game game;
	private final String[] options = { "YALLA ! (JOUER)", "OPTIONS", "CONTROLES", "QUITTER" };
	private int currentSelection;
	private long lastInputTime;

	public MenuState(Game game) {
		this.game = game;
	}

	@Override
	public void enter() {
		GameLogger.getInstance().info("--- REVISION IMPOSSIBLE ---");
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
			selectOption();
		}
	}

	private void selectOption() {
		switch (currentSelection) {
			case 0 -> {
				game.resetScore();
				game.resetLives();
				game.changeState(new PlayingState(game));
			}
			case 1 -> game.changeState(new OptionsState(game, this));
			case 2 -> game.changeState(new ControlsState(game, this));
			case 3 -> {
				GameLogger.getInstance().info("Fermeture du jeu.");
				game.stop();
				System.exit(0);
			}
			default -> {
			}
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		gc.setFill(Color.rgb(10, 26, 48, 0.58));
		gc.fillRoundRect(Game.WIDTH / 2.0 - 290, 90, 580, 400, 20, 20);

		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(Color.web("#E63946"));
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 44));
		gc.fillText("RÉVISION IMPOSSIBLE", Game.WIDTH / 2.0, 165);

		gc.setFill(Color.GOLD);
		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
		gc.fillText("Rakez ya m3allem ! La veille de l'examen...", Game.WIDTH / 2.0, 202);

		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 24));
		for (int i = 0; i < options.length; i++) {
			if (i == currentSelection) {
				gc.setFill(Color.GOLD);
				gc.fillText("> " + options[i] + " <", Game.WIDTH / 2.0, 285 + i * 45);
			} else {
				gc.setFill(Color.WHITE);
				gc.fillText(options[i], Game.WIDTH / 2.0, 285 + i * 45);
			}
		}

		gc.setFont(Font.font("Arial", 13));
		gc.setFill(Color.LIGHTGRAY);
		gc.fillText("Edition Tunisienne - Design Patterns JavaFX", Game.WIDTH / 2.0, Game.HEIGHT - 30);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
