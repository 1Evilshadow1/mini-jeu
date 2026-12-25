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
		sound.loadSfx("shoot", SOUNDS + "shoot.wav");
		sound.loadSfx("explosion", SOUNDS + "explosion.wav");
		sound.loadSfx("invaderkilled", SOUNDS + "invaderkilled.wav");
		sound.loadSfx("select", SOUNDS + "select.wav");
		sound.loadSfx("powerup", SOUNDS + "powerup.wav");
		sound.startMusic(SOUNDS + "spaceinvaders1.wav");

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
