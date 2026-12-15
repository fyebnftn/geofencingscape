import { api } from "../common/api.js";
import { $, escapeHtml, setStatus } from "../common/dom.js";

const GEO_INTERVAL_MS = 5000;

const state = {
  current: null,
  lastEtapaOrdre: null,
  hint1Shown: false,
  hint2Shown: false,
  geoTimer: null,
  requestInFlight: false,
  enigmaKey: null
};

const RICH_TEXT_TAGS = new Set([
  "b", "strong", "i", "em", "u", "s", "br", "p", "div",
  "ul", "ol", "li", "blockquote", "span"
]);

function sanitizeRichNode(node) {
  if (node.nodeType === Node.TEXT_NODE) {
    return document.createTextNode(node.nodeValue || "");
  }

  if (node.nodeType !== Node.ELEMENT_NODE) {
    return document.createDocumentFragment();
  }

  const tag = node.tagName.toLowerCase();
  if (tag === "img") {
    const source = node.getAttribute("src");
    const alt = node.getAttribute("alt") || "";
    if (!source) {
      return document.createTextNode(alt);
    }

    try {
      const url = new URL(source, window.location.href);
      if (url.origin !== window.location.origin || !["http:", "https:"].includes(url.protocol)) {
        return document.createTextNode(alt);
      }

      const image = document.createElement("img");
      image.src = url.href;
      image.alt = alt;
      image.loading = "lazy";
      image.decoding = "async";
      return image;
    } catch (err) {
      return document.createTextNode(alt);
    }
  }

  const fragment = document.createDocumentFragment();
  if (!RICH_TEXT_TAGS.has(tag)) {
    node.childNodes.forEach((child) => fragment.appendChild(sanitizeRichNode(child)));
    return fragment;
  }

  const element = document.createElement(tag);
  node.childNodes.forEach((child) => element.appendChild(sanitizeRichNode(child)));
  return element;
}

function setRichContent(element, value) {
  element.replaceChildren();
  if (!value) {
    return;
  }

  const template = document.createElement("template");
  template.innerHTML = String(value);
  template.content.childNodes.forEach((node) => {
    element.appendChild(sanitizeRichNode(node));
  });
}

function parseOpcions(raw) {
  if (!raw) {
    return [];
  }

  const trimmed = raw.trim();
  if (!trimmed) {
    return [];
  }

  if ((trimmed.startsWith("[") && trimmed.endsWith("]")) || (trimmed.startsWith("\"") && trimmed.endsWith("\""))) {
    try {
      const parsed = JSON.parse(trimmed);
      if (Array.isArray(parsed)) {
        return parsed.map((x) => String(x).trim()).filter(Boolean);
      }
    } catch (err) {
      // not valid JSON: fall back to "|" separated values
    }
  }

  return trimmed.split("|").map((x) => x.trim()).filter(Boolean);
}

function render(estat) {
  state.current = estat;
  state.hint1Shown = Boolean(estat.pista1Demanada);
  state.hint2Shown = Boolean(estat.pista2Demanada);
  if (state.lastEtapaOrdre === null) {
    state.lastEtapaOrdre = estat.etapaActualOrdre;
  }

  $("badge-etapa").textContent = "Etapa " + estat.etapaActualOrdre;
  $("titol").textContent = estat.titol || "Etapa";
  $("subtitol").textContent = estat.subtitol || "";
  setRichContent($("intro"), estat.introText);

  const avis = $("avis");
  if (estat.avisMoto) {
    setRichContent(avis, estat.avisMoto);
    avis.classList.remove("hidden");
  } else {
    avis.classList.add("hidden");
  }

  const video = $("video");
  if (estat.videoUrl) {
    if (video.getAttribute("src") !== estat.videoUrl) {
      video.src = estat.videoUrl;
    }
    video.classList.remove("hidden");
  } else {
    if (video.hasAttribute("src")) {
      video.removeAttribute("src");
      video.load();
    }
    video.classList.add("hidden");
  }

  if (estat.teEnigmaIntermig && !estat.enigmaIntermigResolt) {
    const enigmaKey = estat.etapaActualOrdre + "|" + estat.preguntaEnigma;
    if (state.enigmaKey !== enigmaKey) {
      state.enigmaKey = enigmaKey;
      renderEnigma(estat);
    }
    $("enigma-card").classList.remove("hidden");
    $("desti-card").classList.add("hidden");
  } else {
    $("enigma-card").classList.add("hidden");
    renderDesti(estat);
    $("desti-card").classList.remove("hidden");
  }
}

function setFeedback(msg, type) {
  setStatus($("feedback-enigma"), msg, type);
}

function obtenirRespostaForm(form) {
  const checked = form.querySelector('input[type="radio"][name="resposta"]:checked');
  if (checked) {
    return checked.value;
  }

  const textInput = form.querySelector('input[type="text"][name="resposta"]');
  return textInput ? textInput.value.trim() : "";
}

function renderEnigma(estat) {
  setRichContent(
    $("pregunta"),
    estat.preguntaEnigma || "Resuelve el siguiente enigma para desbloquear el próximo destino."
  );
  setFeedback("", "");

  const form = $("form-enigma");
  form.innerHTML = "";

  if ((estat.tipusPregunta || "").toUpperCase() === "RADIO") {
    const list = document.createElement("div");
    list.className = "radio-list";

    parseOpcions(estat.opcionsJson).forEach((opt, idx) => {
      const row = document.createElement("label");
      row.className = "radio-item";
      row.innerHTML = '<input type="radio" name="resposta" value="' + escapeHtml(opt) + '" id="opt-' + idx + '">'
        + "<span>" + escapeHtml(opt) + "</span>";
      list.appendChild(row);
    });

    form.appendChild(list);
  } else {
    const input = document.createElement("input");
    input.className = "input";
    input.name = "resposta";
    input.type = "text";
    input.placeholder = "Escribe la respuesta";
    input.required = true;
    form.appendChild(input);
  }

  const submit = document.createElement("button");
  submit.type = "submit";
  submit.className = "btn";
  submit.textContent = "Validar respuesta";
  form.appendChild(submit);

  form.onsubmit = async (ev) => {
    ev.preventDefault();
    const resposta = obtenirRespostaForm(form);
    if (!resposta) {
      setFeedback("Selecciona o escribe una respuesta.", "warn");
      return;
    }

    try {
      submit.disabled = true;
      const result = await api("/api/gimcana/resposta", {
        method: "POST",
        body: JSON.stringify({ resposta })
      });

      if (result && result.correcta) {
        setFeedback("Resposta correcta!", "ok");
        await refrescarEstat();
      } else {
        setFeedback("Respuesta incorrecta. Inténtalo de nuevo.", "err");
      }
    } catch (err) {
      setFeedback("Error validando respuesta.", "err");
    } finally {
      submit.disabled = false;
    }
  };
}

function renderHint(id, shown, text) {
  const el = $(id);
  if (shown && text) {
    setRichContent(el, text);
    el.classList.remove("hidden");
  } else {
    el.classList.add("hidden");
  }
}

function renderDesti(estat) {
  setRichContent(
    $("desti"),
    estat.enigmaDestiSeguent || "Etapa final alcanzada. ¡Disfruta del final!"
  );
  renderHint("hint1", state.hint1Shown, estat.pista1);
  renderHint("hint2", state.hint2Shown, estat.pista2);
  renderHint3Map(estat);
}

function renderHint3Map(estat) {
  const wrap = $("hint3-map");
  const lat = Number(estat.pista3Latitud);
  const lng = Number(estat.pista3Longitud);
  if (
    estat.pista3Latitud == null
    || estat.pista3Longitud == null
    || !Number.isFinite(lat)
    || !Number.isFinite(lng)
    || Math.abs(lat) > 90
    || Math.abs(lng) > 180
  ) {
    wrap.classList.add("hidden");
    $("hint3-map-frame").removeAttribute("src");
    $("hint3-map-link").removeAttribute("href");
    return;
  }

  const query = encodeURIComponent(lat + "," + lng);
  const embedUrl = "https://www.google.com/maps?q=" + query + "&z=18&output=embed";
  const map = $("hint3-map-frame");
  if (map.getAttribute("src") !== embedUrl) {
    map.src = embedUrl;
  }
  $("hint3-map-link").href = "https://www.google.com/maps?q=" + query;
  $("hint3-radius").textContent = "La prueba se activa dentro de " + estat.radiMetres + " m de este punto.";
  wrap.classList.remove("hidden");
}

async function refrescarEstat() {
  render(await api("/api/gimcana/estat"));
}

async function demanarPista(nivell) {
  if ((nivell === 2 && !state.hint1Shown) || (nivell === 3 && !state.hint2Shown)) {
    setStatus($("hint-request-status"), "Consulta primero la pista anterior", "warn");
    return;
  }

  try {
    await api("/api/gimcana/pista/" + nivell, { method: "POST" });
    setStatus($("hint-request-status"), "", "");
    if (nivell === 1) {
      state.hint1Shown = true;
    }
    if (nivell === 2) {
      state.hint2Shown = true;
    }
    await refrescarEstat();
  } catch (err) {
    alert("No se ha podido pedir la pista " + nivell);
  }
}

function enviarUbicacio() {
  if (state.requestInFlight) {
    return;
  }

  const geoStatus = $("geo-status");

  if (!navigator.geolocation) {
    setStatus(geoStatus, "Geolocalización no soportada", "err");
    return;
  }

  state.requestInFlight = true;
  navigator.geolocation.getCurrentPosition(async (pos) => {
    try {
      setStatus(geoStatus, "Ubicación enviada");

      const before = state.current ? state.current.etapaActualOrdre : null;
      const estat = await api("/api/gimcana/ubicacio", {
        method: "POST",
        body: JSON.stringify({
          lat: pos.coords.latitude,
          lng: pos.coords.longitude
        })
      });

      render(estat);
      const after = estat ? estat.etapaActualOrdre : null;

      if (before !== null && after !== null && after !== before) {
        if (navigator.vibrate) {
          navigator.vibrate([180, 60, 220]);
        }
        state.hint1Shown = false;
        state.hint2Shown = false;
        await refrescarEstat();
      }

      state.lastEtapaOrdre = after;
    } catch (err) {
      setStatus(geoStatus, "Error enviando ubicación", "err");
    } finally {
      state.requestInFlight = false;
    }
  }, () => {
    setStatus(geoStatus, "Permiso de geolocalización denegado", "warn");
    state.requestInFlight = false;
  }, {
    enableHighAccuracy: true,
    maximumAge: 3000,
    timeout: 7000
  });
}

function initEvents() {
  $("btn-pista1").addEventListener("click", () => demanarPista(1));
  $("btn-pista2").addEventListener("click", () => demanarPista(2));
  $("btn-pista3").addEventListener("click", () => demanarPista(3));
  $("btn-recarregar").addEventListener("click", refrescarEstat);
}

async function bootstrap() {
  initEvents();
  try {
    await refrescarEstat();
  } catch (err) {
    $("titol").textContent = "Error cargando partida";
    $("intro").textContent = "No se ha podido conectar con el servidor.";
  }

  enviarUbicacio();
  state.geoTimer = setInterval(enviarUbicacio, GEO_INTERVAL_MS);
}

bootstrap();
