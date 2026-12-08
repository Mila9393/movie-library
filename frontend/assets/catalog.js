import { createMovieCard } from "./movie-card.js";

export const catalogWords = {
  en: {
    catalog: "Search TMDB", searchBy: "Search by", actor: "Actor", filmTitleOption: "Film title", directorOption: "Director",
    filmTitleQuery: "Enter the film title", directorQuery: "Enter the director’s name", actorQuery: "Enter the actor’s name",
    find: "Find", manual: "+ Add manually", collectionSuggestions: "Get suggestions from my collection",
    chooseDirector: "Choose a director to see their films.", chooseActor: "Choose an actor to see their films.",
    noPeople: "No matches for this name.", alreadyInLibrary: "Already in my collection", catalogDetails: "Details",
    catalogWatchlist: "Add to watchlist", catalogWatchlistSaved: "Added to your watchlist.",
    catalogUnavailable: "TMDB is unavailable. You can add a film manually in My films.",
    catalogDuplicate: "This film is already in your library.",
    tmdbCredit: "This product uses the TMDB API but is not endorsed or certified by TMDB."
  },
  fr: {
    catalog: "Rechercher dans TMDB", searchBy: "Rechercher par", actor: "Acteur", filmTitleOption: "Titre du film",
    directorOption: "Réalisation", filmTitleQuery: "Saisissez le titre du film", directorQuery: "Saisissez le nom du cinéaste",
    actorQuery: "Saisissez le nom de l’acteur", find: "Rechercher", manual: "+ Ajouter manuellement",
    collectionSuggestions: "Suggestions à partir de ma collection", chooseDirector: "Choisissez un cinéaste pour voir ses films.",
    chooseActor: "Choisissez un acteur pour voir ses films.", noPeople: "Aucun résultat pour ce nom.",
    alreadyInLibrary: "Déjà dans ma collection", catalogDetails: "Détails", catalogWatchlist: "Ajouter à la liste À voir",
    catalogWatchlistSaved: "Film ajouté à la liste À voir.",
    catalogUnavailable: "TMDB est indisponible. Vous pouvez ajouter un film manuellement dans Mes films.",
    catalogDuplicate: "Ce film est déjà dans votre collection.",
    tmdbCredit: "Ce produit utilise l’API de TMDB. TMDB ne soutient ni ne certifie ce produit."
  },
  ru: {
    catalog: "Поиск в TMDB", searchBy: "Поиск по", actor: "Актёр", filmTitleOption: "Название фильма", directorOption: "Режиссёр",
    filmTitleQuery: "Введи название фильма", directorQuery: "Введи имя режиссёра", actorQuery: "Введи имя актёра",
    find: "Найти", manual: "+ Добавить вручную", collectionSuggestions: "Подобрать по моей коллекции",
    chooseDirector: "Выбери режиссёра, чтобы увидеть его фильмы.", chooseActor: "Выбери актёра, чтобы увидеть его фильмы.",
    noPeople: "По этому имени ничего не найдено.", alreadyInLibrary: "Уже в моей коллекции", catalogDetails: "Подробнее",
    catalogWatchlist: "Хочу посмотреть", catalogWatchlistSaved: "Фильм добавлен в «Хочу посмотреть».",
    catalogUnavailable: "TMDB недоступен. Фильм можно добавить вручную в разделе «Мои фильмы».",
    catalogDuplicate: "Этот фильм уже в твоей фильмотеке.",
    tmdbCredit: "Приложение использует API TMDB. TMDB не одобряет и не сертифицирует это приложение."
  }
};

export function initCatalog({ api, t, language, poster, requestError, openFilm, onSaved }) {
  const node = id => document.getElementById(id);
  const form = node("catalog-form");
  const kind = node("catalog-kind");
  const status = node("catalog-status");
  const people = node("catalog-people");
  const films = node("catalog-results");
  const output = node("catalog-output");
  const recommendations = node("recommendation-panel");
  const pending = new Set();
  const changedEntries = new Map();
  let activeRequest;
  let account = new AbortController();
  let result;
  let statusKey = "";

  function button(label, action, className = "") {
    const item = document.createElement("button");
    item.type = "button";
    item.textContent = label;
    if (className) item.className = className;
    item.addEventListener("click", action);
    return item;
  }

  function showStatus(key) {
    statusKey = key;
    status.textContent = key ? t(key) : "";
  }

  function failed(error) {
    if (error.status === 502 || error.status === 503) showStatus("catalogUnavailable");
    else {
      statusKey = "";
      requestError(error, status);
    }
  }

  function updateKind() {
    const label = node("catalog-query-label");
    label.dataset.i18n = { title: "filmTitleQuery", director: "directorQuery", actor: "actorQuery" }[kind.value];
    label.textContent = t(label.dataset.i18n);
    node("catalog-year-label").hidden = kind.value !== "title";
  }

  async function search(path, type) {
    activeRequest?.abort();
    const controller = new AbortController();
    activeRequest = controller;
    result = null;
    render();
    showStatus("loading");
    try {
      const items = await api(path, { signal: controller.signal });
      if (controller.signal.aborted) return;
      result = { type, items, path };
      if (type === "films") showStatus(items.length ? "" : "noFilms");
      else showStatus(items.length ? (type === "director" ? "chooseDirector" : "chooseActor") : "noPeople");
      render();
    } catch (error) {
      if (!controller.signal.aborted) failed(error);
    }
  }

  async function saveToWatchlist(film, action) {
    const signal = account.signal;
    if (pending.has(film.id)) return;
    pending.add(film.id);
    action.disabled = true;
    try {
      const entry = await api("/api/catalog/films/" + film.id + "/save?lang=" + language(), {
        method: "POST", data: { watchlist: true }, signal
      });
      if (signal.aborted) return;
      onSaved(entry);
      showStatus("catalogWatchlistSaved");
    } catch (error) {
      if (signal.aborted) return;
      if (error.status === 409) {
        if (result?.type === "films" && result.items.some(item => item.id === film.id)) {
          await search(result.path, "films");
        }
        if (!signal.aborted) showStatus("catalogDuplicate");
      } else {
        failed(error);
      }
    } finally {
      if (!signal.aborted) {
        pending.delete(film.id);
        render();
      }
    }
  }

  function filmCard(film) {
    const entryId = changedEntries.has(film.id) ? changedEntries.get(film.id) : film.libraryEntryId;
    const displayed = { ...film, libraryEntryId: entryId };
    const card = createMovieCard(displayed, poster);
    const actions = document.createElement("div");
    actions.className = "movie-card-actions";
    actions.append(button(t("catalogDetails"), () => openFilm(displayed, status)));
    if (entryId == null) {
      const save = button(t("catalogWatchlist"), () => saveToWatchlist(displayed, save), "primary");
      save.disabled = pending.has(film.id);
      actions.append(save);
    } else {
      const saved = document.createElement("small");
      saved.className = "movie-card-saved";
      saved.textContent = t("alreadyInLibrary");
      card.append(saved);
    }
    card.append(actions);
    return card;
  }

  function render() {
    films.replaceChildren();
    people.replaceChildren();
    if (statusKey) status.textContent = t(statusKey);
    if (!result) return;

    if (result.type === "films") {
      films.replaceChildren(...result.items.map(filmCard));
      return;
    }

    const credits = result.type === "director" ? "directed-films" : "films";
    people.replaceChildren(...result.items.map(person => button(person.name,
      () => search("/api/catalog/people/" + person.id + "/" + credits + "?lang=" + language(), "films"))));
  }

  form.addEventListener("submit", event => {
    event.preventDefault();
    const query = form.elements.query.value.trim();
    if (!query) return;
    recommendations.open = false;
    output.hidden = false;
    const params = new URLSearchParams({ q: query, lang: language() });
    if (kind.value === "title") {
      if (form.elements.year.value) params.set("year", form.elements.year.value);
      search("/api/catalog/films?" + params, "films");
    } else {
      search("/api/catalog/people?" + params, kind.value);
    }
  });

  kind.addEventListener("change", () => {
    activeRequest?.abort();
    result = null;
    showStatus("");
    updateKind();
    render();
  });
  recommendations.addEventListener("toggle", () => { output.hidden = recommendations.open; });

  return {
    render,
    announceSaved() { showStatus("filmSaved"); },
    updateLibraryEntry(entry) {
      if (entry.tmdbId != null) {
        changedEntries.set(entry.tmdbId, entry.id);
        render();
      }
    },
    removeLibraryEntry(entry) {
      if (entry.tmdbId != null) {
        changedEntries.set(entry.tmdbId, null);
        render();
      }
    },
    reset() {
      activeRequest?.abort();
      account.abort();
      account = new AbortController();
      pending.clear();
      changedEntries.clear();
      form.reset();
      result = null;
      output.hidden = false;
      showStatus("");
      updateKind();
      render();
    }
  };
}
