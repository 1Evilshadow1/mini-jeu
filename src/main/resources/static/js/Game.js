// Port Java -> JavaScript de SpaceGame/Game.java
// Boucle de jeu (requestAnimationFrame remplace le javax.swing.Timer)
// et gestion du clavier (les touches enfoncees sont memorisees dans game.keys).

import { MenuState, EndState } from './GameState.js';

export class Game {
  constructor(canvas, config = {}) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d');
    this.config = Object.assign({ width: 600, height: 550, playerSpeed: 5, bulletSpeed: 8 }, config);
    this.state = new MenuState(); // etat courant (pattern State)
    this.keys = new Set(); // touches enfoncees
    this.onGameOver = null; // callback appele quand une partie se termine
    this.lastTime = 0;

    canvas.width = this.config.width;
    canvas.height = this.config.height;

    window.addEventListener('keydown', (e) => {
      if (['ArrowLeft', 'ArrowRight', 'Space', 'Enter'].includes(e.code)) {
        e.preventDefault(); // empeche le scroll de la page
      }
      this.keys.add(e.code);
      this.state.keyPressed(this, e.code);
    });

    window.addEventListener('keyup', (e) => {
      this.keys.delete(e.code);
    });
  }

  changeState(state) {
    this.state = state;
    if (state instanceof EndState && this.onGameOver) {
      this.onGameOver(state.score);
    }
  }

  update(dt) {
    this.state.update(this);
  }

  draw() {
    const ctx = this.ctx;
    ctx.fillStyle = '#000';
    ctx.fillRect(0, 0, this.config.width, this.config.height);
    this.state.draw(ctx);
  }

  start() {
    const loop = (time) => {
      const dt = this.lastTime ? time - this.lastTime : 16;
      this.lastTime = time;
      // On limite le pas de temps pour que la simulation reste stable.
      this.update(Math.min(dt, 50));
      this.draw();
      requestAnimationFrame(loop);
    };
    requestAnimationFrame(loop);
  }
}
