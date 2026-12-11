const fields = {
  title: "TITLE",
  releaseYear: "RELEASE_YEAR",
  director: "DIRECTOR",
  description: "DESCRIPTION"
};

export function initMovieDetailsEditor({ dialog, form, restore, cancel, status, api, readDetails, onSaved, onError }) {
  const submit = form.querySelector('[type="submit"]');
  let session;

  function clearSession() {
    session?.request?.abort();
    session = undefined;
  }

  function close() {
    clearSession();
    if (dialog.open) dialog.close();
  }

  function open(entry) {
    clearSession();
    const initial = readDetails(entry);
    session = { id: entry.id, initial };
    for (const name of Object.keys(fields)) form.elements[name].value = initial[name] ?? "";
    restore.hidden = entry.tmdbId == null || !entry.detailsEdited;
    submit.disabled = false;
    restore.disabled = false;
    status.textContent = "";
    dialog.showModal();
  }

  async function save(method, data) {
    if (!session || session.request) return;
    const active = session;
    const controller = new AbortController();
    active.request = controller;
    status.textContent = "";
    submit.disabled = true;
    restore.disabled = true;
    try {
      const entry = await api("/api/library/" + active.id + "/details", { method, data, signal: controller.signal });
      if (session !== active) return;
      close();
      onSaved(entry);
    } catch (error) {
      if (session === active) onError(error, status);
    } finally {
      if (session === active) {
        active.request = undefined;
        submit.disabled = false;
        restore.disabled = false;
      }
    }
  }

  form.addEventListener("submit", event => {
    event.preventDefault();
    if (!session || session.request) return;
    const data = { changed: [] };
    for (const [name, field] of Object.entries(fields)) {
      const input = form.elements[name];
      const text = input.value.trim();
      const value = input.type === "number" && text !== "" ? input.valueAsNumber : text || null;
      if (value === (session.initial[name] ?? null)) continue;
      data[name] = value;
      data.changed.push(field);
    }
    if (data.changed.length) void save("PATCH", data);
    else close();
  });
  restore.addEventListener("click", () => void save("DELETE"));
  cancel.addEventListener("click", close);
  dialog.addEventListener("close", () => {
    if (!dialog.open) clearSession();
  });

  return { open, close };
}
