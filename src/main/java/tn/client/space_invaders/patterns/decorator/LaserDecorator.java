package tn.client.space_invaders.patterns.decorator;

import java.util.List;

import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.factory.EntityFactory;

/**
 * Decorateur "Laser" : remplace le tir classique par un rayon laser perforant
 * qui traverse tous les ennemis sur sa trajectoire.
 */
public class LaserDecorator extends PlayerDecorator {

	private static final int LASER_SPEED = 20;
	private static final int LASER_HEIGHT = 48;

	public LaserDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
	}

	@Override
	protected List<Projectile> createProjectiles() {
		int center = decoratedPlayer.getX() + decoratedPlayer.getWidth() / 2 - 4;
		boolean down = decoratedPlayer.isFacingDown();
		int originY = down ? decoratedPlayer.getY() + decoratedPlayer.getHeight()
				: decoratedPlayer.getY() - LASER_HEIGHT;
		int dy = down ? LASER_SPEED : -LASER_SPEED;
		return List.of(EntityFactory.createLaserBeam(center, originY, dy));
	}
}
