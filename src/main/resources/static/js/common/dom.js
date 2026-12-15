export const $ = (id) => document.getElementById(id);

export function escapeHtml(value) {
  return String(value)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

export function setStatus(el, msg, type = "") {
  el.textContent = msg;
  el.className = ("status " + type).trim();
}
