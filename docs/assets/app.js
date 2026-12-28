/* Bahía Radio Online — Static Live Radio Player & Smart App Link Controller */

const STATION = {
  name: "Bahía Radio Online",
  slogan: "Siempre contigo",
  nowPlayingApi: "https://services.forcelatinradio.com/api/radios/bahia-radio-online/sonando",
  requestUrl: "https://services.forcelatinradio.com/pedir/bahia-radio-online/",
  publicPageUrl: "https://services.forcelatinradio.com/radio/bahia-radio-online",
  whatsappBase: "https://wa.me/593998849339",
  facebookUrl: "https://www.facebook.com/share/1CArSK2yKb/",
  githubReleaseApi: "https://api.github.com/repos/bahiaradio-online/bahia-radio-online/releases/latest",
  githubReleasesUrl: "https://github.com/bahiaradio-online/bahia-radio-online/releases/latest",
  smartLiveUrl: "https://bahiaradio-online.github.io/envivo",
  packageName: "com.bahiaradio.online",
};

const STREAM_SOURCES = [
  {
    id: "direct",
    label: "Directo HD",
    url: "https://services.forcelatinradio.com:9532/live",
    isHls: false,
  },
  {
    id: "hls",
    label: "HLS Adaptativo",
    url: "https://services.forcelatinradio.com/hls/bahia-radio-online/live.m3u8",
    isHls: true,
  },
  {
    id: "https",
    label: "HTTPS 443",
    url: "https://services.forcelatinradio.com/escuchar/bahia-radio-online/live",
    isHls: false,
  },
];

const assets = new URL(".", document.currentScript.src).href;
const icon = name => `<svg class="icon" aria-hidden="true"><use href="${assets}icons.svg#${name}"/></svg>`;
const requestPage = document.body.dataset.route === "pedir";

document.body.insertAdjacentHTML("afterbegin", `
  <a class="skip" href="#radio">Ir al reproductor</a>
  <div id="live-announcer" class="sr" aria-live="polite"></div>
  <header>
    <div class="shell mast">
      <a class="brand" href="#radio"><img src="${assets}bahia-logo.svg" width="44" height="44" alt="">Bahía Radio</a>
      <nav aria-label="Radio">
        <a href="#radio" aria-current="page">${icon("radio")} En vivo</a>
        <button data-panel="history">${icon("history")} Historial</button>
        <button data-panel="favorites">${icon("heart")} Favoritas</button>
      </nav>
      <div class="tools">
        <button id="theme" class="round" aria-label="Cambiar tema">${icon("moon")}</button>
        <a class="download" aria-label="Descargar app Android" id="apk-download-top" href="${STATION.githubReleasesUrl}">${icon("download")} Descargar app</a>
      </div>
    </div>
  </header>
  <main class="shell">
    <section id="radio" aria-label="Reproductor en vivo">
      <div class="sleeve">
        <div class="disc"></div>
        <div class="cover">
          <img id="artwork-fallback" src="${assets}bahia.webp" alt="Atardecer sobre la bahía">
          <img id="artwork-img" hidden alt="">
          <img class="watermark" src="${assets}bahia-logo.svg" alt="">
        </div>
      </div>
      <div class="player">
        <div class="line">
          <span class="live"><span id="live-chip-text">En vivo</span></span>
          <details>
            <summary>${icon("signal")}<span id="source">Directo HD</span>${icon("chevron-down")}</summary>
            <div class="sources">
              <div role="radiogroup" aria-label="Señal">
                ${STREAM_SOURCES.map(s => `<button role="radio" data-channel="${s.id}">${s.label}</button>`).join("")}
              </div>
              <button id="reconnect-btn">${icon("rotate-cw")}Reconectar</button>
            </div>
          </details>
          <span id="dj-banner" hidden><span id="dj-name"></span></span>
        </div>
        <div class="song">
          <h1 id="track-title">Bahía Radio Online</h1>
          <p id="track-artist">Siempre contigo</p>
        </div>
        <div id="waveform-bars" aria-hidden="true"></div>
        <div class="times" hidden><span id="time-elapsed"></span><span id="time-duration"></span></div>
        <div class="controls">
          <button id="retry" class="round" aria-label="Reconectar">${icon("rotate-cw")}</button>
          <button id="play-btn" aria-label="Reproducir"><span id="play-icon"></span></button>
          <button class="round heart" id="save" aria-label="Guardar en favoritas">${icon("heart")}</button>
          <button class="round" id="share-btn" aria-label="Compartir">${icon("share-2")}</button>
          <div class="volume">
            <button class="round" id="mute-btn" aria-label="Silenciar"><span id="mute-icon"></span></button>
            <input id="volume-slider" type="range" aria-label="Volumen" min="0" max="1" step=".01" value=".9">
          </div>
        </div>
        <p id="status-line" role="status"></p>
        <div id="next-up" hidden>${icon("list-music")} <b>A continuación</b><span id="next-up-text"></span></div>
      </div>
    </section>
    <div class="actions">
      <button class="promo" data-panel="request">
        <strong>Pide tu canción</strong>
        <span>Explora el catálogo ${icon("arrow-up-right")}</span>
        <img src="${assets}studio0.webp" alt="">
      </button>
      <a class="promo" id="whatsapp-btn" href="${STATION.whatsappBase}" target="_blank" rel="noopener">
        <strong>Envía un saludo</strong>
        <span>Escríbenos por WhatsApp ${icon("arrow-up-right")}</span>
        <img src="${assets}studio1.webp" alt="">
      </a>
    </div>
    <a id="open-app-btn" class="download" hidden>Abrir en la app</a>
  </main>
  <footer class="shell">
    <span>© Bahía Radio Online</span>
    <a href="${STATION.publicPageUrl}" target="_blank" rel="noopener">Emisora</a>
    <a href="${STATION.publicPageUrl}/programacion" target="_blank" rel="noopener">Programación</a>
    <a href="${STATION.facebookUrl}" target="_blank" rel="noopener">Facebook</a>
    <a href="https://github.com/bahiaradio-online/bahia-radio-online">GitHub</a>
    <a href="${STATION.githubReleasesUrl}" id="apk-version-badge">Versiones APK</a>
  </footer>
  <dialog aria-labelledby="panel-title">
    <button class="round close" aria-label="Cerrar">${icon("x")}</button>
    <h2 id="panel-title"></h2>
    <div id="tracks"></div>
    <div id="request" hidden>
      <img src="${assets}studio0.webp" alt="">
      <a class="download" href="${STATION.requestUrl}" target="_blank" rel="noopener">Abrir catálogo ${icon("arrow-up-right")}</a>
      <a id="request-app" hidden>Abrir en la app</a>
    </div>
  </dialog>
  <div role="status" id="share-toast"></div>
`);

function readList(name) {
  try {
    const entries = JSON.parse(localStorage.getItem(name));
    if (Array.isArray(entries)) return entries.filter(t => t?.title && t.artist);
  } catch {}
  return [];
}

const lists = { history: readList("history"), favorites: readList("favorites") };
const dialog = document.querySelector("dialog");
const sources = document.querySelector("details");
const matches = (a, b) => a?.title === b.title && a.artist === b.artist;

function updateList(name, track, remove = false) {
  const entries = lists[name].filter(t => !matches(t, track));
  if (!remove) entries.unshift({ title: track.title, artist: track.artist, artworkUrl: track.artworkUrl });
  lists[name] = name === "history" ? entries.slice(0, 50) : entries;
  try {
    localStorage.setItem(name, JSON.stringify(lists[name]));
  } catch {}
}

function setHeart(button, track) {
  const saved = lists.favorites.some(t => matches(t, track));
  button.setAttribute("aria-pressed", saved);
  button.setAttribute("aria-label", saved ? "Quitar de favoritas" : "Guardar en favoritas");
  button.onclick = () => {
    updateList("favorites", track, saved);
    setHeart($("save"), state.metadata);
    if (dialog.open) renderPanel(dialog.dataset.panel);
  };
}

function renderPanel(name) {
  dialog.dataset.panel = name;
  const request = name === "request";
  $("panel-title").textContent = { request: "Pide tu canción", favorites: "Favoritas", history: "Historial" }[name];
  $("request").hidden = !request;
  const tracks = $("tracks");
  tracks.replaceChildren();
  if (request) return;
  if (!lists[name].length) {
    tracks.textContent = name === "history"
      ? "Aquí verás las canciones que escuches en este navegador."
      : "Toca el corazón del reproductor para guardar una canción aquí.";
  }
  for (const track of lists[name]) {
    const row = document.createElement("div");
    row.className = "track";
    row.innerHTML = `<img alt=""><div><b></b><p></p></div><button class="round heart">${icon("heart")}</button>`;
    const img = row.querySelector("img");
    img.src = track.artworkUrl || assets + "bahia.webp";
    img.onerror = () => { img.onerror = null; img.src = assets + "bahia.webp"; };
    row.querySelector("b").textContent = track.title;
    row.querySelector("p").textContent = track.artist;
    setHeart(row.querySelector("button"), track);
    tracks.append(row);
  }
}

function openPanel(name) {
  renderPanel(name);
  dialog.showModal();
}

function recordListening() {
  if (!state.isPlaying || !state.metadata.raw) return;
  updateList("history", state.metadata);
  if (dialog.open && dialog.dataset.panel === "history") renderPanel("history");
}

function setupPanels() {
  document.querySelectorAll("[data-panel]").forEach(button => {
    button.onclick = () => openPanel(button.dataset.panel);
  });
  dialog.querySelector(".close").onclick = () => dialog.close();
  dialog.onclick = e => {
    if (e.target !== dialog) return;
    const bounds = dialog.getBoundingClientRect();
    if (e.clientX < bounds.left || e.clientX > bounds.right || e.clientY < bounds.top || e.clientY > bounds.bottom) {
      dialog.close();
    }
  };
  document.addEventListener("click", e => {
    if (!sources.querySelector("summary").contains(e.target)) sources.open = false;
  });
  document.addEventListener("keydown", e => {
    if (e.key === "Escape") sources.open = false;
  });
  el.artworkImg.onload = () => { el.artworkImg.hidden = !state.metadata.artworkUrl; };
  el.artworkImg.onerror = () => {
    el.artworkImg.hidden = true;
  };
  setHeart($("save"), state.metadata);
  if (requestPage) openPanel("request");
}

function setTheme(dark) {
  document.body.classList.toggle("dark", dark);
  $("theme").innerHTML = icon(dark ? "sun" : "moon");
  $("theme").setAttribute("aria-label", dark ? "Usar tema claro" : "Usar tema oscuro");
  document.querySelector('meta[name="theme-color"]').content = dark ? "#121626" : "#f8f9fe";
}
try { setTheme(localStorage.getItem("theme") === "dark"); } catch {}
$("theme").onclick = () => {
  const dark = !document.body.classList.contains("dark");
  setTheme(dark);
  try { localStorage.setItem("theme", dark ? "dark" : "light"); } catch {}
};

const WAVEFORM_HEIGHTS = Array.from({ length: 96 }, (_, i) => {
  const envelope = Math.sin(Math.PI * i / 95) ** 0.55;
  return 9 + envelope * (16 + 38 * Math.sin(i * 0.242) ** 2 + 35 * Math.cos(i * 2.25) ** 4);
});
let streamAttempt = 0;
let retryCount = 0;

const state = {
  isPlaying: false,
  isBuffering: false,
  sourceIdx: 0,
  volume: 0.9,
  isMuted: false,
  metadata: {
    isOnline: true,
    title: STATION.name,
    artist: STATION.slogan,
    nextLine: "",
    djName: "",
    elapsed: 0,
    duration: 0,
    fetchedAt: 0,
    artworkUrl: null,
    raw: "",
  },
  release: {
    tagName: "",
    apkUrl: STATION.githubReleasesUrl,
    sizeLabel: "",
  },
  artworkCache: new Map(),
  hlsInstance: null,
  connectGuardId: null,
  pollTimerId: null,
};

// Audio element WITHOUT crossOrigin="anonymous" so Icecast streams never fail CORS
const audio = new Audio();
audio.preload = "none";

const el = {};

function $(id) {
  return document.getElementById(id);
}

function initDomRefs() {
  el.liveChipText = $("live-chip-text");
  el.djBanner = $("dj-banner");
  el.djName = $("dj-name");
  el.artworkImg = $("artwork-img");
  el.trackTitle = $("track-title");
  el.trackArtist = $("track-artist");
  el.nextUp = $("next-up");
  el.nextUpText = $("next-up-text");
  el.waveformBars = $("waveform-bars");
  el.timeElapsed = $("time-elapsed");
  el.timeDuration = $("time-duration");
  el.playBtn = $("play-btn");
  el.playIcon = $("play-icon");
  el.reconnectBtn = $("reconnect-btn");
  el.muteBtn = $("mute-btn");
  el.muteIcon = $("mute-icon");
  el.volumeSlider = $("volume-slider");
  el.statusLine = $("status-line");
  el.channelButtons = Array.from(document.querySelectorAll("[data-channel]"));
  el.apkDownloadTop = $("apk-download-top");
  el.apkVersionBadge = $("apk-version-badge");
  el.openAppBtn = $("open-app-btn");
  el.whatsappBtn = $("whatsapp-btn");
  el.shareBtn = $("share-btn");
  el.shareToast = $("share-toast");
  el.liveAnnouncer = $("live-announcer");
}

function decodeHtml(input) {
  if (!input) return "";
  const doc = new DOMParser().parseFromString(input, "text/html");
  return (doc.documentElement.textContent || "").trim();
}

function parseTrack(rawInput) {
  const cleaned = decodeHtml(rawInput);
  if (!cleaned) return null;

  const channelNoise = /(vevo|official|oficial|topic|romanticas|music|channel|tv|lyrics|letra|hd|records|espect[aá]culo)$/i;
  const parenNoise = /\s*[(\[](official\s*(music\s*)?video|video\s*(clip\s*)?oficial[^)\]]*|audio\s*oficial|lyric\s*video|lyrics|letra(\s+oficial)?|hd(\s*alta\s*definici[oó]n)?|4k|hq|live|en\s*vivo)[)\]]/gi;
  const trailingNoise = /\s+(letra|lyrics|official\s*video|video\s*(clip\s*)?oficial.*|hd\s+alta\s+definici[oó]n)$/i;

  const cleanPart = (s) =>
    s.replace(parenNoise, "").replace(trailingNoise, "").replace(/\s+/g, " ").replace(/^[-–—\s]+|[-–—\s]+$/g, "").trim();

  const segments = cleaned.split(/\s+[-–—]\s+/).map((s) => s.trim()).filter(Boolean);
  let artist = "";
  let title = cleaned;

  if (segments.length >= 3) {
    let rem = segments.slice();
    while (rem.length >= 3 && (rem[0].toLowerCase() === rem[1].toLowerCase() || channelNoise.test(rem[0]) || /vevo/i.test(rem[0]))) {
      rem.shift();
    }
    artist = rem[0];
    title = rem.slice(1).join(" - ");
  } else if (segments.length === 2) {
    artist = segments[0];
    title = segments[1];
  } else if (cleaned.includes(" / ")) {
    const slashParts = cleaned
      .split(/\s+\/\s+/)
      .map((s) => s.trim())
      .filter((s) => s && !/^video\s*(clip\s*)?oficial/i.test(s));
    if (slashParts.length >= 2) {
      artist = slashParts[0];
      title = slashParts.slice(1).join(" / ");
    }
  }

  const finalTitle = cleanPart(title) || cleaned;
  const finalArtist = cleanPart(artist) || STATION.name;
  const searchQuery =
    finalArtist !== STATION.name ? `${finalArtist} ${finalTitle}` : finalTitle;

  return {
    raw: cleaned,
    title: finalTitle,
    artist: finalArtist,
    searchQuery,
    displayLine:
      finalArtist !== STATION.name ? `${finalTitle} — ${finalArtist}` : finalTitle,
  };
}

function formatClock(totalSeconds) {
  const safe = Math.max(0, Math.floor(totalSeconds));
  const mins = Math.floor(safe / 60);
  const secs = safe % 60;
  return `${mins}:${String(secs).padStart(2, "0")}`;
}

function buildWaveform() {
  if (!el.waveformBars) return;
  el.waveformBars.innerHTML = "";
  WAVEFORM_HEIGHTS.forEach((pct, idx) => {
    const bar = document.createElement("span");
    bar.className = "wave-bar";
    bar.style.height = `${pct}%`;
    bar.style.animationDelay = `${-(idx % 17) * 0.17}s`;
    el.waveformBars.appendChild(bar);
  });
}

function updateWaveformProgress() {
  const { elapsed, duration, fetchedAt } = state.metadata;
  let currentElapsed = 0;
  let ratio = null;
  document.querySelector(".times").hidden = duration <= 0;

  if (duration > 0) {
    const delta = fetchedAt > 0 ? Math.max(0, Math.floor((Date.now() - fetchedAt) / 1000)) : 0;
    currentElapsed = Math.min(duration, elapsed + delta);
    ratio = Math.max(0, Math.min(1, currentElapsed / duration));
    if (el.timeElapsed) el.timeElapsed.textContent = formatClock(currentElapsed);
    if (el.timeDuration) el.timeDuration.textContent = formatClock(duration);
  }

  el.waveformBars.classList.toggle("timed", duration > 0);
  if (!duration) return;
  const bars = el.waveformBars.children;
  const count = bars.length;
  for (let i = 0; i < count; i++) {
    const frac = i / Math.max(1, count - 1);
    const bar = bars[i];
    const isPlayhead = ratio !== null && Math.abs(frac - ratio) < 0.006;
    bar.classList.toggle("is-playhead", isPlayhead);
    bar.classList.toggle("is-elapsed", ratio !== null && frac <= ratio);
  }
}

function setStatus(message, isError = false) {
  if (!el.statusLine) return;
  el.statusLine.textContent = message || "";
  el.statusLine.classList.toggle("is-error", isError);
}

function updatePlayButtonUi() {
  document.body.classList.toggle("is-playing", state.isPlaying);
  if (!el.playBtn || !el.playIcon) return;

  const active = state.isPlaying || state.isBuffering;
  el.playBtn.setAttribute("aria-pressed", String(state.isPlaying));
  el.playBtn.setAttribute(
    "aria-label",
    active ? "Pausar transmisión en vivo" : "Reproducir Bahía Radio Online"
  );

  if (state.isBuffering) {
    el.playIcon.innerHTML = `<span class="spinner" aria-hidden="true"></span>`;
  } else if (state.isPlaying) {
    el.playIcon.innerHTML = `<svg width="28" height="28" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"><rect x="6" y="5" width="4" height="14" rx="1.5"/><rect x="14" y="5" width="4" height="14" rx="1.5"/></svg>`;
  } else {
    el.playIcon.innerHTML = `<svg width="28" height="28" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true" style="margin-left:3px"><path d="M8 5.8v12.4c0 .8.88 1.28 1.55.84l9.5-6.2a1 1 0 0 0 0-1.68l-9.5-6.2A1 1 0 0 0 8 5.8z"/></svg>`;
  }

  $("source").textContent = STREAM_SOURCES[state.sourceIdx].label;
  el.channelButtons.forEach((btn) => {
    const isSelected = btn.dataset.channel === STREAM_SOURCES[state.sourceIdx].id;
    btn.setAttribute("aria-checked", String(isSelected));
  });
}

function updateMuteUi() {
  el.volumeSlider.style.setProperty("--volume", (state.isMuted ? 0 : state.volume * 100) + "%");
  const muted = state.isMuted || state.volume === 0;
  if (el.muteBtn) {
    el.muteBtn.setAttribute("aria-label", muted ? "Activar sonido" : "Silenciar radio");
  }
  if (el.muteIcon) {
    el.muteIcon.innerHTML = muted
      ? `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><line x1="23" y1="9" x2="17" y2="15"/><line x1="17" y1="9" x2="23" y2="15"/></svg>`
      : `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><path d="M15.54 8.46a5 5 0 0 1 0 7.07"/><path d="M19.07 4.93a10 10 0 0 1 0 14.14"/></svg>`;
  }
}

function destroyHls() {
  if (state.connectGuardId) {
    clearTimeout(state.connectGuardId);
    state.connectGuardId = null;
  }
  if (state.hlsInstance) {
    try {
      state.hlsInstance.destroy();
    } catch (_) {
      // ignore cleanup error
    }
    state.hlsInstance = null;
  }
}

let hlsScriptPromise = null;
function loadHlsLibrary() {
  if (window.Hls) return Promise.resolve(window.Hls);
  if (hlsScriptPromise) return hlsScriptPromise;
  hlsScriptPromise = new Promise((resolve, reject) => {
    const script = document.createElement("script");
    script.src = "https://cdn.jsdelivr.net/npm/hls.js@1.5.20/dist/hls.min.js";
    script.async = true;
    script.onload = () => (window.Hls ? resolve(window.Hls) : reject(new Error("HLS unavailable")));
    script.onerror = () => reject(new Error("Failed to load hls.js"));
    document.head.appendChild(script);
  });
  return hlsScriptPromise;
}

async function startStream(sourceIdx, triedCount = 0) {
  const attempt = ++streamAttempt;
  retryCount = triedCount;
  state.sourceIdx = sourceIdx % STREAM_SOURCES.length;
  const source = STREAM_SOURCES[state.sourceIdx];
  state.isBuffering = true;
  state.isPlaying = false;
  setStatus(`Conectando a ${source.label}…`, false);
  updatePlayButtonUi();
  destroyHls();

  state.connectGuardId = setTimeout(() => {
    if (attempt === streamAttempt && state.isBuffering) {
      fallbackOrStop(triedCount);
    }
  }, 8500);

  try {
    audio.pause();
    audio.removeAttribute("src");
    audio.load();
    audio.volume = state.isMuted ? 0 : state.volume;

    if (source.isHls) {
      if (audio.canPlayType("application/vnd.apple.mpegurl")) {
        audio.src = source.url;
      } else {
        const Hls = await loadHlsLibrary();
        if (attempt !== streamAttempt) return;
        if (!Hls.isSupported()) throw new Error("HLS not supported");
        const hls = new Hls({ enableWorker: true, lowLatencyMode: true });
        state.hlsInstance = hls;
        hls.loadSource(source.url);
        hls.attachMedia(audio);
        await new Promise((resolve, reject) => {
          const t = setTimeout(() => reject(new Error("HLS timeout")), 6500);
          hls.on(Hls.Events.MANIFEST_PARSED, () => {
            clearTimeout(t);
            resolve();
          });
          hls.on(Hls.Events.ERROR, (_ev, data) => {
            if (data.fatal) {
              clearTimeout(t);
              reject(new Error("HLS fatal"));
            }
          });
        });
      }
    } else {
      audio.src = `${source.url}?t=${Date.now()}`;
    }

    if (attempt !== streamAttempt) return;
    await audio.play();
    if (attempt !== streamAttempt) return;
    clearTimeout(state.connectGuardId);
    state.connectGuardId = null;
    state.isBuffering = false;
    state.isPlaying = true;
    setStatus("");
    updatePlayButtonUi();
    syncMediaSession();
  } catch (_) {
    if (attempt === streamAttempt) fallbackOrStop(triedCount);
  }
}

function fallbackOrStop(triedCount) {
  destroyHls();
  if (triedCount + 1 < STREAM_SOURCES.length) {
    const nextIdx = (state.sourceIdx + 1) % STREAM_SOURCES.length;
    setStatus(`Cambiando a ${STREAM_SOURCES[nextIdx].label}…`, false);
    startStream(nextIdx, triedCount + 1);
  } else {
    stopStream();
    setStatus("No se pudo iniciar la señal. Pulsa reproducir o prueba otro canal.", true);
    updatePlayButtonUi();
  }
}

function stopStream() {
  streamAttempt++;
  destroyHls();
  audio.pause();
  audio.removeAttribute("src");
  audio.load();
  state.isPlaying = false;
  state.isBuffering = false;
  syncMediaSession();
  setStatus("");
  updatePlayButtonUi();
}

function togglePlay() {
  if (state.isPlaying || state.isBuffering) {
    stopStream();
  } else {
    startStream(state.sourceIdx, 0);
  }
}

function syncMediaSession() {
  if (!("mediaSession" in navigator)) return;
  const { title, artist, djName, artworkUrl } = state.metadata;
  const displayArtist = djName
    ? artist && artist !== STATION.name
      ? `En vivo: ${djName} • ${artist}`
      : `En vivo: ${djName}`
    : artist;

  try {
    navigator.mediaSession.metadata = new MediaMetadata({
      title: title || STATION.name,
      artist: displayArtist || STATION.slogan,
      album: STATION.name,
      artwork: artworkUrl
        ? [{ src: artworkUrl, sizes: "600x600", type: "image/jpeg" }]
        : [],
    });
    navigator.mediaSession.playbackState = state.isPlaying ? "playing" : "paused";
    navigator.mediaSession.setActionHandler("play", () => startStream(state.sourceIdx, 0));
    navigator.mediaSession.setActionHandler("pause", stopStream);
    navigator.mediaSession.setActionHandler("stop", stopStream);
  } catch (_) {
    // ignore unsupported mediaSession fields
  }
}

async function resolveArtwork(searchQuery) {
  const key = (searchQuery || "").trim().toLowerCase();
  if (key.length < 3 || key === STATION.name.toLowerCase()) return null;

  const cached = state.artworkCache.get(key);
  if (cached && cached.expiresAt > Date.now()) return cached.url;

  try {
    const res = await fetch(
      `https://itunes.apple.com/search?term=${encodeURIComponent(searchQuery)}&media=music&entity=song&limit=3`
    );
    if (!res.ok) return null;
    const data = await res.json();
    const raw = data?.results?.find((r) => r.artworkUrl100)?.artworkUrl100;
    const hd = raw ? raw.replace("100x100bb", "600x600bb").replace("100x100", "600x600") : null;
    if (state.artworkCache.size > 120) state.artworkCache.clear();
    state.artworkCache.set(key, {
      url: hd,
      expiresAt: Date.now() + (hd ? 6 * 3600 * 1000 : 15 * 60 * 1000),
    });
    return hd;
  } catch (_) {
    return null;
  }
}

function updateMetadataUi(trackChanged) {
  const { title, artist, nextLine, djName, artworkUrl, isOnline } = state.metadata;

  if (el.trackTitle) el.trackTitle.textContent = title;
  if (el.trackArtist) el.trackArtist.textContent = artist;

  el.liveChipText.textContent = isOnline ? "En vivo" : "Sin señal";
  document.querySelector(".live").classList.toggle("offline", !isOnline);
  el.trackTitle.classList.toggle("long", title.length > 22);
  if (trackChanged && !matchMedia("(prefers-reduced-motion: reduce)").matches) {
    document.querySelector(".song").animate(
      [{ opacity: 0, transform: "translateY(8px)" }, { opacity: 1, transform: "none" }],
      { duration: 400 }
    );
  }
  setHeart($("save"), state.metadata);
  if (trackChanged) recordListening();

  if (el.djBanner && el.djName) {
    if (djName) {
      el.djBanner.hidden = false;
      el.djName.textContent = djName;
    } else {
      el.djBanner.hidden = true;
    }
  }

  if (el.nextUp && el.nextUpText) {
    if (nextLine) {
      el.nextUp.hidden = false;
      el.nextUpText.textContent = nextLine;
      el.nextUpText.title = nextLine;
    } else {
      el.nextUp.hidden = true;
    }
  }

  if (!artworkUrl) {
    el.artworkImg.hidden = true;
  } else if (el.artworkImg.src !== artworkUrl) {
    el.artworkImg.hidden = true;
    el.artworkImg.alt = `Carátula de ${title}`;
    el.artworkImg.src = artworkUrl;
  } else if (el.artworkImg.naturalWidth) {
    el.artworkImg.hidden = false;
  }

  if (el.whatsappBtn) {
    const songLine = artist !== STATION.name ? `${title} — ${artist}` : title;
    const greeting =
      title && title !== STATION.name
        ? `¡Hola Bahía Radio Online! Estoy escuchando "${songLine}" y quiero enviar un saludo a cabina:`
        : "¡Hola Bahía Radio Online! Les escribo para enviar un saludo a cabina:";
    el.whatsappBtn.href = `${STATION.whatsappBase}?text=${encodeURIComponent(greeting)}`;
  }

  if (trackChanged && el.liveAnnouncer && title !== STATION.name) {
    el.liveAnnouncer.textContent = `Sonando ahora: ${title}, de ${artist}.`;
  }

  updateWaveformProgress();
  syncMediaSession();
}

async function pollNowPlaying() {
  try {
    const res = await fetch(STATION.nowPlayingApi, { cache: "no-store" });
    if (!res.ok) return;
    const data = await res.json();
    const parsed = parseTrack(data.suena);
    const nextParsed = parseTrack(data.siguiente);
    const prevRaw = state.metadata.raw;
    const newRaw = parsed?.raw || "";
    const trackChanged = newRaw !== prevRaw;

    state.metadata = {
      isOnline: data.al_aire !== false,
      title: parsed?.title || STATION.name,
      artist: parsed?.artist || STATION.slogan,
      nextLine: nextParsed?.displayLine || "",
      djName: (data.locutor || "").trim(),
      elapsed: Number.isFinite(data.transcurrido) ? Math.max(0, data.transcurrido) : 0,
      duration: Number.isFinite(data.duracion) ? Math.max(0, data.duracion) : 0,
      fetchedAt: Date.now(),
      artworkUrl: !parsed || trackChanged ? null : state.metadata.artworkUrl,
      raw: newRaw,
    };

    updateMetadataUi(trackChanged);

    if (parsed && (!state.metadata.artworkUrl || trackChanged)) {
      const art = await resolveArtwork(parsed.searchQuery);
      if (art && state.metadata.raw === newRaw) {
        state.metadata.artworkUrl = art;
        recordListening();
        updateMetadataUi(false);
      }
    }
  } catch (_) {
    // keep previous metadata quietly
  } finally {
    const nextDelay = document.hidden ? 45000 : 10000;
    clearTimeout(state.pollTimerId);
    state.pollTimerId = setTimeout(pollNowPlaying, nextDelay);
  }
}

async function fetchLatestRelease() {
  try {
    const res = await fetch(STATION.githubReleaseApi, {
      headers: { Accept: "application/vnd.github+json" },
    });
    if (!res.ok) return;
    const data = await res.json();
    const apk = (data.assets || []).find((a) => (a.name || "").toLowerCase().endsWith(".apk"));
    if (data.tag_name) state.release.tagName = data.tag_name;
    if (apk?.browser_download_url) state.release.apkUrl = apk.browser_download_url;
    if (apk?.size) {
      state.release.sizeLabel = `${(apk.size / (1024 * 1024)).toFixed(1)} MB`;
    }
  } catch (_) {
    // keep defaults
  }

  if (state.release.tagName) {
    el.apkVersionBadge.textContent = [`Android ${state.release.tagName}`, state.release.sizeLabel].filter(Boolean).join(" • ");
  }
  if (el.apkDownloadTop) {
    el.apkDownloadTop.href = state.release.apkUrl;
  }

}

function setupOpenInAppFallback() {
  if (!el.openAppBtn) return;
  const isAndroid = /Android/i.test(navigator.userAgent || "");
  if (!isAndroid) {
    el.openAppBtn.hidden = true;
    return;
  }
  const route = document.body.dataset.route || "envivo";
  const path = route === "pedir" ? "pedir" : "envivo";
  const fallback = encodeURIComponent(state.release.apkUrl || STATION.githubReleasesUrl);
  el.openAppBtn.href = `intent://bahiaradio-online.github.io/${path}#Intent;scheme=https;package=${STATION.packageName};S.browser_fallback_url=${fallback};end`;
  el.openAppBtn.hidden = false;
  $("request-app").hidden = false;
  $("request-app").href = el.openAppBtn.href.replace("/envivo#", "/pedir#");
}

async function handleShare() {
  const { title, artist } = state.metadata;
  const song = title !== STATION.name ? `"${title} — ${artist}"` : STATION.name;
  const text = `Escucha ${song} en vivo por ${STATION.name} — ${STATION.slogan}:`;
  const url = STATION.smartLiveUrl;

  if (navigator.share) {
    try {
      await navigator.share({ title: STATION.name, text, url });
      return;
    } catch (error) {
      if (error.name === "AbortError") return;
    }
  }

  try {
    await navigator.clipboard.writeText(`${text} ${url}`);
    if (el.shareToast) {
      el.shareToast.textContent = "Enlace copiado. Compártelo en WhatsApp o tus estados.";
      setTimeout(() => {
        if (el.shareToast) el.shareToast.textContent = "";
      }, 3600);
    }
  } catch (_) {
    if (el.shareToast) {
      el.shareToast.textContent = url;
    }
  }
}

function bindEvents() {
  el.playBtn?.addEventListener("click", togglePlay);
  el.reconnectBtn.onclick = $("retry").onclick = () => startStream(state.sourceIdx);

  el.muteBtn?.addEventListener("click", () => {
    state.isMuted = !state.isMuted;
    if (!state.volume) state.volume = 0.9;
    audio.volume = state.isMuted ? 0 : state.volume;
    if (el.volumeSlider) el.volumeSlider.value = String(state.isMuted ? 0 : state.volume);
    updateMuteUi();
  });

  el.volumeSlider?.addEventListener("input", (e) => {
    const val = Math.max(0, Math.min(1, Number(e.target.value)));
    state.volume = val;
    state.isMuted = val === 0;
    audio.volume = val;
    updateMuteUi();
  });

  el.channelButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
      const idx = STREAM_SOURCES.findIndex((s) => s.id === btn.dataset.channel);
      if (idx >= 0) {
        state.sourceIdx = idx;
        updatePlayButtonUi();
        if (state.isPlaying || state.isBuffering) {
          startStream(idx, 0);
        }
      }
    });
  });

  el.shareBtn?.addEventListener("click", handleShare);

  audio.addEventListener("playing", () => {
    retryCount = 0;
    state.isBuffering = false;
    state.isPlaying = true;
    recordListening();
    setStatus("");
    updatePlayButtonUi();
    syncMediaSession();
  });

  audio.addEventListener("waiting", () => {
    if (state.isPlaying) {
      state.isBuffering = true;
      updatePlayButtonUi();
    }
  });

  audio.addEventListener("error", () => {
    if (state.isPlaying || state.isBuffering) {
      fallbackOrStop(retryCount);
    }
  });

  window.addEventListener("online", () => {
    if (state.isPlaying || state.isBuffering) {
      setStatus("Conexión recuperada, reconectando señal…", false);
      startStream(0, 0);
    }
  });

  document.addEventListener("visibilitychange", () => {
    if (!document.hidden) {
      pollNowPlaying();
    }
  });

  window.addEventListener("keydown", (e) => {
    if (
      e.code === "Space" && !dialog.open &&
      document.activeElement &&
      !["INPUT", "TEXTAREA", "BUTTON", "A", "SUMMARY"].includes(document.activeElement.tagName)
    ) {
      e.preventDefault();
      togglePlay();
    }
  });
}

document.addEventListener("DOMContentLoaded", () => {
  initDomRefs();
  buildWaveform();
  updatePlayButtonUi();
  updateMuteUi();
  bindEvents();
  setupPanels();
  setupOpenInAppFallback();
  pollNowPlaying();
  fetchLatestRelease().then(setupOpenInAppFallback);
  setInterval(updateWaveformProgress, 1000);
});
