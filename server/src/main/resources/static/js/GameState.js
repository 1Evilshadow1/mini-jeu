// Port Java -> JavaScript de SpaceGame/GameState.java
// ===== PATTERN STATE : chaque ecran du jeu est un etat =====
import { BigFactory, SmallFactory } from './EnemyFactory.js';
import { Wave } from './Wave.js';
import { BasicGun, DoubleShot, PowerShot } from './Weapon.js';

export class MenuState {
  update(game) {
  }

  draw(ctx) {
    ctx.fillStyle = '#fff';
    ctx.font = '18px monospace';
    ctx.fillText('SPACE GAME - appuyez sur ENTREE', 190, 260);
    ctx.font = '12px monospace';
    ctx.fillText('Fleches : bouger | Espace : tirer | 1 : double tir | 2 : tir puissant', 100, 290);
  }

  keyPressed(game, key) {
    if (key === 'Enter') {
      game.changeState(new PlayingState(game.config));
    }
  }
}

export class PlayingState {
  constructor(config = { playerSpeed: 5, bulletSpeed: 8, width: 600, height: 550 }) {
    this.config = config;
    this.x = 280;
    this.army = new Wave();
    this.bullets = [];
    this.doubleShot = false;
    this.powerShot = false;
    this.weapon = new BasicGun();
    this.speed = 1;
    this.score = 0;
    this.kills = 0;

    // Factory : le jeu ne fait jamais "new SmallAlien()"
    this.army.add(new BigFactory().createRow(40));
    this.army.add(new SmallFactory().createRow(90));
    this.army.add(new SmallFactory().createRow(140));
  }

  update(game) {
    const width = this.config.width;
    const height = this.config.height;

    if (game.keys.has('ArrowLeft')) {
      this.x = Math.max(0, this.x - this.config.playerSpeed);
    }
    if (game.keys.has('ArrowRight')) {
      this.x = Math.min(width - 40, this.x + this.config.playerSpeed);
    }

    this.army.move(this.speed, 0); // Composite : un seul appel
    const rect = this.army.bounds();
    if (rect.x <= 0 || rect.x + rect.width >= width) {
      this.speed = -this.speed;
      this.army.move(this.speed, 20);
    }

    for (let i = this.bullets.length - 1; i >= 0; i--) {
      const bullet = this.bullets[i];
      bullet.y -= this.config.bulletSpeed;
      const hit = this.army.hit(bullet);
      if (hit) {
        this.score += bullet.damage * 10;
        this.kills++;
      }
      if (hit || bullet.y < 0) {
        this.bullets.splice(i, 1);
      }
    }

    const bounds = this.army.bounds();
    if (this.army.isDead()) {
      game.changeState(new EndState('GAGNE !', this.score, game.config));
    } else if (bounds.y + bounds.height >= height - 50) {
      game.changeState(new EndState('PERDU !', this.score, game.config));
    }
  }

  draw(ctx) {
    ctx.fillStyle = 'cyan';
    ctx.fillRect(this.x, this.config.height - 40, 40, 20);
    this.army.draw(ctx);
    ctx.fillStyle = 'yellow';
    for (const bullet of this.bullets) {
      ctx.fillRect(bullet.x, bullet.y, 2 + bullet.damage * 2, 10);
    }
    ctx.fillStyle = '#fff';
    ctx.font = '14px monospace';
    ctx.fillText('Arme : ' + this.weapon.name(), 10, 20);
    ctx.fillText('Score : ' + this.score, 10, 40);
  }

  keyPressed(game, key) {
    if (key === 'Space') {
      this.bullets.push(...this.weapon.fire(this.x + 18, 500));
    }
    if (key === 'Digit1') {
      this.doubleShot = !this.doubleShot;
      this.buildWeapon();
    }
    if (key === 'Digit2') {
      this.powerShot = !this.powerShot;
      this.buildWeapon();
    }
  }

  // Decorator : on empile les bonus a l'execution
  buildWeapon() {
    this.weapon = new BasicGun();
    if (this.doubleShot) {
      this.weapon = new DoubleShot(this.weapon);
    }
    if (this.powerShot) {
      this.weapon = new PowerShot(this.weapon);
    }
  }
}

export class EndState {
  constructor(message, score = 0, config = {}) {
    this.message = message;
    this.score = score;
    this.config = config;
  }

  update(game) {
  }

  draw(ctx) {
    ctx.fillStyle = '#fff';
    ctx.font = '18px monospace';
    ctx.fillText(this.message + '  (ENTREE pour rejouer)', 200, 260);
    ctx.font = '14px monospace';
    ctx.fillText('Score : ' + this.score, 250, 290);
  }

  keyPressed(game, key) {
    if (key === 'Enter') {
      game.changeState(new PlayingState(this.config));
    }
  }
}
