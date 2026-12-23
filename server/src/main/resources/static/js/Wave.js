// Port Java -> JavaScript de SpaceGame/Wave.java
// ===== PATTERN COMPOSITE : une vague contient des aliens ou d'autres vagues =====
import { Rect, union } from './Enemy.js';

export class Wave {
  constructor() {
    this.children = [];
  }

  add(enemy) {
    this.children.push(enemy);
  }

  draw(ctx) {
    for (const enemy of this.children) {
      enemy.draw(ctx);
    }
  }

  move(dx, dy) {
    for (const enemy of this.children) {
      enemy.move(dx, dy);
    }
  }

  hit(bullet) {
    for (const enemy of this.children) {
      if (enemy.hit(bullet)) {
        if (enemy.isDead()) {
          this.children.splice(this.children.indexOf(enemy), 1);
        }
        return true; // on sort tout de suite de la boucle
      }
    }
    return false;
  }

  isDead() {
    return this.children.length === 0;
  }

  bounds() {
    let rect = null;
    for (const enemy of this.children) {
      rect = rect === null ? enemy.bounds() : union(rect, enemy.bounds());
    }
    return rect === null ? new Rect(0, 0, 0, 0) : rect;
  }
}
