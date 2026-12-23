// Point d'entree du client : recupere la configuration du serveur,
// demarre le jeu et gere le classement (API REST Spring Boot).

import { Game } from './Game.js';

const canvas = document.getElementById('game');
const scoreLabel = document.getElementById('score');
const weaponLabel = document.getElementById('weapon');
const playerNameInput = document.getElementById('player-name');
const leaderboardBody = document.getElementById('leaderboard-body');
const statusLabel = document.getElementById('status');

const DEFAULT_CONFIG = { title: 'Space Game', width: 600, height: 550, playerSpeed: 5, bulletSpeed: 8 };

async function loadConfig() {
  try {
    const response = await fetch('/api/game/config');
    if (!response.ok) {
      throw new Error('HTTP ' + response.status);
    }
    return await response.json();
  } catch (error) {
    console.warn('Configuration du serveur indisponible, valeurs par defaut utilisees.', error);
    return DEFAULT_CONFIG;
  }
}

async function loadLeaderboard() {
  try {
    const response = await fetch('/api/leaderboard');
    const scores = await response.json();
    leaderboardBody.innerHTML = '';
    if (scores.length === 0) {
      const row = leaderboardBody.insertRow();
      const cell = row.insertCell();
      cell.colSpan = 3;
      cell.textContent = 'Aucun score enregistre pour le moment';
      return;
    }
    for (const entry of scores) {
      const row = leaderboardBody.insertRow();
      row.insertCell().textContent = entry.name;
      row.insertCell().textContent = entry.score;
      row.insertCell().textContent = new Date(entry.date).toLocaleString();
    }
  } catch (error) {
    console.warn('Classement indisponible.', error);
  }
}

async function submitScore(score) {
  const name = playerNameInput.value.trim() || 'Joueur';
  try {
    const response = await fetch('/api/leaderboard', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, score })
    });
    if (!response.ok) {
      throw new Error('HTTP ' + response.status);
    }
    const result = await response.json();
    statusLabel.textContent = 'Score ' + result.score + ' enregistre - rang #' + result.rank;
  } catch (error) {
    statusLabel.textContent = 'Score non enregistre (' + error.message + ')';
  }
  await loadLeaderboard();
}

(async function main() {
  const config = await loadConfig();
  document.getElementById('game-title').textContent = config.title;
  document.getElementById('controls').textContent = (config.controls || []).join(' | ');

  const game = new Game(canvas, config);
  game.onGameOver = (score) => {
    scoreLabel.textContent = 'Score : ' + score;
    submitScore(score);
  };
  game.start();

  // Affichage continu du score et de l'arme courante.
  setInterval(() => {
    if (game.state && typeof game.state.score === 'number') {
      scoreLabel.textContent = 'Score : ' + game.state.score;
    }
    if (game.state && game.state.weapon) {
      weaponLabel.textContent = 'Arme : ' + game.state.weapon.name();
    }
  }, 200);

  await loadLeaderboard();
})();
