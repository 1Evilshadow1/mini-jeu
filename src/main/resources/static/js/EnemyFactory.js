// Port Java -> JavaScript de SpaceGame/EnemyFactory.java
// ===== PATTERN FACTORY METHOD : les sous-classes choisissent l'alien a creer =====
import { SmallAlien, BigAlien } from './Enemy.js';
import { Wave } from './Wave.js';

export class EnemyFactory {
  /** Methode fabrique : chaque sous-classe choisit l'alien a creer. */
  createEnemy(x, y) {
    throw new Error('createEnemy doit etre implementee par la sous-classe');
  }

  createRow(y) {
    const row = new Wave();
    for (let i = 0; i < 8; i++) {
      row.add(this.createEnemy(60 + i * 55, y));
    }
    return row;
  }
}

export class SmallFactory extends EnemyFactory {
  createEnemy(x, y) {
    return new SmallAlien(x, y);
  }
}

export class BigFactory extends EnemyFactory {
  createEnemy(x, y) {
    return new BigAlien(x, y);
  }
}
