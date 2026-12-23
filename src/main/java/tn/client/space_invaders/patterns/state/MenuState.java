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

/** Menu principal : navigation avec les fleches, validation avec ENTREE. */
public class MenuState implements GameState {

	private static final long INPUT_DELAY = 250;

	private final Game game;
	private final HUD hud = new HUD();

	private final String[] options = { "JOUER", "OPTIONS", "CONTROLES", "QUITTER" };
	private int currentSelection;
	private long lastInputTime;

	public MenuState(Game game) {
		this.game = game;
	}

	@Override
	public void enter() {
		GameLogger.getInstance().info("--- MENU PRINCIPAL ---");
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
		gc.setTextAlign(TextAlignment.CENTER);
		gc.setFill(Color.CYAN);
		gc.setFont(Font.font("Verdana", FontWeight.BOLD, 52));
		gc.fillText("SPACE INVADERS", Game.WIDTH / 2, 170);

		gc.setFont(Font.font("Consolas", FontWeight.BOLD, 26));
		for (int i = 0; i < options.length; i++) {
			if (i == currentSelection) {
				gc.setFill(Color.YELLOW);
				gc.fillText("> " + options[i] + " <", Game.WIDTH / 2, 300 + i * 45);
			} else {
				gc.setFill(Color.LIGHTGRAY);
				gc.fillText(options[i], Game.WIDTH / 2, 300 + i * 45);
			}
		}

		gc.setFont(Font.font("Arial", 13));
		gc.setFill(Color.GRAY);
		gc.fillText("Projet Design Patterns - JavaFX", Game.WIDTH / 2, Game.HEIGHT - 30);
		gc.setTextAlign(TextAlignment.LEFT);
	}

	@Override
	public void exit() {
	}
}
