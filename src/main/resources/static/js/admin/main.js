import { api } from "../common/api.js";
import { $, escapeHtml, setStatus } from "../common/dom.js";

const POLL_INTERVAL_MS = 5000;

const state = {
  monitor: null,
  pollTimer: null,
  busy: false
};

function adminStatus(msg, type) {
  setStatus($("admin-status"), msg, type);
}

function fmtNum(value) {
  if (value === null || value === undefined || Number.isNaN(value)) {
    return "-";
  }
  return Math.round(Number(value)) + " m";
}

function fmtDate(value) {
  if (!value) {
    return "-";
  }
  const d = new Date(value);
  return Number.isNaN(d.getTime()) ? value : d.toLocaleString("ca-ES");
}

function render(monitor) {
  state.monitor = monitor;

  $("etapa").textContent = monitor.etapaActualOrdre ?? "-";
  $("distancia").textContent = fmtNum(monitor.distanciaRestantMetres);
  $("actualitzacio").textContent = fmtDate(monitor.ultimaActualitzacio);
  $("pistes").textContent = monitor.pistesDemanades ?? 0;

  const hasCoords = monitor.ultimaLatitud != null && monitor.ultimaLongitud != null;
  const maps = $("maps-link");
  if (hasCoords) {
    const q = encodeURIComponent(monitor.ultimaLatitud + "," + monitor.ultimaLongitud);
    maps.href = "https://www.google.com/maps?q=" + q;
    maps.textContent = "Obrir ultima ubicacio a Google Maps";
    const embedUrl = "https://www.google.com/maps?q=" + q + "&z=17&output=embed";
    const frame = $("maps-frame");
    if (frame.getAttribute("src") !== embedUrl) {
      frame.src = embedUrl;
    }
    frame.hidden = false;
    $("maps-empty").hidden = true;
  } else {
    maps.removeAttribute("href");
    maps.textContent = "Sense ubicacio registrada encara";
    $("maps-frame").hidden = true;
    $("maps-empty").hidden = false;
  }

  const logs = Array.isArray(monitor.logs) ? monitor.logs : [];
  const logsWrap = $("logs");
  logsWrap.innerHTML = logs.length ? "" : '<p class="status">Encara no hi ha esdeveniments.</p>';

  logs.forEach((log) => {
    const item = document.createElement("article");
    item.className = "log-item";
    item.innerHTML =
      '<div class="t">' + escapeHtml(fmtDate(log.timestamp)) + "</div>"
      + "<div><b>Etapa " + escapeHtml(String(log.etapaOrdre ?? "-")) + "</b> · "
      + escapeHtml(log.accio || "-") + "</div>"
      + "<div>" + escapeHtml(log.detall || "") + "</div>";
    logsWrap.appendChild(item);
  });
}

async function carregarMonitor() {
  if (state.busy) {
    return;
  }

  state.busy = true;
  try {
    render(await api("/api/gimcana/admin/monitor"));
    adminStatus("Monitor actualitzat", "ok");
  } catch (err) {
    adminStatus("Error carregant monitor", "err");
  } finally {
    state.busy = false;
  }
}

async function forcar(ordre) {
  try {
    await api("/api/gimcana/admin/forcar/" + ordre, { method: "POST" });
    adminStatus("Etapa forcada a ordre " + ordre, "ok");
    await carregarMonitor();
  } catch (err) {
    adminStatus("No s'ha pogut forcar etapa", "err");
  }
}

async function reiniciar() {
  try {
    await api("/api/gimcana/admin/reiniciar", { method: "POST" });
    adminStatus("Partida reiniciada", "ok");
    await carregarMonitor();
  } catch (err) {
    adminStatus("No s'ha pogut reiniciar", "err");
  }
}

function getCurrentOrdre() {
  const val = state.monitor && Number.isFinite(Number(state.monitor.etapaActualOrdre))
    ? Number(state.monitor.etapaActualOrdre)
    : 1;
  return Math.max(1, Math.floor(val));
}

function wireEvents() {
  $("btn-avancar").addEventListener("click", () => forcar(getCurrentOrdre() + 1));
  $("btn-retrocedir").addEventListener("click", () => forcar(Math.max(1, getCurrentOrdre() - 1)));

  $("btn-forcar").addEventListener("click", async () => {
    const ordre = Number($("ordre-input").value);
    if (!Number.isFinite(ordre) || ordre < 1) {
      adminStatus("Introdueix un ordre valid (>=1)", "err");
      return;
    }
    await forcar(Math.floor(ordre));
  });

  $("btn-reiniciar").addEventListener("click", async () => {
    if (confirm("Vols reiniciar la partida?")) {
      await reiniciar();
    }
  });
}

async function bootstrap() {
  wireEvents();
  await carregarMonitor();
  state.pollTimer = setInterval(carregarMonitor, POLL_INTERVAL_MS);
}

bootstrap();
