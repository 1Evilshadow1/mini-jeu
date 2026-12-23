package tn.client.space_invaders.patterns.decorator;

import java.util.ArrayList;
import java.util.List;

import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.factory.EntityFactory;

/**
 * Decorateur "Tir triple" : chaque tir genere trois projectiles.
 */
public class TripleShotDecorator extends PlayerDecorator {

	public TripleShotDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
	}

	@Override
	protected List<Projectile> createProjectiles() {
		List<Projectile> bullets = new ArrayList<>(super.createProjectiles());
		int center = decoratedPlayer.getX() + decoratedPlayer.getWidth() / 2 - 2;
		bullets.add(EntityFactory.createProjectile(center - 18, decoratedPlayer.getY() - 12));
		bullets.add(EntityFactory.createProjectile(center + 18, decoratedPlayer.getY() - 12));
		return bullets;
	}
}
