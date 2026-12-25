package tn.client.space_invaders.patterns.decorator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import tn.client.space_invaders.core.Game;
import tn.client.space_invaders.model.Projectile;
import tn.client.space_invaders.patterns.factory.EntityFactory;

/**
 * Decorateur "Ligne de defense" : cree une ligne horizontale de tourelles
 * qui tirent simultanement pendant une periode donnee (8 secondes).
 */
public class DefenseLineDecorator extends PlayerDecorator {

	public static final int TURRET_COUNT = 6;
	private static final long VOLLEY_INTERVAL = 600;

	private final int lineY;
	private long lastVolleyTime;

	public DefenseLineDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
		this.lineY = Math.max(40, Math.min(Game.HEIGHT - 40, decoratedPlayer.getY() + decoratedPlayer.getHeight() / 2));
		this.lastVolleyTime = 0;
	}

	@Override
	public List<Projectile> shootDefenseVolley() {
		List<Projectile> result = new ArrayList<>(decoratedPlayer.shootDefenseVolley());
		long now = System.currentTimeMillis();
		if (now - lastVolleyTime >= VOLLEY_INTERVAL) {
			lastVolleyTime = now;
			boolean down = isFacingDown();
			int originY = down ? lineY + 10 : lineY - 18;
			int dy = down ? 12 : -12;
			int spacing = Game.WIDTH / (TURRET_COUNT + 1);
			for (int i = 1; i <= TURRET_COUNT; i++) {
				int tx = i * spacing - 2;
				result.add(EntityFactory.createProjectile(tx, originY, dy));
			}
		}
		return result.isEmpty() ? Collections.emptyList() : result;
	}

	@Override
	public void draw(GraphicsContext gc) {
		decoratedPlayer.draw(gc);

		gc.save();
		gc.setStroke(Color.LIMEGREEN);
		gc.setLineWidth(2);
		gc.setLineDashes(10, 6);
		gc.strokeLine(20, lineY, Game.WIDTH - 20, lineY);
		gc.setLineDashes();

		int spacing = Game.WIDTH / (TURRET_COUNT + 1);
		for (int i = 1; i <= TURRET_COUNT; i++) {
			int cx = i * spacing;
			gc.setFill(Color.LIMEGREEN);
			gc.fillOval(cx - 8, lineY - 8, 16, 16);
			gc.setFill(Color.WHITE);
			gc.fillRect(cx - 2, isFacingDown() ? lineY : lineY - 12, 4, 12);
		}
		gc.restore();
	}

	public int getLineY() {
		return lineY;
	}
}
