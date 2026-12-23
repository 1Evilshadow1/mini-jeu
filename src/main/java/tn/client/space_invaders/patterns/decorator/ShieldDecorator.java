package tn.client.space_invaders.patterns.decorator;

import tn.client.space_invaders.services.GameLogger;

/**
 * Decorateur "Bouclier" : absorbe le premier tir ennemi recu.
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
			GameLogger.getInstance().info("Le bouclier a absorbe le tir !");
			return false;
		}
		return decoratedPlayer.takeHit();
	}
}
