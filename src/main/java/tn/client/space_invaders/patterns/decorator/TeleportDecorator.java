package tn.client.space_invaders.patterns.decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Decorateur "Teleportation" : permet de se teleporter n'importe ou a l'ecran
 * d'un simple clic souris pendant 10 secondes.
 */
public class TeleportDecorator extends PlayerDecorator {

	private static final long TELEPORT_DURATION = 10000;

	public TeleportDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
		this.duration = TELEPORT_DURATION;
	}

	@Override
	public void draw(GraphicsContext gc) {
		decoratedPlayer.draw(gc);
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		gc.setStroke(Color.VIOLET);
		gc.setLineWidth(2);
		gc.strokeOval(x - 6, y - 6, w + 12, h + 12);
	}
}
