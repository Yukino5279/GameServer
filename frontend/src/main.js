import QRCode from 'qrcode';
import { api, session, saveSession, clearSession } from './api.js';
import { t, language, setLanguage } from './i18n.js';
import './styles.css';

const app = document.querySelector('#app');
const mobile = location.pathname === '/scan';
const fragmentToken = new URLSearchParams(location.hash.slice(1)).get('token');
if (mobile && fragmentToken) {
  sessionStorage.setItem('gameserver.scan', fragmentToken);
  history.replaceState(null, '', '/scan');
}
let scanToken = mobile ? sessionStorage.getItem('gameserver.scan') : null;
let tab = 'email';
let view = 'login';
let busy = false;
let player;
let notice = '';
let qr;
let qrGeneration = 0;
let pollTimer;
let countdownTimer;

const crest = '<svg viewBox="0 0 40 40" fill="none" aria-hidden="true"><path d="M20 3 36 12v17L20 38 4 29V12Z" stroke="currentColor"/><path d="m10 26 10-16 10 16h-7l-3-6-3 6Z" fill="currentColor"/></svg>';
const landscape = `<svg class="landscape" viewBox="0 0 900 950" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
<defs><linearGradient id="sky" x2="0" y2="1"><stop stop-color="#153942"/><stop offset="1" stop-color="#09161e"/></linearGradient><linearGradient id="ridge" x2="0.7" y2="1"><stop stop-color="#608a91"/><stop offset=".5" stop-color="#264b59"/><stop offset="1" stop-color="#102632"/></linearGradient><radialGradient id="glow"><stop stop-color="#a7e5dc" stop-opacity=".2"/><stop offset="1" stop-color="#a7e5dc" stop-opacity="0"/></radialGradient></defs>
<path fill="url(#sky)" d="M0 0h900v950H0z"/><circle cx="590" cy="265" r="360" fill="url(#glow)"/>
<circle cx="610" cy="235" r="63" fill="#bdd8d4" opacity=".6"/><path d="m0 630 130-161 90 40 125-191 74 81 122-218 97 141 66-17 196 267v378H0Z" fill="url(#ridge)"/>
<path d="m541 181-122 218 114-102 54 41-9-66 60 50Z" fill="#a1bdba" opacity=".55"/>
<path d="m345 318-125 191 104-84 51 45-17-66 61-5Z" fill="#88a8aa" opacity=".35"/>
<path d="m541 181-8 116-95 270 144-181 56-64Z" fill="#183642" opacity=".75"/>
<path d="m0 655 186-66 138 91 178-140 148 92 124-112 126 119v311H0Z" fill="#102832"/>
<path d="m0 760 179-43 114 80 146-52 111 55 141-77 209 37v190H0Z" fill="#0a1c26"/>
<path d="m340 950 47-119 55-8 35-52" fill="none" stroke="#a5c3be" stroke-width="2" opacity=".35"/>
<path d="m0 865 191-42 142 94 197-47 158 31 212-71v120H0Z" fill="#08151d"/>
<g fill="#06131a"><path d="m122 801 13-65 13 65h-8v34h-10v-34ZM153 840l17-87 17 87h-11v40h-12v-40ZM748 791l17-92 17 92h-11v42h-12v-42Z"/><circle cx="407" cy="822" r="6"/><path d="m401 827-4 26 6 1-1 20h5l3-20 4 20h5l-5-23-1-22Z"/><path d="m415 840 10 31" stroke="#06131a" stroke-width="3"/></g>
</svg>`;

function shell() {
  setLanguage(language);
  app.innerHTML = `<div class="page ${mobile ? 'mobile-flow' : ''}">
    <header><a class="brand" href="/" aria-label="GameServer">${crest}<span>GAMESERVER<small>${t('passport')}</small></span></a>
    <button class="language" type="button" ${busy ? 'disabled' : ''}>${language === 'zh' ? '中文 / 日本語' : '日本語 / 中文'}</button></header>
    <main class="layout"><section class="world">${landscape}<div class="world-shade"></div>
      <div class="hero"><p class="eyebrow"><span></span>${t('season')}</p><h1>${t('hero')}<br><em>${t('heroAccent')}</em></h1><p class="intro">${t('intro')}</p></div>
      <div class="coordinates"><span>✦ &nbsp; ${t('outpost')}<small>67° 18′ N &nbsp; / &nbsp; ${t('altitude')}</small></span><span class="chapter">${t('chapter')}</span></div>
    </section><section class="access"><div id="card" class="card"></div><p class="trust">◇ &nbsp; ${t('secure')}</p></section></main>
    <footer><span>${t('footer')}</span><span>${t('phase')}</span></footer></div>`;
  document.querySelector('.language').onclick = () => { setLanguage(language === 'zh' ? 'ja' : 'zh'); render(); };
}

function message() {
  const element = document.querySelector('#notice');
  if (element) { element.textContent = notice; element.hidden = !notice; }
}

function showError(error) {
  notice = t(error.message || 'REQUEST_FAILED');
  message();
}

function render() {
  shell();
  const card = document.querySelector('#card');
  if (view === 'success') {
    card.innerHTML = `<div class="success-icon">✓</div><p class="eyebrow">${t('connected')}</p><h2>${t('success')}</h2><p class="sub">${t('successHint')}</p>
      <div class="identity"><div class="avatar">${crest}</div><strong id="nickname"></strong><span id="email"></span><small id="player-id"></small></div>
      <p class="sub next">${t('next')}</p><button id="logout" class="secondary">${t('logout')}</button><p id="notice" role="alert" class="notice" hidden></p>`;
    document.querySelector('#nickname').textContent = player?.nickname || t('nickname');
    document.querySelector('#email').textContent = player?.email || '';
    document.querySelector('#player-id').textContent = t('accountId') + ' · ' + (player?.playerId ?? player?.id ?? '');
    document.querySelector('#logout').onclick = logout;
  } else if (mobile && view !== 'login') {
    renderPhone(card);
  } else {
    card.innerHTML = `<p class="eyebrow">HUNTER ACCESS / 01</p><h2>${t(mobile ? 'mobileTitle' : 'welcome')}</h2><p class="sub">${t(mobile ? 'mobileIntro' : 'subtitle')}</p>
      ${mobile ? '<span class="phone-badge">' + t('phone') + '</span>' : `<div class="tabs" role="tablist"><button id="email-tab" role="tab" aria-selected="${tab === 'email'}">${t('emailTab')}</button><button id="qr-tab" role="tab" aria-selected="${tab === 'qr'}">${t('qrTab')}</button></div>`}
      <div id="content"></div><p id="notice" class="notice" role="alert" hidden></p>`;
    if (tab === 'email' || mobile) renderForm();
    else renderQr();
    document.querySelector('#email-tab')?.addEventListener('click', () => switchTab('email'));
    document.querySelector('#qr-tab')?.addEventListener('click', () => switchTab('qr'));
  }
  message();
}

function renderForm() {
  document.querySelector('#content').innerHTML = `<form id="login-form">
    <label for="email">${t('email')}</label><div class="field"><span aria-hidden="true">@</span><input id="email" name="email" type="email" autocomplete="username" maxlength="254" required placeholder="${t('emailPlaceholder')}"></div>
    <label for="password">${t('password')}</label><div class="field"><span aria-hidden="true">⌑</span><input id="password" name="password" type="password" autocomplete="current-password" required placeholder="${t('passwordPlaceholder')}"><button id="toggle-password" type="button" aria-label="${t('show')}" aria-pressed="false">◉</button></div>
    <button class="primary" id="submit" type="submit">${t(mobile ? 'mobileLogin' : 'login')}<span aria-hidden="true">↗</span></button>
    <p class="helper">${t('existing')}</p></form>`;
  document.querySelector('#toggle-password').onclick = event => {
    const input = document.querySelector('#password');
    const visible = input.type === 'password';
    input.type = visible ? 'text' : 'password';
    event.currentTarget.setAttribute('aria-label', t(visible ? 'hide' : 'show'));
    event.currentTarget.setAttribute('aria-pressed', String(visible));
  };
  document.querySelector('#login-form').onsubmit = async event => {
    event.preventDefault();
    if (busy) return;
    busy = true;
    notice = '';
    message();
    const button = document.querySelector('#submit');
    button.disabled = true;
    button.textContent = t('loading');
    document.querySelector('.language').disabled = true;
    document.querySelectorAll('[role=tab]').forEach(item => { item.disabled = true; });
    try {
      const data = await api('/login', { email: document.querySelector('#email').value.trim(), password: document.querySelector('#password').value });
      saveSession(data);
      player = data.player;
      document.querySelector('#password').value = '';
      busy = false;
      if (mobile) await preparePhone();
      else { view = 'success'; stopQr(); render(); }
    } catch (error) {
      busy = false;
      button.disabled = false;
      button.textContent = t(mobile ? 'mobileLogin' : 'login');
      document.querySelector('.language').disabled = false;
      document.querySelectorAll('[role=tab]').forEach(item => { item.disabled = false; });
      showError(error);
    }
  };
}

function stopQr() { qrGeneration++; clearTimeout(pollTimer); clearInterval(countdownTimer); }
function switchTab(next) {
  if (busy || tab === next) return;
  stopQr(); qr = null; notice = ''; tab = next; render();
  if (next === 'qr') createQr();
}

function renderQr() {
  document.querySelector('#content').innerHTML = `<div class="qr-view"><p class="qr-title">${t('qrTitle')}</p>
    <div class="qr-frame"><canvas id="qr-canvas" aria-label="${t('qrLabel')}"></canvas><div id="qr-overlay">${t('loading')}</div></div>
    <p id="qr-status" role="status"></p><p class="qr-hint">${t('qrHint')}</p><div class="qr-actions"><span id="countdown"></span><button id="refresh-qr" type="button">${t('refresh')} ↻</button></div>
    <p class="local-warning" id="local-warning" hidden>${t('localWarning')}</p></div>`;
  document.querySelector('#refresh-qr').onclick = createQr;
  if (qr) updateQr();
}

async function updateQr() {
  const snapshot = qr;
  const canvas = document.querySelector('#qr-canvas');
  if (!canvas || !snapshot) return;
  await QRCode.toCanvas(canvas, snapshot.qrContent, { width: 200, margin: 2, errorCorrectionLevel: 'M', color: { dark: '#11252c', light: '#ffffff' } });
  if (qr !== snapshot || !canvas.isConnected) return;
  const terminal = ['EXPIRED', 'CANCELLED'].includes(qr.status);
  const overlay = document.querySelector('#qr-overlay');
  overlay.hidden = !terminal;
  overlay.textContent = t(qr.status);
  document.querySelector('#qr-status').textContent = t(qr.status);
  document.querySelector('#local-warning').hidden = !['localhost', '127.0.0.1', '[::1]'].includes(new URL(qr.qrContent).hostname);
  tick();
}

function tick() {
  if (!qr) return;
  const left = Math.max(0, Math.ceil((Date.parse(qr.expireAt) - Date.now()) / 1000));
  const countdown = document.querySelector('#countdown');
  if (countdown) countdown.textContent = t('remaining') + ' ' + Math.floor(left / 60).toString().padStart(2, '0') + ':' + (left % 60).toString().padStart(2, '0');
  if (left === 0 && qr.status !== 'EXPIRED') {
    qr.status = 'EXPIRED'; stopQr(); updateQr();
  }
}

async function createQr() {
  stopQr();
  const generation = qrGeneration;
  qr = null; notice = '';
  render();
  try {
    const data = await api('/qrcode-login', {});
    if (generation !== qrGeneration || tab !== 'qr') return;
    qr = { ...data, status: 'PENDING' };
    await updateQr();
    countdownTimer = setInterval(tick, 1000);
    pollTimer = setTimeout(() => poll(generation), 1500);
  } catch (error) {
    if (generation !== qrGeneration) return;
    const overlay = document.querySelector('#qr-overlay');
    if (overlay) overlay.textContent = t('qrError');
    showError(error);
  }
}

async function poll(generation) {
  if (generation !== qrGeneration || !qr) return;
  try {
    const data = await api('/qrcode-login/poll', { qrToken: qr.qrToken, pollToken: qr.pollToken });
    if (generation !== qrGeneration) return;
    notice = '';
    if (data.status === 'CONFIRMED') {
      saveSession(data); player = data.player; view = 'success'; stopQr(); render(); return;
    }
    qr.status = data.status;
    await updateQr();
    message();
    if (['EXPIRED', 'CANCELLED'].includes(data.status)) { stopQr(); return; }
  } catch (error) {
    if (generation !== qrGeneration) return;
    notice = t(error.message) + ' ' + t('qrLost'); message();
    if (error.status === 400) { stopQr(); return; }
  }
  if (generation === qrGeneration) pollTimer = setTimeout(() => poll(generation), 2000);
}

async function preparePhone() {
  if (!scanToken || !/^[A-Za-z0-9_-]{43}$/.test(scanToken)) { view = 'invalid'; render(); return; }
  if (!session()) { view = 'login'; render(); return; }
  view = 'loading'; notice = ''; render();
  try {
    player = await api('/me', undefined, true, 'GET');
    await api('/qrcode-login/scan', { qrToken: scanToken }, true);
    view = 'confirm';
  } catch (error) {
    if (error.status === 401 || (error.status === 400 && !session())) {
      clearSession(); view = 'login';
    } else view = error.status === 400 ? 'invalid' : 'phone-error';
    notice = t(error.message);
  }
  render();
}

function renderPhone(card) {
  const title = { confirm: 'mobileTitle', approved: 'approved', cancelled: 'cancelled', invalid: 'invalid', loading: 'loading', 'phone-error': 'REQUEST_FAILED' }[view];
  const hint = { confirm: 'mobileHint', approved: 'approvedHint', cancelled: 'cancelledHint', invalid: 'invalidHint' }[view];
  card.innerHTML = `<div class="success-icon">${view === 'approved' ? '✓' : view === 'confirm' ? '▣' : '◇'}</div><p class="eyebrow">${t('phone')}</p><h2>${t(title)}</h2>
    <p class="sub">${hint ? t(hint) : ''}</p>
    ${view === 'confirm' ? `<div class="identity"><strong id="phone-name"></strong><span id="phone-email"></span></div><button id="confirm" class="primary">${t('confirm')}<span aria-hidden="true">↗</span></button><button id="cancel" class="secondary">${t('cancel')}</button>` : ''}
    ${view === 'phone-error' ? '<button id="retry" class="primary">' + t('retry') + '</button>' : ''}
    ${['invalid', 'approved', 'cancelled'].includes(view) ? '<a class="back" href="/">' + t('back') + ' →</a>' : ''}
    <p id="notice" role="alert" class="notice" hidden></p>`;
  if (view === 'confirm') {
    document.querySelector('#phone-name').textContent = player?.nickname || t('nickname');
    const email = player?.email || '';
    document.querySelector('#phone-email').textContent = email.replace(/^(.{1,2})[^@]*(@.*)$/, '$1***$2');
    document.querySelector('#confirm').onclick = () => phoneAction('confirm');
    document.querySelector('#cancel').onclick = () => phoneAction('cancel');
  }
  document.querySelector('#retry')?.addEventListener('click', preparePhone);
}

async function phoneAction(action) {
  if (busy) return;
  busy = true; notice = ''; message();
  document.querySelectorAll('#confirm, #cancel, .language').forEach(element => { element.disabled = true; });
  try {
    await api('/qrcode-login/' + action, { qrToken: scanToken }, true);
    sessionStorage.removeItem('gameserver.scan');
    view = action === 'confirm' ? 'approved' : 'cancelled';
  } catch (error) {
    notice = t(error.message);
    if (error.status === 401 || !session()) view = 'login';
    else if (error.status === 400) view = 'invalid';
  }
  busy = false; render();
}

async function logout() {
  if (busy) return;
  busy = true;
  document.querySelector('#logout').disabled = true;
  try {
    await api('/logout', undefined, true);
    clearSession(); player = null; view = 'login'; notice = '';
  } catch (error) {
    notice = t(error.message);
    if (error.status === 401 || !session()) { clearSession(); view = 'login'; }
  }
  busy = false; render();
}

async function boot() {
  if (mobile) { await preparePhone(); return; }
  render();
  if (!session()) return;
  busy = true;
  document.querySelector('#submit').disabled = true;
  try {
    player = await api('/me', undefined, true, 'GET');
    view = 'success';
  } catch (error) { notice = t(error.message); }
  busy = false; render();
}
window.addEventListener('pagehide', stopQr);
window.addEventListener('hashchange', () => {
  if (!mobile || busy) return;
  const token = new URLSearchParams(location.hash.slice(1)).get('token');
  if (!token) return;
  scanToken = token;
  sessionStorage.setItem('gameserver.scan', token);
  history.replaceState(null, '', '/scan');
  preparePhone();
});
window.addEventListener('pageshow', event => {
  if (event.persisted && tab === 'qr' && view === 'login') createQr();
});
boot();
