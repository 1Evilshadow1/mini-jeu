// Port Java -> JavaScript de SpaceGame/Enemy.java
// L'interface Enemy devient une classe de base Alien (contrat commun) :
// un alien seul OU un groupe d'aliens (Wave) expose les memes methodes.

// Rectangle simplifie, equivalent de java.awt.Rectangle.
export class Rect {
  constructor(x, y, width, height) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
  }
}

// Rectangle.intersects(x, y, w, h) de java.awt
export function intersects(rect, x, y, width, height) {
  return rect.x < x + width && x < rect.x + rect.width
      && rect.y < y + height && y < rect.y + rect.height;
}

// Rectangle.union(r)
export function union(a, b) {
  const x = Math.min(a.x, b.x);
  const y = Math.min(a.y, b.y);
  return new Rect(x, y,
      Math.max(a.x + a.width, b.x + b.width) - x,
      Math.max(a.y + a.height, b.y + b.height) - y);
}

export class Alien {
  constructor(x, y, hp, color) {
    this.x = x;
    this.y = y;
    this.hp = hp;
    this.color = color;
  }

  draw(ctx) {
    ctx.fillStyle = this.color;
    ctx.beginPath();
    ctx.ellipse(this.x + 15, this.y + 12, 15, 12, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#000';
    ctx.fillText(String(this.hp), this.x + 12, this.y + 17);
  }

  move(dx, dy) {
    this.x += dx;
    this.y += dy;
  }

  hit(bullet) {
    if (!intersects(this.bounds(), bullet.x, bullet.y, 2 + bullet.damage * 2, 10)) {
      return false;
    }
    this.hp -= bullet.damage;
    return true;
  }

  isDead() {
    return this.hp <= 0;
  }

  bounds() {
    return new Rect(this.x, this.y, 30, 25);
  }
}

export class SmallAlien extends Alien {
  constructor(x, y) {
    super(x, y, 1, 'green');
  }
}

export class BigAlien extends Alien {
  constructor(x, y) {
    super(x, y, 3, 'red');
  }
}
