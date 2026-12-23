package tn.client.space_invaders.patterns.decorator;

/**
 * Decorateur "Boost de vitesse" : le joueur se deplace plus vite.
 */
public class SpeedBoostDecorator extends PlayerDecorator {

	private static final int EXTRA_SPEED = 6;

	public SpeedBoostDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
	}

	@Override
	public void update() {
		decoratedPlayer.update();
		decoratedPlayer.boost(EXTRA_SPEED);
	}
}
