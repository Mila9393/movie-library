import { createMovieCard } from "./movie-card.js";

export const discoveryWords = {
  en: {
    discover:"What to watch", anchorFilms:"Choose up to ten films saved from TMDB", criteria:"Consider",
    themes:"Shared themes", sameDirector:"Same director", cast:"Cast", includeActors:"Include actors in search",
    favoriteActors:"Favorite actors", performances:"Liked performances", likedPerformance:"Liked this performance",
    fromYear:"From year", toYear:"To year", maxMinutes:"Maximum minutes", resultCount:"Number of suggestions",
    want:"Prefer tags (English, comma-separated)", avoid:"Exclude tags (English, comma-separated)",
    mood:"Mood", gothic:"Prefer gothic films", limitDark:"Skip films with very dark tags",
    moodHelp:"This filter uses catalog tags. Films with incomplete tags can still appear.",
    suggest:"Suggest films", chooseAnchor:"Choose at least one film.", noAnchors:"No saved films from TMDB match.",
    noResults:"No suggestions match these settings.", noCast:"No cast listed.", noFavorites:"No favorite actors yet.",
    notForMe:"Not for me", popMovie:"Too formulaic", alreadyWatched:"Already watched", hideFilm:"Hide without a reason",
    suggestionHidden:"Suggestion hidden.", watchedSaved:"Film marked as watched.",
    openSuggestion:"Open film", removeChoice:"Remove", addChoice:"Add",
    reasonAnchor:"Listed as similar to {value}", reasonTheme:"Shared or requested tag: {value}",
    reasonCast:"Actor in common: {value}", reasonFavoriteActor:"Favorite actor: {value}",
    reasonPerformance:"Actor whose performance you liked: {value}", reasonGenre:"Genre in common",
    reasonDirector:"Same director: {value}", reasonGothic:"The catalog has a gothic tag."
  },
  fr: {
    discover:"Que regarder ?", anchorFilms:"Choisissez jusqu’à dix films enregistrés depuis TMDB", criteria:"Prendre en compte",
    themes:"Thèmes communs", sameDirector:"Même cinéaste", cast:"Distribution", includeActors:"Inclure les acteurs dans la recherche",
    favoriteActors:"Acteurs favoris", performances:"Interprétations appréciées", likedPerformance:"Interprétation appréciée",
    fromYear:"À partir de", toYear:"Jusqu’à", maxMinutes:"Durée maximale en minutes",
    resultCount:"Nombre de suggestions",
    want:"Mots-clés à privilégier (en anglais, séparés par des virgules)",
    avoid:"Mots-clés à exclure (en anglais, séparés par des virgules)",
    mood:"Ambiance", gothic:"Privilégier les films gothiques", limitDark:"Écarter les films aux mots-clés très sombres",
    moodHelp:"Ce filtre utilise les mots-clés du catalogue. Certains films n’ont qu’une description partielle.",
    suggest:"Proposer des films", chooseAnchor:"Choisissez au moins un film.", noAnchors:"Aucun film enregistré depuis TMDB ne correspond.",
    noResults:"Aucune suggestion ne correspond à ces critères.", noCast:"Distribution indisponible.", noFavorites:"Aucun acteur favori.",
    notForMe:"Pas pour moi", popMovie:"Film trop formaté", alreadyWatched:"Déjà vu", hideFilm:"Masquer sans motif",
    suggestionHidden:"Suggestion masquée.", watchedSaved:"Film marqué comme vu.",
    openSuggestion:"Ouvrir la fiche", removeChoice:"Retirer", addChoice:"Ajouter",
    reasonAnchor:"Le catalogue le rapproche de {value}", reasonTheme:"Mot-clé commun ou recherché : {value}",
    reasonCast:"Acteur en commun : {value}", reasonFavoriteActor:"Acteur favori : {value}",
    reasonPerformance:"Acteur dont vous avez apprécié l’interprétation : {value}", reasonGenre:"Genre commun",
    reasonDirector:"Même cinéaste : {value}", reasonGothic:"Le catalogue indique une ambiance gothique."
  },
  ru: {
    discover:"Что посмотреть", anchorFilms:"Выбери до десяти фильмов, сохранённых из TMDB", criteria:"Учитывать при подборе",
    themes:"Общие темы", sameDirector:"Тот же режиссёр", cast:"Актёрский состав", includeActors:"Искать также по актёрам",
    favoriteActors:"Любимые актёры", performances:"Понравившиеся роли", likedPerformance:"Понравилась эта роль",
    fromYear:"С какого года", toYear:"По какой год", maxMinutes:"Длительность до, мин.",
    resultCount:"Сколько фильмов предложить",
    want:"Предпочитать теги (на английском через запятую)", avoid:"Исключать теги (на английском через запятую)",
    mood:"Атмосфера", gothic:"Предпочитать готические фильмы", limitDark:"Пропускать фильмы с очень мрачными тегами",
    moodHelp:"Фильтр опирается на теги каталога. Фильмы с неполным набором тегов могут попасть в подборку.",
    suggest:"Подобрать фильмы", chooseAnchor:"Выбери хотя бы один фильм.", noAnchors:"Подходящих фильмов, сохранённых из TMDB, нет.",
    noResults:"Для этих настроек подходящих фильмов нет.", noCast:"Актёрский состав неизвестен.", noFavorites:"Любимых актёров пока нет.",
    notForMe:"Мне не подходит", popMovie:"Попсовый фильм", alreadyWatched:"Уже смотрела", hideFilm:"Скрыть без причины",
    suggestionHidden:"Рекомендация скрыта.", watchedSaved:"Фильм отмечен как просмотренный.",
    openSuggestion:"Открыть карточку", removeChoice:"Убрать", addChoice:"Добавить",
    reasonAnchor:"В каталоге указан среди фильмов, похожих на «{value}»", reasonTheme:"Общий или выбранный тег: {value}",
    reasonCast:"Общий актёр: {value}", reasonFavoriteActor:"Любимый актёр: {value}",
    reasonPerformance:"Актёр с понравившейся ролью: {value}", reasonGenre:"Общий жанр",
    reasonDirector:"Тот же режиссёр: {value}", reasonGothic:"В каталоге есть готический тег."
  }
};

const node = id => document.getElementById(id);
const MAX_ANCHORS = 10;
const normalizeTitle = title => title?.trim().toLowerCase().replaceAll("ё", "е") ?? "";
const reasonKeys = {
  anchor:"reasonAnchor", theme:"reasonTheme", cast:"reasonCast", favoriteActor:"reasonFavoriteActor",
  performance:"reasonPerformance", genre:"reasonGenre", director:"reasonDirector", gothic:"reasonGothic"
};

function matchesLibraryFilm(film, entry) {
  if (entry.tmdbId != null) return film.id === entry.tmdbId;
  const movie = entry.movie;
  if (movie.releaseYear == null || movie.releaseYear !== film.year) return false;
  const title = normalizeTitle(film.title);
  return title !== "" && [movie.title, movie.titleEn, movie.titleRu, movie.titleFr, movie.originalTitle]
    .some(name => normalizeTitle(name) === title);
}

export function initDiscovery({ api, t, language, titleOf, poster, requestError, openFilm, onSaved }) {
  const section = node("discovery");
  const panel = node("recommendation-panel");
  const form = node("discovery-form");
  const submit = form.querySelector("[type=submit]");
  const anchorQuery = node("anchor-query");
  const anchorStatus = node("anchor-status");
  const castPanel = node("cast-panel");
  const castStatus = node("cast-status");
  const favoritePanel = node("favorite-people");
  const favoriteStatus = node("favorites-status");
  const status = node("discovery-status");
  const chosen = new Map();
  let options = [];
  let picks = [];
  let favorites = [];
  let cast = [];
  let entryId;
  let anchorTimer;
  let anchorRequest;
  let castRequest;
  let recommendations;
  let account = new AbortController();

  function button(label, action) {
    const element = document.createElement("button");
    element.type = "button";
    element.className = "quiet";
    element.textContent = label;
    element.addEventListener("click", action);
    return element;
  }

  function renderAnchors() {
    const label = entry => [titleOf(entry.movie), entry.movie.releaseYear].filter(Boolean).join(" · ");
    node("anchor-chosen").replaceChildren(...Array.from(chosen.values(), entry =>
      button(t("removeChoice") + " · " + label(entry), () => {
        chosen.delete(entry.id);
        renderAnchors();
      })));
    node("anchor-results").replaceChildren(...options.filter(entry => !chosen.has(entry.id)).map(entry => {
      const option = button(t("addChoice") + " · " + label(entry), () => {
        if (chosen.size < MAX_ANCHORS) chosen.set(entry.id, entry);
        renderAnchors();
      });
      option.disabled = chosen.size === MAX_ANCHORS;
      return option;
    }));
  }

  async function loadAnchors() {
    if (section.hidden) return;
    anchorRequest?.abort();
    const controller = new AbortController();
    anchorRequest = controller;
    const params = new URLSearchParams({ q: anchorQuery.value.trim(), tmdbOnly: "true" });
    anchorStatus.textContent = t("loading");
    try {
      const page = await api("/api/library?" + params, { signal: controller.signal });
      if (controller.signal.aborted) return;
      options = page.items;
      anchorStatus.textContent = options.length ? "" : t("noAnchors");
      renderAnchors();
    } catch (error) {
      requestError(error, anchorStatus);
    }
  }

  function renderPicks() {
    node("discovery-results").replaceChildren(...picks.map(({film, reasons}) => {
      const card = createMovieCard(film, poster);
      const explanation = document.createElement("ul");
      for (const reason of reasons) {
        const key = reasonKeys[reason.key];
        if (!key) continue;
        const item = document.createElement("li");
        item.textContent = t(key).replace("{value}", () => reason.value);
        explanation.append(item);
      }
      const show = button(t("openSuggestion"), () => openFilm(film));
      const feedback = document.createElement("details");
      feedback.className = "suggestion-feedback";
      const summary = document.createElement("summary");
      summary.textContent = t("notForMe");
      const choices = document.createElement("div");
      const hiddenPath = "/api/discovery/hidden/" + film.id;
      const actions = [
        ["popMovie", hiddenPath + "?reason=POP_MOVIE", "suggestionHidden"],
        ["alreadyWatched", "/api/catalog/films/" + film.id + "/watched?lang=" + language(), "watchedSaved"],
        ["hideFilm", hiddenPath, "suggestionHidden"]
      ];
      const buttons = actions.map(([label, path, success]) => button(t(label), async () => {
        const signal = account.signal;
        buttons.forEach(choice => { choice.disabled = true; });
        try {
          const savedEntry = await api(path, { method: "PUT", signal });
          if (signal.aborted) return;
          if (label === "alreadyWatched") onSaved(savedEntry);
          picks = picks.filter(pick => pick.film.id !== film.id);
          status.textContent = picks.length ? t(success) : t(success) + " " + t("noResults");
          renderPicks();
        } catch (error) {
          requestError(error, status);
          buttons.forEach(choice => { choice.disabled = false; });
        }
      }));
      choices.append(...buttons);
      feedback.append(summary, choices);
      card.append(explanation, show, feedback);
      return card;
    }));
  }

  function renderFavorites() {
    node("favorite-results").replaceChildren(...favorites.map(person => {
      const remove = button(t("removeChoice") + " · " + person.name, async () => {
        const signal = account.signal;
        remove.disabled = true;
        try {
          await api("/api/actors/favorites/" + person.id, { method: "DELETE", signal });
          if (!signal.aborted) await loadFavorites();
        } catch (error) {
          requestError(error, favoriteStatus);
          remove.disabled = false;
        }
      });
      return remove;
    }));
  }

  async function loadFavorites() {
    const signal = account.signal;
    favoriteStatus.textContent = t("loading");
    try {
      const people = await api("/api/actors/favorites", { signal });
      if (signal.aborted) return;
      favorites = people;
      favoriteStatus.textContent = favorites.length ? "" : t("noFavorites");
      renderFavorites();
    } catch (error) {
      requestError(error, favoriteStatus);
    }
  }

  function renderCast() {
    node("cast-results").replaceChildren(...cast.map(person => {
      const row = document.createElement("div");
      const name = document.createElement("strong");
      row.className = "actor-row";
      name.textContent = person.name;
      row.append(name);
      const inputs = {};
      for (const [field, key] of [["favorite", "favorite"], ["likedPerformance", "likedPerformance"]]) {
        const label = document.createElement("label");
        const input = document.createElement("input");
        input.type = "checkbox";
        input.checked = person[field];
        inputs[field] = input;
        label.append(input, document.createTextNode(t(key)));
        row.append(label);
      }
      row.addEventListener("change", async () => {
        const signal = castRequest.signal;
        const data = Object.fromEntries(Object.entries(inputs).map(([field, input]) => [field, input.checked]));
        Object.values(inputs).forEach(input => { input.disabled = true; });
        castStatus.textContent = "";
        try {
          await api("/api/library/" + entryId + "/cast/" + person.id, { method: "PUT", data, signal });
          if (!signal.aborted) Object.assign(person, data);
        } catch (error) {
          requestError(error, castStatus);
        } finally {
          Object.entries(inputs).forEach(([field, input]) => { input.checked = person[field]; input.disabled = false; });
        }
      });
      return row;
    }));
  }

  async function loadCast() {
    if (!entryId) return;
    castRequest?.abort();
    const controller = new AbortController();
    castRequest = controller;
    castStatus.textContent = t("loading");
    try {
      const people = await api("/api/library/" + entryId + "/cast", { signal: controller.signal });
      if (controller.signal.aborted) return;
      cast = people;
      castStatus.textContent = cast.length ? "" : t("noCast");
      renderCast();
    } catch (error) {
      requestError(error, castStatus);
    }
  }

  form.addEventListener("submit", async event => {
    event.preventDefault();
    if (!chosen.size) {
      status.textContent = t("chooseAnchor");
      anchorQuery.focus();
      return;
    }
    const controller = new AbortController();
    const request = { controller, savedDuringRequest: [] };
    recommendations?.controller.abort();
    recommendations = request;
    const data = { entries: Array.from(chosen.keys()) };
    for (const input of form.querySelectorAll("input[name]")) {
      data[input.name] = input.type === "checkbox" ? input.checked :
        input.type === "number" ? input.valueAsNumber || null : input.value.trim() || null;
    }
    submit.disabled = true;
    status.textContent = t("loading");
    try {
      const films = await api("/api/discovery/recommendations?lang=" + language(), {
        method: "POST", data, signal: controller.signal
      });
      if (controller.signal.aborted) return;
      picks = films.filter(pick => !request.savedDuringRequest.some(entry => matchesLibraryFilm(pick.film, entry)));
      status.textContent = picks.length ? "" : t("noResults");
      renderPicks();
    } catch (error) {
      if (error.status === 502 || error.status === 503) status.textContent = t("catalogUnavailable");
      else requestError(error, status);
    } finally {
      if (recommendations === request) {
        recommendations = null;
        submit.disabled = false;
      }
    }
  });
  anchorQuery.addEventListener("input", () => {
    clearTimeout(anchorTimer);
    anchorTimer = setTimeout(loadAnchors, 200);
  });
  castPanel.addEventListener("toggle", () => { if (castPanel.open && !castPanel.hidden) loadCast(); });
  favoritePanel.addEventListener("toggle", () => { if (favoritePanel.open && !section.hidden) loadFavorites(); });
  panel.addEventListener("toggle", () => {
    if (!panel.open || section.hidden) return;
    loadAnchors();
    if (favoritePanel.open) loadFavorites();
  });

  function showCast(entry) {
    castRequest?.abort();
    entryId = entry?.tmdbId ? entry.id : null;
    cast = [];
    castPanel.open = false;
    castPanel.hidden = !entryId;
    castStatus.textContent = "";
    renderCast();
  }

  function updateLibraryEntry(entry) {
    if (!entry) return;
    recommendations?.savedDuringRequest.push(entry);
    const remaining = picks.filter(pick => !matchesLibraryFilm(pick.film, entry));
    if (remaining.length === picks.length) return;
    picks = remaining;
    if (!recommendations && !picks.length) status.textContent = t("noResults");
    renderPicks();
  }

  return {
    show() {
      section.hidden = false;
      if (panel.open) {
        loadAnchors();
        if (favoritePanel.open) loadFavorites();
      }
    },
    close() {
      section.hidden = true;
    },
    reset() {
      this.close();
      account.abort();
      account = new AbortController();
      anchorRequest?.abort();
      recommendations?.controller.abort();
      recommendations = null;
      clearTimeout(anchorTimer);
      submit.disabled = false;
      form.reset();
      panel.open = false;
      favoritePanel.open = false;
      chosen.clear();
      options = [];
      picks = [];
      favorites = [];
      for (const element of [anchorStatus, status, favoriteStatus]) element.textContent = "";
      renderAnchors();
      renderPicks();
      renderFavorites();
      showCast(null);
    },
    render() {
      renderAnchors();
      renderPicks();
      renderFavorites();
      renderCast();
    },
    showCast,
    updateLibraryEntry
  };
}
