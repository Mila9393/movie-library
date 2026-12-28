export const listWords = {
  en: {
    copyList: "Copy list", preparingList: "Preparing the list…", copiedList: "Films copied: {count}",
    listChanged: "The collection changed. Refresh the list and try again.",
    manualCopy: "Automatic copying is unavailable. Copy the selected list manually."
  },
  fr: {
    copyList: "Copier la liste", preparingList: "Préparation de la liste…", copiedList: "Films copiés : {count}",
    listChanged: "La collection a changé. Actualisez la liste et réessayez.",
    manualCopy: "La copie automatique est indisponible. Copiez manuellement la sélection."
  },
  ru: {
    copyList: "Скопировать список", preparingList: "Готовлю список…", copiedList: "Скопировано фильмов: {count}",
    listChanged: "Коллекция изменилась. Обновите список и попробуйте ещё раз.",
    manualCopy: "Автоматическое копирование недоступно. Скопируйте выделенный список вручную."
  }
};

export function formatList(films, language) {
  const order = new Intl.Collator(language, { sensitivity: "base", numeric: true });
  return [...films]
    .sort((a, b) => order.compare(a.title, b.title) || (a.year ?? Infinity) - (b.year ?? Infinity))
    .map(({ title, year }, i) => `${i + 1}. ${title}${year ? " (" + year + ")" : ""}`)
    .join("\n");
}

// Read every matching page independently of the visible poster grid.
export async function collectFilms(view, fetchPage, titleOf, signal) {
  const query = new URLSearchParams(view.query);
  const films = new Map();
  for (let page = 0; ; page++) {
    query.set("page", page);
    const result = await fetchPage(query, signal);
    signal.throwIfAborted();
    if (result.total !== view.total || !result.items.length) return null;
    for (const { id, movie } of result.items) {
      if (films.has(id)) return null;
      films.set(id, { title: titleOf(movie).replace(/\s+/gu, " ").trim(), year: movie.releaseYear });
    }
    if (!result.hasNext) break;
  }
  return films.size === view.total ? [...films.values()] : null;
}

export function initListCopy({ button, status, dialog, fetchPage, titleOf, language, t, onError }) {
  const output = dialog.querySelector("textarea");
  let view;
  let request;
  dialog.addEventListener("close", () => { output.value = ""; });

  function reset() {
    request?.abort();
    request = null;
    status.textContent = "";
    if (dialog.open) dialog.close();
  }

  function update(next) {
    if (next !== view) reset();
    view = next;
    button.disabled = Boolean(request) || !view.total;
  }

  button.addEventListener("click", async () => {
    const active = new AbortController();
    request = active;
    button.disabled = true;
    status.textContent = t("preparingList");
    try {
      const films = await collectFilms(view, fetchPage, titleOf, active.signal);
      active.signal.throwIfAborted();
      if (!films) {
        status.textContent = t("listChanged");
        return;
      }
      const text = formatList(films, language());
      try {
        await navigator.clipboard.writeText(text);
        if (request === active) status.textContent = t("copiedList").replace("{count}", films.length);
      } catch {
        if (request !== active) return;
        status.textContent = "";
        output.value = text;
        dialog.showModal();
        output.focus();
        output.select();
      }
    } catch (error) {
      if (request === active) onError(error, status);
    } finally {
      if (request === active) {
        request = null;
        update(view);
      }
    }
  });

  return { update, reset };
}
