package tn.client.space_invaders.patterns.decorator;

/**
 * Decorateur "Diplome" : double les points gagnes (Moyenne x2) pendant 10 s.
 */
public class DiplomaDecorator extends PlayerDecorator {

	private static final long DIPLOMA_DURATION = 10000;

	public DiplomaDecorator(Player decoratedPlayer) {
		super(decoratedPlayer);
		this.duration = DIPLOMA_DURATION;
	}
}
