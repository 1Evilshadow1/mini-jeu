package tn.client.space_invaders.model;

import javafx.scene.canvas.GraphicsContext;

/**
 * Contrat commun du Composite Pattern : une feuille (un ennemi, un
 * projectile) et un noeud composite (une escouade) l'implementent
 * de la meme facon.
 */
public interface GameComponent {

	void update();

	void draw(GraphicsContext gc);

	int getX();

	int getY();

	int getWidth();

	int getHeight();
}
