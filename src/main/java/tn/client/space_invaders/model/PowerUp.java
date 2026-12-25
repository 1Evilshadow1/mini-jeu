package tn.client.space_invaders.model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import tn.client.space_invaders.view.Assets;

/**
 * Entite bonus qui tombe apres la destruction d'une distraction. Le type du bonus
 * determine le decorateur ou l'effet tunisien applique au joueur.
 */
public class PowerUp extends GameObject {

	public enum PowerUpType {
		RAPID_FIRE,
		SHIELD, // Bouclier Sidi Mehrez
		TRIPLE_SHOT,
		SPEED_BOOST,
		TELEPORT,
		LASER,
		DEFENSE_LINE,
		DA3WET_EL_OMM, // Elimine tous les ennemis a l'ecran
		DIPLOMA // Score double
	}

	private final PowerUpType type;
	private final int fallSpeed = 3;
	private boolean active = true;

	public PowerUp(int x, int y, PowerUpType type) {
		super(x, y, 30, 30);
		this.type = type;
	}

	@Override
	public void update() {
		y += fallSpeed;
		if (y > 600) {
			active = false;
		}
	}

	@Override
	public void draw(GraphicsContext gc) {
		Assets.drawPowerUp(gc, x, y, width, height, type);
	}

	/** Teste la collision avec un rectangle (le joueur). */
	public boolean checkCollision(int px, int py, int pw, int ph) {
		return x < px + pw && x + width > px && y < py + ph && y + height > py;
	}

	public PowerUpType getType() {
		return type;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public static Color colorOf(PowerUpType type) {
		return switch (type) {
			case RAPID_FIRE -> Color.ORANGERED;
			case SHIELD -> Color.web("#00B4D8"); // Bouclier Sidi Mehrez
			case TRIPLE_SHOT -> Color.MAGENTA;
			case SPEED_BOOST -> Color.YELLOW;
			case TELEPORT -> Color.VIOLET;
			case LASER -> Color.web("#E63946");
			case DEFENSE_LINE -> Color.LIMEGREEN;
			case DA3WET_EL_OMM -> Color.web("#FFBE0B"); // Lumiere doree
			case DIPLOMA -> Color.web("#2A9D8F"); // Diplome
		};
	}
}
