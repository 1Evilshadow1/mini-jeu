// Port Java -> JavaScript de SpaceGame/Weapon.java
// ===== PATTERN DECORATOR : ajouter des bonus a l'arme =====
export class Bullet {
  constructor(x, y, damage) {
    this.x = x;
    this.y = y;
    this.damage = damage;
  }
}

// Arme de base (equivalent de l'interface Weapon).
export class BasicGun {
  fire(x, y) {
    return [new Bullet(x, y, 1)];
  }

  name() {
    return 'Simple';
  }
}

// Decorateur abstrait : il empile un bonus sur une arme deja construite.
export class WeaponDecorator {
  constructor(wrapped) {
    this.wrapped = wrapped;
  }

  fire(x, y) {
    return this.wrapped.fire(x, y);
  }

  name() {
    return this.wrapped.name();
  }
}

export class DoubleShot extends WeaponDecorator {
  fire(x, y) {
    const bullets = this.wrapped.fire(x - 12, y);
    bullets.push(...this.wrapped.fire(x + 12, y));
    return bullets;
  }

  name() {
    return this.wrapped.name() + ' + Double';
  }
}

export class PowerShot extends WeaponDecorator {
  fire(x, y) {
    const bullets = this.wrapped.fire(x, y);
    for (const bullet of bullets) {
      bullet.damage += 2;
    }
    return bullets;
  }

  name() {
    return this.wrapped.name() + ' + Puissant';
  }
}
