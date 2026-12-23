package tn.client.space_invaders.model;

import javafx.scene.canvas.GraphicsContext;

/** Classe de base des objets du jeu (position et dimensions). */
public abstract class GameObject implements GameComponent {

	protected int x;
	protected int y;
	protected int width;
	protected int height;

	public GameObject(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
	}

	@Override
	public abstract void update();

	@Override
	public abstract void draw(GraphicsContext gc);

	@Override
	public int getX() {
		return x;
	}

	@Override
	public int getY() {
		return y;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}

	public void setX(int x) {
		this.x = x;
	}

	public void setY(int y) {
		this.y = y;
	}
}
