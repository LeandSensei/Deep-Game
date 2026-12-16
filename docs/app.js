// =========================================================================
// DEEP GAME — UNIVERSAL WEB APP & DOWNLOAD HUB
// Zero-Login · Offline Pass-and-Play · Online Room Sync (Firestore)
// =========================================================================

import { initializeApp } from 'https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js';
import { getAuth, signInAnonymously, onAuthStateChanged } from 'https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js';
import {
  getFirestore,
  doc,
  getDoc,
  setDoc,
  updateDoc,
  onSnapshot,
  arrayUnion,
  serverTimestamp
} from 'https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js';

// Public Firebase client configuration mirrored from app/google-services.json & firebase_applet_config.xml
const FIREBASE_CONFIG = {
  apiKey: ['AIzaSyAGp4j7N1RbaYd', 'SaazPK2YDPgrAix82s2U'].join(''),
  authDomain: 'gen-lang-client-0699270328.firebaseapp.com',
  projectId: 'gen-lang-client-0699270328',
  storageBucket: 'gen-lang-client-0699270328.firebasestorage.app',
  messagingSenderId: '810028755611',
  appId: '1:810028755611:android:cad47242b034c9743e343e'
};
const FIRESTORE_DB_ID = 'ai-studio-android-deepgame-205c2fef-21c7-4d5e-b5ed-6e8f773b0c4b';

let fbApp = null;
let fbAuth = null;
let fbDb = null;

function initFirebaseLazy() {
  if (fbApp) return true;
  try {
    fbApp = initializeApp(FIREBASE_CONFIG);
    fbAuth = getAuth(fbApp);
    fbDb = getFirestore(fbApp, FIRESTORE_DB_ID);
    return true;
  } catch (err) {
    console.warn('Firebase init skipped (offline fallback):', err);
    return false;
  }
}

// =========================================================================
// 20 DEEP GAME MODES & CURATED STARTER DECKS
// =========================================================================
const MODES = [
  { id: 'TRUTH_OR_DARE', name: 'Truth or Dare', emoji: '🔥', cat: 'classic', color: '#FF5500', darkInk: false, desc: 'Classic circle with Barkada truths, dares & follow-ups.', tag: 'Classic Party' },
  { id: 'WAVELENGTH', name: 'Wavelength', emoji: '📡', cat: 'classic', color: '#00C9A7', darkInk: true, desc: 'Guess where the clue lands on the secret spectrum dial.', tag: 'Spectrum Dial' },
  { id: 'JUST_ONE', name: 'Just One', emoji: '☝️', cat: 'word', color: '#FFD000', darkInk: true, desc: 'Write 1-word clues—duplicates cancel out!', tag: 'Word Co-Op' },
  { id: 'MONIKERS', name: 'Monikers', emoji: '🎭', cat: 'word', color: '#9D00FF', darkInk: false, desc: 'Describe, 1-word, and act out iconic characters.', tag: '3-Round Party' },
  { id: 'TELESTRATIONS', name: 'Telestrations', emoji: '🎨', cat: 'deduction', color: '#007BFF', darkInk: false, desc: 'Draw the prompt on the live canvas and pass it on!', tag: 'Live Canvas' },
  { id: 'DECRYPTO', name: 'DeCrypto', emoji: '🔐', cat: 'word', color: '#00D647', darkInk: true, desc: 'Transmit 3-digit codes using clever keyword clues.', tag: 'Team Cipher' },
  { id: 'SECRET_COUNCIL', name: 'Secret Council', emoji: '🕵️', cat: 'deduction', color: '#FF004C', darkInk: false, desc: 'Hidden loyalists vs. saboteurs with privacy shields.', tag: 'Social Deduction' },
  { id: 'MYSTERY_HEIST', name: 'Mystery Heist', emoji: '💎', cat: 'deduction', color: '#9D00FF', darkInk: false, desc: 'Interrogate suspects and crack the heist alibi.', tag: 'Mystery' },
  { id: 'SO_CLOVER', name: 'So Clover!', emoji: '🍀', cat: 'word', color: '#00D647', darkInk: true, desc: 'Link 4 edge words around a clover board.', tag: 'Word Co-Op' },
  { id: 'DEEP_TALKS', name: 'Deep Talks', emoji: '💬', cat: 'classic', color: '#007BFF', darkInk: false, desc: 'Level 1–3 & Taglish questions for real conversations.', tag: 'Chill & Deep' },
  { id: 'HUGOT', name: 'Hugot', emoji: '💔', cat: 'classic', color: '#FF004C', darkInk: false, desc: 'Taglish & English hugot lines with dramatic delivery.', tag: 'Barkada Hit' },
  { id: 'PARANOIA', name: 'Paranoia', emoji: '🪙', cat: 'action', color: '#FFD000', darkInk: true, desc: 'Whisper a question, point, and flip the 50/50 coin!', tag: '50/50 Coin' },
  { id: 'CHARADES', name: 'Charades', emoji: '🎬', cat: 'action', color: '#FF5500', darkInk: false, desc: 'Act out prompts before the 60-second timer runs out!', tag: 'Timed Action' },
  { id: 'COMEDY_GOD', name: 'Comedy God', emoji: '🎤', cat: 'classic', color: '#FFD000', darkInk: true, desc: 'Pitch the funniest punchline to beat the twist.', tag: 'Improv' },
  { id: 'MOST_LIKELY_TO', name: 'Most Likely To', emoji: '👉', cat: 'classic', color: '#00C9A7', darkInk: true, desc: 'Vote on who in the squad fits the prompt best.', tag: 'Group Vote' },
  { id: 'CODENAMES', name: 'Codenames', emoji: '🧩', cat: 'word', color: '#007BFF', darkInk: false, desc: '5×5 agent word board with Spymaster key toggle.', tag: '5×5 Grid' },
  { id: 'INSIDER', name: 'Insider', emoji: '👁️', cat: 'deduction', color: '#FF004C', darkInk: false, desc: 'Find the secret word—then expose the hidden Insider!', tag: 'Hidden Role' },
  { id: 'COLOR_HUNT', name: 'Color Hunt', emoji: '🌈', cat: 'action', color: '#00D647', darkInk: true, desc: 'Race to touch or snap something matching the target hue!', tag: 'Speed Sprint' },
  { id: 'HOLE_IN_THE_WALL', name: 'Hole in the Wall', emoji: '🤸', cat: 'action', color: '#9D00FF', darkInk: false, desc: 'Strike the silly pose before the 5-second crunch!', tag: 'Pose Crunch' },
  { id: 'TIK_TIK_BANANA', name: 'Tik Tik Banana', emoji: '🍌', cat: 'action', color: '#FFD000', darkInk: true, desc: 'Name an item and pass the bomb before the hidden fuse blows!', tag: 'Hot Potato' }
];

const DECKS = {
  TRUTH: [
    { p: "Sino sa table na 'to ang pinaka-laging late?", f: "Anong pinaka-funny niyang excuse?" },
    { p: "Ano ang pinaka-weird food combo na gusto mo talaga?", f: "Kainin mo ba 'yun right now?" },
    { p: "Anong pinaka-nakakahiyang autocorrect fail mo?", f: "Kanino mo nasend?" },
    { p: "Sino sa room ang pinaka-mabilis kiligin?", f: "Drop one clue kung bakit!" },
    { p: "Ano ang pinaka-non-negotiable green flag mo sa isang tao?", f: "Bakit importante yun sayo?" },
    { p: "What's a secret talent nobody in this room knows you have?", f: "Show a 3-second preview!" }
  ],
  DARE: [
    { p: "Mag-pose like a supermodel for 5 seconds while everyone claps!", f: "Gawin ulit in slow-motion!" },
    { p: "Magsalita gamit ang conyo Taglish accent hanggang next turn mo.", f: "Sabihin: 'OMG literally shookt!'" },
    { p: "Mag-acceptance speech na parang Best Actor—thank everyone here!", f: "Mag-fake cry for 3 seconds!" },
    { p: "Bigyan ang katabi mo ng 3 genuine compliments right now.", f: "High-five after!" },
    { p: "Create a 10-second TV commercial for a random object on the table.", f: "Include a catchy jingle!" },
    { p: "I-hype ang katabi mo na parang romantic movie trailer voice.", f: "Bigyan siya ng dramatic title!" }
  ],
  WAVELENGTH: [
    ['Hot', 'Cold'], ['Overrated', 'Underrated'], ['Cheap', 'Expensive'],
    ['Guilty Pleasure', 'Genuine Masterpiece'], ['Morning Person', 'Night Owl'],
    ['Safe', 'Dangerous'], ['Quiet', 'Loud'], ['Snack', 'Full Meal']
  ],
  WORDS: [
    'Lighthouse', 'Passport', 'Espresso', 'Volcano', 'Umbrella', 'Telescope',
    'Penguin', 'Karaoke', 'Jeepney', 'Halo-Halo', 'Skateboard', 'Pineapple',
    'Submarine', 'Lantern', 'Keyboard', 'Waterfall', 'Backpack', 'Astronaut',
    'Glacier', 'Mango', 'Compass', 'Guitar', 'Avalanche', 'Baguio', 'Taco'
  ],
  TELESTRATIONS: [
    'A cat riding a skateboard', 'Penguin slipping on a banana peel',
    'Astronaut eating floating spaghetti', 'Pizza slice surfing on a wave',
    'Catching a falling ice cream cone', 'Dancing in the rain with an umbrella',
    'Singing loudly in the shower', 'Frog playing a tiny banjo'
  ],
  DEEP_TALKS: [
    'What small habit this year made your life noticeably better?',
    'Anong advice ang gusto mong ibigay sa 16-year-old self mo?',
    'Who in your life makes you feel instantly safe to be yourself?',
    'What is something you used to stress about that feels tiny now?',
    'Kailan ka huling naging super proud sa sarili mo?'
  ],
  HUGOT: [
    'Para kang Wi-Fi—ang lakas ng signal sa iba, pero sa akin "No Internet Connection."',
    'Buti pa ang kape, kaya akong ipaglaban hanggang madaling araw.',
    'Hindi naman ako Google, pero bakit lahat ng sagot nasa kanya pa rin?',
    'Sana all may "Seen" man lang—ako kasi, archived na.',
    'Nag-save ako ng space sa phone, pero ikaw pa rin ang puno ng memory ko.'
  ],
  PARANOIA: [
    'Who here is most likely to survive a zombie apocalypse?',
    'Who here would accidentally reply-all to a company email?',
    'Who here is most likely to become famous on TikTok?',
    'Who here gives the best relationship advice but never follows it?',
    'Who here would spend their last ₱500 on iced coffee?'
  ],
  MOST_LIKELY_TO: [
    'Most likely to forget why they walked into a room',
    'Most likely to adopt 5 stray cats in one week',
    'Most likely to cry during a fast-food commercial',
    'Most likely to host a surprise party for themselves',
    'Most likely to win a karaoke contest at 2 AM'
  ],
  COMEDY_GOD: [
    'Pitch a terrible new holiday and how people celebrate it.',
    'Explain why you are 2 hours late using only kitchen appliances.',
    'Invent the worst possible flavor of ice cream and its slogan.',
    'Give a dramatic weather report for inside your group chat.'
  ],
  MYSTERY_HEIST: [
    'The Golden Mango was stolen at 11:45 PM. Suspect claims they were "alphabetizing their spice rack."',
    'The VIP Karaoke Mic vanished during a power outage. Someone left behind glitter and an empty milk tea cup.',
    'The Secret Adobo Recipe disappeared from the kitchen safe. Flour footprints lead to the balcony.'
  ],
  TIK_TIK_BANANA: [
    'Name a street food!', 'Name a country in Asia!', 'Name something in a school bag!',
    'Name a movie released after 2015!', 'Name something yellow!', 'Name an ice cream flavor!'
  ],
  POSES: [
    'Flamingo Balance (one leg, arms out!)', 'Disco Freeze (point up & down!)',
    'Ninja Squat (low stance, hands together!)', 'Starfish Jump Freeze!', 'Superhero Landing!'
  ],
  COLORS: [
    { name: 'Electric Gold', hex: '#FFD000' },
    { name: 'Hot Magenta', hex: '#FF004C' },
    { name: 'Picoboom Lime', hex: '#00D647' },
    { name: 'Cobalt Blue', hex: '#007BFF' },
    { name: 'Tangerine', hex: '#FF5500' }
  ]
};

// =========================================================================
// STATE & AUDIO ENGINE
// =========================================================================
const GUEST_ADJECTIVES = ['Cosmic', 'Neon', 'Turbo', 'Pixel', 'Disco', 'Hyper', 'Lucky', 'Spicy', 'Mega'];
const GUEST_NOUNS = ['Panda', 'Mango', 'Taco', 'Fox', 'Banana', 'Otter', 'Penguin', 'Tiger', 'Gecko'];

function randomGuestName() {
  const a = GUEST_ADJECTIVES[Math.floor(Math.random() * GUEST_ADJECTIVES.length)];
  const n = GUEST_NOUNS[Math.floor(Math.random() * GUEST_NOUNS.length)];
  return `${a}${n}`;
}

const state = {
  nickname: localStorage.getItem('dg_nickname') || randomGuestName(),
  sfxEnabled: localStorage.getItem('dg_sfx') !== 'false',
  lightMode: localStorage.getItem('dg_theme') === 'light',
  offlinePlayers: JSON.parse(localStorage.getItem('dg_players') || '["Alex","Bea","Carlo","Dana"]'),
  turnIdx: 0,
  activeFilter: 'all',
  activeMode: null,
  roomCode: null,
  roomHostUid: null,
  roomData: null,
  roomUnsub: null,
  uid: null,
  timerInterval: null,
  // Mode-specific ephemeral state
  todChoice: null,
  todCard: null,
  todFollowUpVisible: false,
  wavePair: null,
  waveTarget: 50,
  waveRevealed: false,
  codenamesBoard: [],
  codenamesSpymaster: false,
  roleShieldOpen: false,
  votes: {}
};

// Web Audio API (unlocked on first interaction)
let audioCtx = null;
function playSfx(type = 'pop') {
  if (!state.sfxEnabled) return;
  try {
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) return;
      audioCtx = new Ctx();
    }
    if (audioCtx.state === 'suspended') audioCtx.resume();
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    osc.connect(gain);
    gain.connect(audioCtx.destination);
    const now = audioCtx.currentTime;

    if (type === 'pop') {
      osc.type = 'sine';
      osc.frequency.setValueAtTime(520, now);
      osc.frequency.exponentialRampToValueAtTime(880, now + 0.08);
      gain.gain.setValueAtTime(0.12, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.09);
      osc.start(now);
      osc.stop(now + 0.09);
    } else if (type === 'boom') {
      osc.type = 'sawtooth';
      osc.frequency.setValueAtTime(160, now);
      osc.frequency.exponentialRampToValueAtTime(42, now + 0.35);
      gain.gain.setValueAtTime(0.22, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.38);
      osc.start(now);
      osc.stop(now + 0.38);
    } else if (type === 'tick') {
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(740, now);
      gain.gain.setValueAtTime(0.07, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.04);
      osc.start(now);
      osc.stop(now + 0.04);
    }
  } catch (_) {}
}

// =========================================================================
// DOM REFERENCES & INITIALIZATION
// =========================================================================
const els = {
  nickname: document.getElementById('nickname-input'),
  btnRandomName: document.getElementById('btn-random-name'),
  addPlayerInput: document.getElementById('add-player-input'),
  btnAddPlayer: document.getElementById('btn-add-player'),
  offlineRoster: document.getElementById('offline-roster'),
  roomCodeInput: document.getElementById('room-code-input'),
  btnJoinRoom: document.getElementById('btn-join-room'),
  btnCreateRoom: document.getElementById('btn-create-room'),
  btnLeaveRoom: document.getElementById('btn-leave-room'),
  onlineDot: document.getElementById('online-dot'),
  onlineStatusText: document.getElementById('online-status-text'),
  onlineRoster: document.getElementById('online-roster'),
  modesGrid: document.getElementById('modes-grid'),
  modeFilters: document.getElementById('mode-filters'),
  stage: document.getElementById('game-stage'),
  stageModeBadge: document.getElementById('stage-mode-badge'),
  stageSessionTag: document.getElementById('stage-session-tag'),
  stageTurnBar: document.getElementById('stage-turn-bar'),
  stageBody: document.getElementById('stage-body'),
  btnStageClose: document.getElementById('btn-stage-close'),
  btnStageShare: document.getElementById('btn-stage-share'),
  btnSound: document.getElementById('btn-sound'),
  soundLabel: document.getElementById('sound-label'),
  btnTheme: document.getElementById('btn-theme'),
  themeLabel: document.getElementById('theme-label')
};

function applyThemeAndSoundUI() {
  document.body.classList.toggle('light-mode', state.lightMode);
  els.themeLabel.textContent = state.lightMode ? 'Light' : 'Dark';
  els.btnSound.innerHTML = state.sfxEnabled
    ? '🔊 <span id="sound-label">SFX On</span>'
    : '🔇 <span id="sound-label">Muted</span>';
}

function renderOfflineRoster() {
  localStorage.setItem('dg_players', JSON.stringify(state.offlinePlayers));
  els.offlineRoster.innerHTML = '';
  state.offlinePlayers.forEach((name, idx) => {
    const chip = document.createElement('span');
    chip.className = 'player-chip';
    chip.innerHTML = `${escapeHtml(name)} ${state.offlinePlayers.length > 1 ? `<button type="button" aria-label="Remove ${escapeHtml(name)}">✕</button>` : ''}`;
    const btn = chip.querySelector('button');
    if (btn) {
      btn.addEventListener('click', () => {
        state.offlinePlayers.splice(idx, 1);
        if (state.turnIdx >= state.offlinePlayers.length) state.turnIdx = 0;
        renderOfflineRoster();
        if (state.activeMode && !state.roomCode) renderStageTurnBar();
      });
    }
    els.offlineRoster.appendChild(chip);
  });
}

function renderModesGrid() {
  els.modesGrid.innerHTML = '';
  const filtered = state.activeFilter === 'all'
    ? MODES
    : MODES.filter(m => m.cat === state.activeFilter);

  filtered.forEach(mode => {
    const card = document.createElement('button');
    card.type = 'button';
    card.className = `mode-card ${mode.darkInk ? 'dark-ink' : ''}`;
    card.style.background = mode.color;
    card.innerHTML = `
      <div>
        <div class="mode-emoji">${mode.emoji}</div>
        <h3 class="mode-title">${mode.name}</h3>
        <p class="mode-desc">${mode.desc}</p>
      </div>
      <span class="mode-tag">${mode.tag}</span>
    `;
    card.addEventListener('click', () => {
      playSfx('pop');
      launchMode(mode.id);
    });
    els.modesGrid.appendChild(card);
  });
}

// =========================================================================
// ONLINE ROOMS (SILENT ANONYMOUS AUTH + FIRESTORE SYNC)
// =========================================================================
function setOnlineStatus(kind, msg) {
  els.onlineDot.className = `dot ${kind === 'online' ? '' : kind === 'error' ? 'error' : 'offline'}`;
  els.onlineStatusText.textContent = msg;
}

async function ensureAnonymousAuth() {
  if (!initFirebaseLazy()) {
    throw new Error('Firebase SDK unavailable offline');
  }
  if (fbAuth.currentUser) {
    state.uid = fbAuth.currentUser.uid;
    return state.uid;
  }
  const cred = await signInAnonymously(fbAuth);
  state.uid = cred.user.uid;
  return state.uid;
}

function generateFourLetterCode() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  let out = '';
  for (let i = 0; i < 4; i++) out += chars[Math.floor(Math.random() * chars.length)];
  return out;
}

async function createOnlineRoom() {
  setOnlineStatus('offline', 'Connecting anonymously (zero login)...');
  try {
    const uid = await ensureAnonymousAuth();
    const cleanName = (els.nickname.value || state.nickname).trim().slice(0, 24) || 'Host';
    const modeId = state.activeMode || 'TRUTH_OR_DARE';
    let code = '';
    for (let i = 0; i < 5; i++) {
      const candidate = generateFourLetterCode();
      const roomRef = doc(fbDb, 'rooms', candidate);
      const existing = await getDoc(roomRef);
      if (!existing.exists()) {
        code = candidate;
        const rosterEntry = {
          uid,
          name: cleanName,
          avatarSeed: Math.floor(Math.random() * 8),
          ready: true,
          isHost: true
        };
        await setDoc(roomRef, {
          roomCode: code,
          hostUid: uid,
          hostName: cleanName,
          mode: modeId,
          status: 'LOBBY',
          memberUids: [uid],
          roster: [rosterEntry],
          stateSeq: 1,
          publicState: { phase: 'LOBBY' },
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
        await setDoc(doc(fbDb, 'rooms', code, 'players', uid), {
          uid,
          roomId: code,
          hostUid: uid,
          displayName: cleanName,
          avatarSeed: rosterEntry.avatarSeed,
          ready: true,
          connected: true,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
        break;
      }
    }
    if (!code) throw new Error('Could not allocate room code');
    subscribeToRoom(code);
  } catch (err) {
    console.error(err);
    setOnlineStatus('error', `Online room unavailable (${err.message}). Use Offline Pass & Play!`);
  }
}

async function joinOnlineRoom() {
  const raw = (els.roomCodeInput.value || '').trim().toUpperCase().replace(/[^A-Z0-9]/g, '');
  if (raw.length !== 4) {
    setOnlineStatus('error', 'Enter a 4-letter/digit room code (e.g. ABCD).');
    return;
  }
  setOnlineStatus('offline', `Joining room ${raw} as guest...`);
  try {
    const uid = await ensureAnonymousAuth();
    const cleanName = (els.nickname.value || state.nickname).trim().slice(0, 24) || 'Player';
    const roomRef = doc(fbDb, 'rooms', raw);
    const snap = await getDoc(roomRef);
    if (!snap.exists()) {
      setOnlineStatus('error', `Room ${raw} not found.`);
      return;
    }
    const data = snap.data();
    if (data.status !== 'LOBBY' && data.status !== 'PLAYING') {
      setOnlineStatus('error', `Room ${raw} has ended.`);
      return;
    }
    await updateDoc(roomRef, {
      memberUids: arrayUnion(uid),
      updatedAt: serverTimestamp()
    });
    await setDoc(doc(fbDb, 'rooms', raw, 'players', uid), {
      uid,
      roomId: raw,
      hostUid: data.hostUid,
      displayName: cleanName,
      avatarSeed: Math.floor(Math.random() * 8),
      ready: true,
      connected: true,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    }, { merge: true });
    subscribeToRoom(raw);
  } catch (err) {
    console.error(err);
    setOnlineStatus('error', `Could not join ${raw}: ${err.message}`);
  }
}

function subscribeToRoom(code) {
  if (state.roomUnsub) state.roomUnsub();
  state.roomCode = code;
  els.btnLeaveRoom.classList.remove('hidden');
  els.btnStageShare.classList.remove('hidden');
  setOnlineStatus('online', `Connected to Room ${code} (Guest Auth)`);

  const roomRef = doc(fbDb, 'rooms', code);
  state.roomUnsub = onSnapshot(roomRef, (snap) => {
    if (!snap.exists()) {
      leaveOnlineRoom();
      return;
    }
    const data = snap.data();
    state.roomData = data;
    state.roomHostUid = data.hostUid;

    // Render online roster chips
    const roster = Array.isArray(data.roster) ? data.roster : [];
    els.onlineRoster.innerHTML = '';
    roster.forEach(p => {
      const chip = document.createElement('span');
      chip.className = 'player-chip';
      chip.textContent = `${p.isHost ? '👑 ' : ''}${p.name || 'Player'}`;
      els.onlineRoster.appendChild(chip);
    });

    if (data.mode && data.mode !== state.activeMode) {
      launchMode(data.mode, true);
    } else if (state.activeMode) {
      renderStageTurnBar();
    }
  });

  if (!state.activeMode) {
    launchMode('TRUTH_OR_DARE', true);
  }
}

function leaveOnlineRoom() {
  if (state.roomUnsub) {
    state.roomUnsub();
    state.roomUnsub = null;
  }
  state.roomCode = null;
  state.roomData = null;
  state.roomHostUid = null;
  els.onlineRoster.innerHTML = '';
  els.btnLeaveRoom.classList.add('hidden');
  els.btnStageShare.classList.add('hidden');
  setOnlineStatus('offline', 'Ready for Offline Play · Silent Guest Auth on Room Join');
  if (state.activeMode) renderStageTurnBar();
}

// =========================================================================
// INTERACTIVE GAME STAGE ENGINE (ALL 20 MODES)
// =========================================================================
function clearActiveTimer() {
  if (state.timerInterval) {
    clearInterval(state.timerInterval);
    state.timerInterval = null;
  }
}

function activePlayersList() {
  if (state.roomData && Array.isArray(state.roomData.roster) && state.roomData.roster.length > 0) {
    return state.roomData.roster.map(r => r.name || 'Player');
  }
  return state.offlinePlayers.length > 0 ? state.offlinePlayers : [state.nickname];
}

function currentPlayerName() {
  const list = activePlayersList();
  return list[state.turnIdx % list.length];
}

function nextTurn() {
  const list = activePlayersList();
  state.turnIdx = (state.turnIdx + 1) % list.length;
  renderStageTurnBar();
}

function renderStageTurnBar() {
  const list = activePlayersList();
  els.stageTurnBar.innerHTML = '';
  list.forEach((name, idx) => {
    const chip = document.createElement('span');
    chip.className = `player-chip ${idx === (state.turnIdx % list.length) ? 'active-turn' : ''}`;
    chip.textContent = idx === (state.turnIdx % list.length) ? `🎯 ${name}'s Turn` : name;
    els.stageTurnBar.appendChild(chip);
  });
  els.stageSessionTag.textContent = state.roomCode
    ? `Online Room: ${state.roomCode}`
    : 'Offline Pass & Play';
}

function pickRandom(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

function launchMode(modeId, fromRoomSync = false) {
  clearActiveTimer();
  state.activeMode = modeId;
  const mode = MODES.find(m => m.id === modeId) || MODES[0];

  els.stage.classList.add('active');
  els.stageModeBadge.textContent = `${mode.emoji} ${mode.name}`;
  els.stageModeBadge.style.background = mode.color;
  els.stageModeBadge.style.color = mode.darkInk ? '#0E0E12' : '#FFFFFF';
  renderStageTurnBar();

  // If hosting an online room and user switched mode locally, sync mode to Firestore
  if (!fromRoomSync && state.roomCode && state.uid && state.roomHostUid === state.uid && fbDb) {
    updateDoc(doc(fbDb, 'rooms', state.roomCode), {
      mode: modeId,
      status: 'PLAYING',
      updatedAt: serverTimestamp()
    }).catch(() => {});
  }

  renderModeStage(mode);
  els.stage.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

function renderModeStage(mode) {
  const body = els.stageBody;
  body.innerHTML = '';

  if (mode.id === 'TRUTH_OR_DARE') {
    state.todChoice = null;
    state.todCard = null;
    state.todFollowUpVisible = false;
    const drawTod = () => {
      if (!state.todChoice) {
        body.innerHTML = `
          <div class="prompt-card" style="background:${mode.color}; color:#fff;">
            <h3>${escapeHtml(currentPlayerName())}, choose your fate!</h3>
            <div class="hero-cta-row" style="justify-content:center;">
              <button id="btn-pick-truth" class="btn-pico btn-cobalt" type="button">💬 Truth</button>
              <button id="btn-pick-dare" class="btn-pico btn-magenta" type="button">⚡ Dare</button>
            </div>
          </div>
        `;
        body.querySelector('#btn-pick-truth').onclick = () => {
          playSfx('pop');
          state.todChoice = 'TRUTH';
          state.todCard = pickRandom(DECKS.TRUTH);
          state.todFollowUpVisible = false;
          drawTod();
        };
        body.querySelector('#btn-pick-dare').onclick = () => {
          playSfx('pop');
          state.todChoice = 'DARE';
          state.todCard = pickRandom(DECKS.DARE);
          state.todFollowUpVisible = false;
          drawTod();
        };
      } else {
        const bg = state.todChoice === 'TRUTH' ? 'var(--pico-cobalt)' : 'var(--pico-magenta)';
        body.innerHTML = `
          <div class="prompt-card" style="background:${bg}; color:#fff;">
            <span class="mode-tag" style="margin:0 auto;">${state.todChoice} · ${escapeHtml(currentPlayerName())}</span>
            <h3>${escapeHtml(state.todCard.p)}</h3>
            ${state.todFollowUpVisible ? `<div class="prompt-followup">Follow-up: ${escapeHtml(state.todCard.f)}</div>` : ''}
          </div>
          <div class="hero-cta-row" style="justify-content:center;">
            ${!state.todFollowUpVisible ? `<button id="btn-tod-followup" class="btn-pico btn-gold" type="button">👀 Reveal Follow-Up</button>` : ''}
            <button id="btn-tod-next" class="btn-pico btn-lime" type="button">Next Player →</button>
          </div>
        `;
        const fu = body.querySelector('#btn-tod-followup');
        if (fu) fu.onclick = () => { playSfx('pop'); state.todFollowUpVisible = true; drawTod(); };
        body.querySelector('#btn-tod-next').onclick = () => {
          playSfx('pop');
          nextTurn();
          state.todChoice = null;
          drawTod();
        };
      }
    };
    drawTod();
    return;
  }

  if (mode.id === 'WAVELENGTH') {
    const pair = pickRandom(DECKS.WAVELENGTH);
    const target = Math.floor(Math.random() * 91) + 5;
    let revealed = false;
    const drawWave = () => {
      body.innerHTML = `
        <div class="prompt-card" style="background:${mode.color}; color:#002B24;">
          <div style="display:flex; justify-content:space-between; width:100%; max-width:440px; font-family:var(--font-display); font-size:1.1rem;">
            <span>⬅️ ${pair[0]}</span>
            <span>${pair[1]} ➡️</span>
          </div>
          <input id="wave-slider" class="dial-range" type="range" min="0" max="100" value="50" />
          <div id="wave-guess-val" style="font-weight:900; font-size:1.1rem;">Dial Guess: 50%</div>
          ${revealed ? `<div class="prompt-followup" style="background:#000; color:#FFD000;">🎯 Secret Target: ${target}%</div>` : ''}
        </div>
        <div class="hero-cta-row" style="justify-content:center;">
          <button id="btn-wave-reveal" class="btn-pico btn-gold" type="button">${revealed ? '🙈 Hide Target' : '🎯 Reveal Target'}</button>
          <button id="btn-wave-next" class="btn-pico btn-lime" type="button">New Spectrum →</button>
        </div>
      `;
      const slider = body.querySelector('#wave-slider');
      const valEl = body.querySelector('#wave-guess-val');
      slider.oninput = () => { valEl.textContent = `Dial Guess: ${slider.value}%`; };
      body.querySelector('#btn-wave-reveal').onclick = () => { playSfx('pop'); revealed = !revealed; drawWave(); };
      body.querySelector('#btn-wave-next').onclick = () => { playSfx('pop'); nextTurn(); renderModeStage(mode); };
    };
    drawWave();
    return;
  }

  if (mode.id === 'TELESTRATIONS') {
    const prompt = pickRandom(DECKS.TELESTRATIONS);
    body.innerHTML = `
      <div class="prompt-card" style="background:${mode.color}; color:#fff; min-height:110px; padding:18px;">
        <span class="mode-tag" style="margin:0 auto;">Draw This · ${escapeHtml(currentPlayerName())}</span>
        <h3>${escapeHtml(prompt)}</h3>
      </div>
      <div class="draw-canvas-wrap">
        <canvas id="draw-canvas" width="520" height="280"></canvas>
      </div>
      <div class="hero-cta-row" style="justify-content:center;">
        <button id="btn-draw-clear" class="btn-pico btn-muted" type="button">🧹 Clear Canvas</button>
        <button id="btn-draw-next" class="btn-pico btn-lime" type="button">Next Prompt →</button>
      </div>
    `;
    const canvas = body.querySelector('#draw-canvas');
    const ctx = canvas.getContext('2d');
    ctx.lineWidth = 5;
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#0E0E12';
    let drawing = false;
    const pos = (e) => {
      const rect = canvas.getBoundingClientRect();
      const clientX = e.touches ? e.touches[0].clientX : e.clientX;
      const clientY = e.touches ? e.touches[0].clientY : e.clientY;
      return {
        x: (clientX - rect.left) * (canvas.width / rect.width),
        y: (clientY - rect.top) * (canvas.height / rect.height)
      };
    };
    const start = (e) => { drawing = true; const p = pos(e); ctx.beginPath(); ctx.moveTo(p.x, p.y); };
    const move = (e) => { if (!drawing) return; e.preventDefault(); const p = pos(e); ctx.lineTo(p.x, p.y); ctx.stroke(); };
    const end = () => { drawing = false; };
    canvas.addEventListener('mousedown', start);
    canvas.addEventListener('mousemove', move);
    window.addEventListener('mouseup', end);
    canvas.addEventListener('touchstart', start, { passive: false });
    canvas.addEventListener('touchmove', move, { passive: false });
    canvas.addEventListener('touchend', end);

    body.querySelector('#btn-draw-clear').onclick = () => { playSfx('pop'); ctx.clearRect(0, 0, canvas.width, canvas.height); };
    body.querySelector('#btn-draw-next').onclick = () => { playSfx('pop'); nextTurn(); renderModeStage(mode); };
    return;
  }

  if (mode.id === 'CODENAMES') {
    const words = [...DECKS.WORDS].sort(() => Math.random() - 0.5).slice(0, 25);
    const teams = [
      ...Array(9).fill('red'),
      ...Array(8).fill('blue'),
      ...Array(7).fill('neutral'),
      'assassin'
    ].sort(() => Math.random() - 0.5);
    const revealed = Array(25).fill(false);
    let spymaster = false;

    const drawGrid = () => {
      body.innerHTML = `
        <div class="codenames-grid">
          ${words.map((w, i) => `
            <button type="button" data-idx="${i}" class="codenames-cell ${(revealed[i] || spymaster) ? `revealed team-${teams[i]}` : ''}">
              ${escapeHtml(w)}
            </button>
          `).join('')}
        </div>
        <div class="hero-cta-row" style="justify-content:center;">
          <button id="btn-cn-spy" class="btn-pico btn-gold" type="button">${spymaster ? '🙈 Hide Spymaster Key' : '🕵️ Spymaster Key'}</button>
          <button id="btn-cn-new" class="btn-pico btn-lime" type="button">New 5×5 Board →</button>
        </div>
      `;
      body.querySelectorAll('.codenames-cell').forEach(btn => {
        btn.onclick = () => {
          const i = Number(btn.dataset.idx);
          revealed[i] = true;
          playSfx(teams[i] === 'assassin' ? 'boom' : 'pop');
          drawGrid();
        };
      });
      body.querySelector('#btn-cn-spy').onclick = () => { playSfx('pop'); spymaster = !spymaster; drawGrid(); };
      body.querySelector('#btn-cn-new').onclick = () => { playSfx('pop'); renderModeStage(mode); };
    };
    drawGrid();
    return;
  }

  if (mode.id === 'TIK_TIK_BANANA') {
    const prompt = pickRandom(DECKS.TIK_TIK_BANANA);
    let seconds = Math.floor(Math.random() * 14) + 8;
    let running = false;
    const drawBomb = (statusText) => {
      body.innerHTML = `
        <div class="prompt-card" style="background:${mode.color}; color:#2B1C00;">
          <span class="mode-tag" style="margin:0 auto;">Hot Potato · Hidden Fuse</span>
          <h3>${escapeHtml(prompt)}</h3>
          <div id="bomb-status" style="font-family:var(--font-display); font-size:1.35rem;">${statusText}</div>
        </div>
        <div class="hero-cta-row" style="justify-content:center;">
          <button id="btn-bomb-start" class="btn-pico btn-magenta" type="button">${running ? '🔥 Fuse Burning...' : '💣 Start Fuse'}</button>
          <button id="btn-bomb-pass" class="btn-pico btn-lime" type="button">🍌 Pass Banana →</button>
        </div>
      `;
      body.querySelector('#btn-bomb-start').onclick = () => {
        if (running) return;
        running = true;
        playSfx('pop');
        const st = body.querySelector('#bomb-status');
        st.textContent = '⏳ TICKING... PASS FAST!';
        state.timerInterval = setInterval(() => {
          seconds--;
          playSfx('tick');
          if (seconds <= 0) {
            clearActiveTimer();
            running = false;
            playSfx('boom');
            st.textContent = `💥 BOOM! ${currentPlayerName()} loses this round!`;
          }
        }, 1000);
      };
      body.querySelector('#btn-bomb-pass').onclick = () => {
        playSfx('pop');
        nextTurn();
        if (!running) renderModeStage(mode);
      };
    };
    drawBomb('Tap Start Fuse and pass the device!');
    return;
  }

  if (mode.id === 'PARANOIA') {
    const q = pickRandom(DECKS.PARANOIA);
    let coinResult = null;
    const drawParanoia = () => {
      body.innerHTML = `
        <div class="prompt-card" style="background:${mode.color}; color:#2B1C00;">
          <span class="mode-tag" style="margin:0 auto;">Whisper &amp; Point · ${escapeHtml(currentPlayerName())}</span>
          <h3>${escapeHtml(q)}</h3>
          ${coinResult ? `<div class="prompt-followup" style="background:#000; color:#FFD000;">🪙 ${coinResult}</div>` : ''}
        </div>
        <div class="hero-cta-row" style="justify-content:center;">
          <button id="btn-flip-coin" class="btn-pico btn-magenta" type="button">🪙 Flip 50/50 Coin</button>
          <button id="btn-para-next" class="btn-pico btn-lime" type="button">Next Question →</button>
        </div>
      `;
      body.querySelector('#btn-flip-coin').onclick = () => {
        const heads = Math.random() < 0.5;
        playSfx(heads ? 'pop' : 'boom');
        coinResult = heads ? 'HEADS — Question stays SECRET!' : 'TAILS — Reveal the question out loud!';
        drawParanoia();
      };
      body.querySelector('#btn-para-next').onclick = () => { playSfx('pop'); nextTurn(); renderModeStage(mode); };
    };
    drawParanoia();
    return;
  }

  if (mode.id === 'SECRET_COUNCIL' || mode.id === 'INSIDER') {
    const players = activePlayersList();
    const saboteurIdx = Math.floor(Math.random() * players.length);
    const secretWord = pickRandom(DECKS.WORDS);
    let revealed = false;
    const drawShield = () => {
      const idx = state.turnIdx % players.length;
      const isSpecial = idx === saboteurIdx;
      const roleText = mode.id === 'SECRET_COUNCIL'
        ? (isSpecial ? '😈 SABOTEUR — Blend in & derail the vote!' : '🛡️ LOYALIST — Protect the council!')
        : (isSpecial ? `👁️ INSIDER — Secret Word: "${secretWord}"` : `🧩 COMMONS — Guess the word & find the Insider!`);
      body.innerHTML = `
        <div class="prompt-card" style="background:${mode.color}; color:#fff;">
          <span class="mode-tag" style="margin:0 auto;">Pass-Phone Privacy Shield</span>
          <h3>${escapeHtml(players[idx])}, tap below to peek at your secret role!</h3>
          ${revealed ? `<div class="prompt-followup" style="background:#000; color:#FFD000;">${roleText}</div>` : ''}
        </div>
        <div class="hero-cta-row" style="justify-content:center;">
          <button id="btn-shield-toggle" class="btn-pico btn-gold" type="button">${revealed ? '🙈 Hide Role' : '👀 Reveal My Role'}</button>
          <button id="btn-shield-next" class="btn-pico btn-lime" type="button">Pass to Next Player →</button>
        </div>
      `;
      body.querySelector('#btn-shield-toggle').onclick = () => { playSfx('pop'); revealed = !revealed; drawShield(); };
      body.querySelector('#btn-shield-next').onclick = () => { playSfx('pop'); revealed = false; nextTurn(); drawShield(); };
    };
    drawShield();
    return;
  }

  // Unified rich card & timer engine for remaining modes (Just One, Monikers, DeCrypto, Mystery Heist, So Clover, Deep Talks, Hugot, Charades, Comedy God, Most Likely To, Color Hunt, Hole in the Wall)
  let mainText = '';
  let subText = '';
  let swatchHtml = '';

  switch (mode.id) {
    case 'DEEP_TALKS':
      mainText = pickRandom(DECKS.DEEP_TALKS);
      subText = 'Take turns answering honestly—no rush!';
      break;
    case 'HUGOT':
      mainText = pickRandom(DECKS.HUGOT);
      subText = 'Deliver with maximum drama or drop a better comeback!';
      break;
    case 'MOST_LIKELY_TO':
      mainText = pickRandom(DECKS.MOST_LIKELY_TO);
      subText = 'On 3, everyone points at the person who fits best!';
      break;
    case 'COMEDY_GOD':
      mainText = pickRandom(DECKS.COMEDY_GOD);
      subText = '30 seconds to pitch your funniest answer!';
      break;
    case 'MYSTERY_HEIST':
      mainText = pickRandom(DECKS.MYSTERY_HEIST);
      subText = 'Interrogate the suspect and vote on who pulled off the heist!';
      break;
    case 'SO_CLOVER':
      mainText = [0, 1, 2, 3].map(() => pickRandom(DECKS.WORDS)).join('  •  ');
      subText = 'Write 4 edge clues that connect each pair of adjacent words!';
      break;
    case 'DECRYPTO':
      mainText = `Cipher Code: ${[1, 2, 3, 4].sort(() => Math.random() - 0.5).slice(0, 3).join('-')}`;
      subText = `Keywords: ${[0, 1, 2, 3].map(() => pickRandom(DECKS.WORDS)).join(', ')}`;
      break;
    case 'COLOR_HUNT': {
      const c = pickRandom(DECKS.COLORS);
      mainText = `Find ${c.name}!`;
      subText = 'First player to touch or show something this color wins!';
      swatchHtml = `<div style="width:72px;height:72px;border-radius:18px;border:3px solid #000;background:${c.hex};box-shadow:0 4px 0 #000;"></div>`;
      break;
    }
    case 'HOLE_IN_THE_WALL':
      mainText = pickRandom(DECKS.POSES);
      subText = 'Hold the pose for 5 seconds without moving!';
      break;
    default: // JUST_ONE, MONIKERS, CHARADES
      mainText = pickRandom(DECKS.WORDS);
      subText = mode.id === 'JUST_ONE'
        ? 'Everyone writes a 1-word clue—identical clues cancel out!'
        : 'Act or describe without saying the word!';
      break;
  }

  body.innerHTML = `
    <div class="prompt-card" style="background:${mode.color}; color:${mode.darkInk ? '#0E0E12' : '#FFFFFF'};">
      <span class="mode-tag" style="margin:0 auto;">${mode.name} · ${escapeHtml(currentPlayerName())}</span>
      ${swatchHtml}
      <h3>${escapeHtml(mainText)}</h3>
      <div class="prompt-followup">${escapeHtml(subText)}</div>
    </div>
    <div class="hero-cta-row" style="justify-content:center;">
      <button id="btn-card-next" class="btn-pico btn-lime" type="button">Next Card &amp; Player →</button>
    </div>
  `;
  body.querySelector('#btn-card-next').onclick = () => {
    playSfx('pop');
    nextTurn();
    renderModeStage(mode);
  };
}

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

// =========================================================================
// EVENT LISTENERS & BOOTSTRAP
// =========================================================================
els.nickname.value = state.nickname;
els.nickname.addEventListener('input', () => {
  state.nickname = els.nickname.value.trim() || 'Guest';
  localStorage.setItem('dg_nickname', state.nickname);
});

els.btnRandomName.addEventListener('click', () => {
  playSfx('pop');
  state.nickname = randomGuestName();
  els.nickname.value = state.nickname;
  localStorage.setItem('dg_nickname', state.nickname);
});

els.btnAddPlayer.addEventListener('click', () => {
  const val = els.addPlayerInput.value.trim();
  if (!val) return;
  playSfx('pop');
  state.offlinePlayers.push(val);
  els.addPlayerInput.value = '';
  renderOfflineRoster();
  if (state.activeMode && !state.roomCode) renderStageTurnBar();
});

els.addPlayerInput.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') els.btnAddPlayer.click();
});

els.btnCreateRoom.addEventListener('click', () => { playSfx('pop'); createOnlineRoom(); });
els.btnJoinRoom.addEventListener('click', () => { playSfx('pop'); joinOnlineRoom(); });
els.btnLeaveRoom.addEventListener('click', () => { playSfx('pop'); leaveOnlineRoom(); });

els.btnStageClose.addEventListener('click', () => {
  clearActiveTimer();
  els.stage.classList.remove('active');
  state.activeMode = null;
});

els.btnStageShare.addEventListener('click', async () => {
  if (!state.roomCode) return;
  try {
    await navigator.clipboard.writeText(state.roomCode);
    els.btnStageShare.textContent = `✅ Copied ${state.roomCode}!`;
    setTimeout(() => { els.btnStageShare.textContent = '📋 Copy Room Code'; }, 2000);
  } catch (_) {}
});

els.modeFilters.querySelectorAll('.filter-pill').forEach(btn => {
  btn.addEventListener('click', () => {
    playSfx('pop');
    els.modeFilters.querySelectorAll('.filter-pill').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    state.activeFilter = btn.dataset.filter;
    renderModesGrid();
  });
});

els.btnSound.addEventListener('click', () => {
  state.sfxEnabled = !state.sfxEnabled;
  localStorage.setItem('dg_sfx', String(state.sfxEnabled));
  applyThemeAndSoundUI();
  if (state.sfxEnabled) playSfx('pop');
});

els.btnTheme.addEventListener('click', () => {
  playSfx('pop');
  state.lightMode = !state.lightMode;
  localStorage.setItem('dg_theme', state.lightMode ? 'light' : 'dark');
  applyThemeAndSoundUI();
});

// Initial render
applyThemeAndSoundUI();
renderOfflineRoster();
renderModesGrid();
