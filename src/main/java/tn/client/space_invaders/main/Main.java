package tn.client.space_invaders.main;

import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.services.GameLogger;
import tn.client.space_invaders.services.SoundManager;

/**
 * Point d'entree de l'application JavaFX : assemble la scene, branche le
 * gestionnaire d'entrees et demarre la boucle de jeu.
 */
public class Main extends Application {

	private static final String SOUNDS = "/tn/client/space_invaders/sounds/";

	@Override
	public void start(Stage primaryStage) {
		StackPane root = new StackPane();
		Canvas canvas = new Canvas(Game.WIDTH, Game.HEIGHT);
		root.getChildren().add(canvas);

		Scene scene = new Scene(root, Game.WIDTH, Game.HEIGHT);

		Game game = new Game();
		game.getInputHandler().attachToScene(scene);

		SoundManager sound = SoundManager.getInstance();
		sound.loadSfx("shoot", SOUNDS + "");
		sound.loadSfx("explosion", SOUNDS + "");
		sound.loadSfx("invaderkilled", SOUNDS + "");
		sound.loadSfx("defense_line", SOUNDS + "Enregistrement 2026-12-25 192151.mp4");
		sound.loadSfx("select", SOUNDS + "");
		sound.loadSfx("powerup", SOUNDS + "");
		sound.startMusic(SOUNDS + "Fawzi Ben Gamra - om sefseri فوزي بن قمرة - ام السفساري.mp3");

		primaryStage.setTitle("Révision Impossible - JavaFX");
		primaryStage.setScene(scene);
		primaryStage.setResizable(true);

		// Le canvas est mis a l'echelle avec la fenetre.
		ChangeListener<Number> stageSizeListener = (observable, oldValue, newValue) -> {
			double scaleX = scene.getWidth() / Game.WIDTH;
			double scaleY = scene.getHeight() / Game.HEIGHT;
			canvas.setScaleX(scaleX);
			canvas.setScaleY(scaleY);
		};
		scene.widthProperty().addListener(stageSizeListener);
		scene.heightProperty().addListener(stageSizeListener);

		primaryStage.show();
		root.requestFocus();

		GraphicsContext gc = canvas.getGraphicsContext2D();
		game.start(gc);
	}

	@Override
	public void stop() {
		GameLogger.getInstance().info("Arret de l'application.");
		SoundManager.getInstance().stopMusic();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
