package tn.client.space_invaders.model;

/** Description d'un niveau : grille d'ennemis, vitesse et cadence de tir. */
public class Level {

	public final int levelNumber;
	public final int numRows;
	public final int numCols;
	public final int startX;
	public final int startY;
	public final int colSpacing;
	public final int rowSpacing;
	public final int enemySpeed;
	public final double enemyFireRate;
	public final int scorePerEnemy;

	public Level(int levelNumber, int rows, int cols, int startX, int startY, int colSpacing, int rowSpacing,
			int enemySpeed, double enemyFireRate, int scorePerEnemy) {
		this.levelNumber = levelNumber;
		this.numRows = rows;
		this.numCols = cols;
		this.startX = startX;
		this.startY = startY;
		this.colSpacing = colSpacing;
		this.rowSpacing = rowSpacing;
		this.enemySpeed = enemySpeed;
		this.enemyFireRate = enemyFireRate;
		this.scorePerEnemy = scorePerEnemy;
	}
}
