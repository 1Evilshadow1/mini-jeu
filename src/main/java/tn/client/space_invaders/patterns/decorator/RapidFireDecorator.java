package tn.client.space_invaders.patterns.decorator;

/**
 * Decorateur "Tir rapide" : reduit le temps de recharge entre deux tirs.
 */
public class RapidFireDecorator extends PlayerDecorator {

	private static final long RAPID_COOLDOWN = 140;

	public RapidFireDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
	}

	@Override
	public long getShootCooldown() {
		return RAPID_COOLDOWN;
	}
}
