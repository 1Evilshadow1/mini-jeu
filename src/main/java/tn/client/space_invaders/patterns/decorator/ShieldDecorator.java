package tn.client.space_invaders.patterns.decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import tn.client.space_invaders.services.GameLogger;

/**
 * Decorateur "Bouclier Sidi Mehrez" : absorbe le premier tir ennemi recu
 * et affiche une aura protectrice turquoise et doree autour de l'etudiant.
 */
public class ShieldDecorator extends PlayerDecorator {

	private boolean consumed;

	public ShieldDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
	}

	@Override
	public boolean takeHit() {
		if (!consumed) {
			consumed = true;
			GameLogger.getInstance().info("Bouclier Sidi Mehrez a absorbe le tir !");
			return false;
		}
		return decoratedPlayer.takeHit();
	}

	@Override
	public void draw(GraphicsContext gc) {
		decoratedPlayer.draw(gc);
		if (!consumed) {
			int x = getX();
			int y = getY();
			int w = getWidth();
			int h = getHeight();
			gc.save();
			gc.setFill(Color.rgb(0, 180, 216, 0.22));
			gc.fillOval(x - 10, y - 10, w + 20, h + 20);
			gc.setStroke(Color.GOLD);
			gc.setLineWidth(2.4);
			gc.strokeOval(x - 9, y - 9, w + 18, h + 18);
			gc.restore();
		}
	}
}
