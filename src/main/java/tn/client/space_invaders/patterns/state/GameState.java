package tn.client.space_invaders.patterns.state;

import javafx.scene.canvas.GraphicsContext;

/**
 * Contrat du State Pattern : chaque phase du jeu (menu, jeu, pause,
 * victoire, game over) est un etat interchangeable.
 */
public interface GameState {

	/** Appele juste apres le changement d'etat. */
	void enter();

	/** Appele a chaque image de la boucle de jeu. */
	void update();

	/** Dessin de l'etat. */
	void draw(GraphicsContext gc);

	/** Appele juste avant le changement d'etat. */
	void exit();
}
