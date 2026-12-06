import { discoveryWords, initDiscovery } from "./assets/discovery.js";
import { genreLabel, genreOptions, genreValue } from "./assets/genres.js";

const words = {
  en: {
    brand:"Movie Library", login:"Sign in", register:"Create account", logout:"Sign out", name:"Name", email:"Email",
    allGenres:"All genres",
    compactPosters:"Compact posters",
    contactAuthor:"Contact the author", contactSubject:"Movie Library — feedback",
    password:"Password", myFilms:"My films", collectionSearchLabel:"Search my personal collection", add:"+ Add film",
    searchLabel:"Search my films", searchHint:"Title or director", all:"All", watched:"Watched", favorite:"Favorites",
    watchlist:"Watchlist", mainGenre:"Main genre", year:"Year", minRating:"Minimum rating", any:"Any", sort:"Sort",
    recent:"Recently added", alphabetical:"Title A–Z", more:"Show more", title:"Title", titleEn:"English title",
    titleRu:"Russian title", originalTitle:"Original title", director:"Director", genres:"Genres", poster:"Poster link",
    description:"Description", rating:"My rating", liked:"What I liked", disliked:"What I disliked",
    filmGenres:"Film genres", otherGenres:"Other genres", unsetGenre:"Not selected",
    posterPersonal:"My poster link", note:"My note", moreRatings:"Additional ratings", story:"Story", atmosphere:"Atmosphere",
    visualStyle:"Visual style", music:"Music", save:"Save", cancel:"Cancel", remove:"Remove from my library", close:"Close",
    noRating:"Unrated", noPoster:"No poster", noFilms:"No films match.", empty:"Your library is empty. Add your first film.",
    invalidLogin:"Invalid email or password.", duplicateEmail:"This email is already registered.", sessionEnded:"Please sign in again.",
    invalidFields:"Check the values you entered.", failed:"The request could not be completed. Try again.",
    loading:"Loading…", removePrompt:"Remove this film and your personal notes and ratings from your library?",
    addTitle:"Add film", filmSaved:"Film added to My films.", shortPassword:"Use at least 12 characters and at most 72 UTF-8 bytes."
  },
  fr: {
    brand:"Ma cinémathèque", login:"Se connecter", register:"Créer un compte", logout:"Se déconnecter", name:"Nom", email:"Adresse e-mail",
    allGenres:"Tous les genres",
    compactPosters:"Affiches compactes",
    contactAuthor:"Contacter l’autrice", contactSubject:"Ma cinémathèque — retour",
    password:"Mot de passe", myFilms:"Mes films", collectionSearchLabel:"Rechercher dans ma collection personnelle", add:"+ Ajouter un film",
    searchLabel:"Chercher dans mes films", searchHint:"Titre ou réalisation", all:"Tous", watched:"Vus", favorite:"Favoris",
    watchlist:"À voir", mainGenre:"Genre principal", year:"Année", minRating:"Note minimale", any:"Toutes", sort:"Trier",
    recent:"Ajout récent", alphabetical:"Titre A–Z", more:"Afficher plus", title:"Titre", titleEn:"Titre anglais",
    titleRu:"Titre russe", originalTitle:"Titre original", director:"Réalisation", genres:"Genres", poster:"Lien de l’affiche",
    description:"Résumé", rating:"Ma note", liked:"Ce que j’ai aimé", disliked:"Ce que je n’ai pas aimé",
    filmGenres:"Genres du film", otherGenres:"Autres genres", unsetGenre:"Non sélectionné",
    posterPersonal:"Lien de mon affiche", note:"Ma note personnelle", moreRatings:"Notes par critère", story:"Intrigue", atmosphere:"Ambiance",
    visualStyle:"Style visuel", music:"Musique", save:"Enregistrer", cancel:"Annuler", remove:"Retirer de ma collection", close:"Fermer",
    noRating:"Sans note", noPoster:"Pas d’affiche", noFilms:"Aucun film trouvé.", empty:"Votre collection est vide. Ajoutez votre premier film.",
    invalidLogin:"Adresse e-mail ou mot de passe incorrect.", duplicateEmail:"Cette adresse e-mail est déjà inscrite.", sessionEnded:"Reconnectez-vous.",
    invalidFields:"Vérifiez les valeurs saisies.", failed:"La demande a échoué. Réessayez.",
    loading:"Chargement…", removePrompt:"Retirer ce film ainsi que vos notes et évaluations de votre collection ?",
    addTitle:"Ajouter un film", filmSaved:"Film ajouté à Mes films.", shortPassword:"Utilisez au moins 12 caractères et au maximum 72 octets en UTF-8."
  },
  ru: {
    brand:"Фильмотека", login:"Войти", register:"Создать аккаунт", logout:"Выйти", name:"Имя", email:"Электронная почта",
    allGenres:"Все жанры",
    compactPosters:"Компактные постеры",
    contactAuthor:"Связаться с автором", contactSubject:"Фильмотека — обратная связь",
    password:"Пароль", myFilms:"Мои фильмы", collectionSearchLabel:"Поиск в моей личной коллекции", add:"+ Добавить фильм",
    searchLabel:"Поиск в моей фильмотеке", searchHint:"Название или режиссёр", all:"Все", watched:"Просмотрено", favorite:"Избранное",
    watchlist:"Хочу посмотреть", mainGenre:"Основной жанр", year:"Год", minRating:"Минимальная оценка", any:"Любая", sort:"Сортировка",
    recent:"Недавно добавленные", alphabetical:"По названию", more:"Показать ещё", title:"Название", titleEn:"Английское название",
    titleRu:"Русское название", originalTitle:"Оригинальное название", director:"Режиссёр", genres:"Жанры", poster:"Ссылка на постер",
    description:"Описание", rating:"Моя оценка", liked:"Что понравилось", disliked:"Что не понравилось",
    filmGenres:"Жанры фильма", otherGenres:"Другие жанры", unsetGenre:"Не выбран",
    posterPersonal:"Ссылка на мой постер", note:"Моя заметка", moreRatings:"Дополнительные оценки", story:"Сюжет", atmosphere:"Атмосфера",
    visualStyle:"Визуальный стиль", music:"Музыка", save:"Сохранить", cancel:"Отмена", remove:"Удалить из моей фильмотеки", close:"Закрыть",
    noRating:"Без оценки", noPoster:"Нет постера", noFilms:"Подходящих фильмов нет.", empty:"Твоя фильмотека пуста. Добавь первый фильм.",
    invalidLogin:"Неверная почта или пароль.", duplicateEmail:"Эта почта уже зарегистрирована.", sessionEnded:"Войди снова, чтобы продолжить.",
    invalidFields:"Проверь введённые значения.", failed:"Не удалось выполнить запрос. Попробуй ещё раз.",
    loading:"Загрузка…", removePrompt:"Удалить фильм, свои оценки и заметку из фильмотеки?",
    addTitle:"Добавить фильм", filmSaved:"Фильм добавлен в «Мои фильмы».", shortPassword:"Пароль должен содержать от 12 символов и занимать не более 72 байт в UTF-8."
  }
};

const catalogWords = {
  "en": {
    "catalog": "Search TMDB",
    "searchBy": "Search by",
    "actor": "Actor",
    "findFilm": "Enter a title or a name",
    "find": "Find",
    "manual": "Enter manually",
    "catalogUnavailable": "TMDB is unavailable. You can enter the film manually.",
    "catalogDuplicate": "This film is already in your library.",
    "tmdbCredit": "This product uses the TMDB API but is not endorsed or certified by TMDB."
  },
  "fr": {
    "catalog": "Rechercher dans TMDB",
    "searchBy": "Rechercher par",
    "actor": "Acteur",
    "findFilm": "Saisissez un titre ou un nom",
    "find": "Rechercher",
    "manual": "Saisir manuellement",
    "catalogUnavailable": "TMDB est indisponible. Vous pouvez saisir le film manuellement.",
    "catalogDuplicate": "Ce film est déjà dans votre collection.",
    "tmdbCredit": "Ce produit utilise l’API de TMDB. TMDB ne soutient ni ne certifie ce produit."
  },
  "ru": {
    "catalog": "Поиск в TMDB",
    "searchBy": "Поиск по",
    "actor": "Актёр",
    "findFilm": "Введи название или имя",
    "find": "Найти",
    "manual": "Добавить вручную",
    "catalogUnavailable": "TMDB недоступен. Фильм можно добавить вручную.",
    "catalogDuplicate": "Этот фильм уже в твоей фильмотеке.",
    "tmdbCredit": "Приложение использует API TMDB. TMDB не одобряет и не сертифицирует это приложение."
  }
};
for (const code of Object.keys(words)) Object.assign(words[code], catalogWords[code], discoveryWords[code]);

const $ = id => document.getElementById(id);
const authForm = $("auth-form");
const filmForm = $("film-form");
const filmDialog = $("film-dialog");
const contactAuthor = $("contact-author");
const contactMailto = contactAuthor.getAttribute("href");
const compactPosters = $("compact-posters");
const compactPostersKey = "movie-library-compact-posters";
const movieFields = ["title", "titleEn", "titleRu", "originalTitle", "releaseYear", "director", "genres", "description", "posterUrl"];
const scoreFields = ["rating", "story", "atmosphere", "visualStyle", "music"];
const flagFields = ["watched", "favorite", "watchlist"];
const textFields = ["mainGenre", "liked", "disliked", "note", "posterOverride"];
const libraryFilters = { q: "search", genre: "genre-filter", year: "year-filter", minRating: "rating-filter" };
const savedLanguage = localStorage.getItem("movie-library-language");
let language = Object.hasOwn(words, savedLanguage) ? savedLanguage : "en";
let token = "";
let profile = null;
let registerMode = false;
let currentTab = "all";
let editing = null;
let catalogSelection = null;
let catalogRequest = null;
let entries = [];
let lastPage = 0;
let reading = null;
let genreRequest;
let savedMainGenres = [];
let searchTimer;

const t = key => words[language][key];
const number = value => new Intl.NumberFormat(language, { maximumFractionDigits: 1 }).format(value);
const discovery = initDiscovery({
  api, t, language: () => language, titleOf, poster, requestError,
  openFilm: film => {
    openEditor(null);
    selectCatalogFilm(film, true);
  }
});

function applyLanguage() {
  document.documentElement.lang = language;
  document.title = t("brand");
  document.querySelectorAll("[data-i18n]").forEach(node => { node.textContent = t(node.dataset.i18n); });
  contactAuthor.href = contactMailto + "?subject=" + encodeURIComponent(t("contactSubject"));
  document.querySelectorAll("[data-placeholder]").forEach(node => { node.placeholder = t(node.dataset.placeholder); });
  document.querySelectorAll("[data-lang]").forEach(button => button.setAttribute("aria-pressed", button.dataset.lang === language));
  renderGenreFilter();
  $("close-dialog").setAttribute("aria-label", t("close"));
  for (const select of filmForm.querySelectorAll("[data-score]")) {
    const value = select.value;
    select.replaceChildren(new Option(t("noRating"), ""));
    for (let score = 1; score <= 10; score++) {
      select.add(new Option(number(score / 2) + " ★", score));
    }
    select.value = value;
  }
  setAuthMode(registerMode);
  if (filmDialog.open) {
    showFilmDetails();
    renderMainGenre();
  }
  if (profile) renderEntries();
  discovery.render();
}

function setAuthMode(register) {
  registerMode = register;
  $("name-row").hidden = !register;
  authForm.elements.name.required = register;
  authForm.elements.password.minLength = register ? 12 : 1;
  authForm.elements.password.autocomplete = register ? "new-password" : "current-password";
  $("login-mode").setAttribute("aria-pressed", !register);
  $("register-mode").setAttribute("aria-pressed", register);
  $("auth-title").textContent = $("auth-submit").textContent = t(register ? "register" : "login");
}

async function api(path, { method = "GET", data, signal } = {}) {
  const headers = {};
  if (token) headers.Authorization = "Bearer " + token;
  if (data !== undefined) headers["Content-Type"] = "application/json";
  const response = await fetch(path, { method, headers, body: JSON.stringify(data), signal });
  if (!response.ok) {
    const error = new Error("Request failed");
    error.status = response.status;
    throw error;
  }
  return response.status === 204 ? null : response.json();
}

function message(error, login = false) {
  if (error.status === 401) return t(login ? "invalidLogin" : "sessionEnded");
  if (error.status === 409 && login) return t("duplicateEmail");
  if (error.status === 400) return t("invalidFields");
  return t("failed");
}

function signOut(status = "") {
  reading?.abort();
  genreRequest?.abort();
  if (filmDialog.open) filmDialog.close();
  token = "";
  profile = null;
  entries = [];
  savedMainGenres = [];
  $("genre-filter").value = "";
  renderGenreFilter();
  discovery.reset();
  $("films").replaceChildren();
  $("library").hidden = true;
  $("section-nav").hidden = true;
  $("account-nav").hidden = true;
  $("auth").hidden = false;
  $("auth-status").textContent = status;
}

function requestError(error, element) {
  if (error.name === "AbortError") return;
  if (error.status === 401) return signOut(t("sessionEnded"));
  element.textContent = message(error);
}

authForm.addEventListener("submit", async event => {
  event.preventDefault();
  const values = Object.fromEntries(new FormData(authForm));
  const login = { email: values.email.trim(), password: values.password };
  $("auth-status").textContent = "";
  if (registerMode && new TextEncoder().encode(login.password).length > 72) {
    $("auth-status").textContent = t("shortPassword");
    return;
  }
  $("auth-submit").disabled = true;
  try {
    if (registerMode) {
      await api("/auth/register", {method:"POST", data:{...login, name:values.name.trim()}});
      setAuthMode(false);
    }
    token = (await api("/auth/login", {method:"POST", data:login})).token;
    profile = await api("/api/user/profile");
    authForm.reset();
    $("account-name").textContent = profile.name;
    $("section-nav").hidden = false;
    $("account-nav").hidden = false;
    $("auth").hidden = true;
    await showLibrary();
  } catch (error) {
    token = "";
    $("auth-status").textContent = message(error, true);
  } finally {
    $("auth-submit").disabled = false;
  }
});

function titleOf(movie) {
  if (movie.originalLanguage === "ru") return movie.titleRu || movie.originalTitle || movie.title;
  const translated = { en: movie.titleEn, ru: movie.titleRu, fr: movie.titleFr };
  return translated[language] || movie.titleEn || movie.title || movie.originalTitle;
}

function poster(entry) {
  const wrapper = document.createElement("div");
  wrapper.className = "poster";
  wrapper.textContent = t("noPoster");
  const source = entry.impressions.posterOverride || entry.movie.posterUrl;
  if (source) {
    const image = new Image();
    image.alt = "";
    image.loading = "lazy";
    image.referrerPolicy = "no-referrer";
    image.addEventListener("error", () => { wrapper.textContent = t("noPoster"); }, { once: true });
    image.src = source;
    wrapper.replaceChildren(image);
  }
  return wrapper;
}

function filmCard(entry) {
  const card = document.createElement("button");
  card.type = "button";
  card.className = "film";
  const title = document.createElement("strong");
  title.textContent = titleOf(entry.movie);
  const meta = document.createElement("small");
  const badges = flagFields.filter(flag => entry.impressions[flag]).map(flag => t(flag));
  if (entry.impressions.rating != null) badges.push(number(entry.impressions.rating / 2) + " ★");
  meta.textContent = [entry.movie.releaseYear, genreLabel(entry.impressions.mainGenre, language), ...badges]
    .filter(Boolean).join(" · ");
  card.append(poster(entry), title, meta);
  card.addEventListener("click", () => editFilm(entry.id));
  return card;
}

function renderEntries() {
  $("films").replaceChildren(...entries.map(filmCard));
  if (!entries.length) {
    const hasFilters = currentTab !== "all" || Object.values(libraryFilters).some(id => $(id).value);
    $("library-status").textContent = t(hasFilters ? "noFilms" : "empty");
  }
}

function updatePosterSize() {
  $("films").classList.toggle("compact-posters", compactPosters.checked);
}

function renderGenreFilter() {
  const select = $("genre-filter");
  const selected = select.value;
  const builtIn = genreOptions("", "", language).other;
  const options = new Map(builtIn.map(option => [option.value, option]));
  for (const name of [...savedMainGenres, selected]) {
    const value = genreValue(name);
    if (value && !options.has(value.toLowerCase())) {
      options.set(value.toLowerCase(), { value, label: genreLabel(name, language) });
    }
  }
  const collator = new Intl.Collator(language);
  const sorted = [...options.values()].sort((left, right) => collator.compare(left.label, right.label));
  select.replaceChildren(new Option(t("allGenres"), ""), ...sorted.map(item => new Option(item.label, item.value)));
  select.value = options.get(selected.toLowerCase())?.value ?? "";
}

async function loadMainGenres() {
  genreRequest?.abort();
  const controller = new AbortController();
  genreRequest = controller;
  try {
    const genres = await api("/api/library/genres", { signal: controller.signal });
    if (controller.signal.aborted) return;
    savedMainGenres = genres;
    renderGenreFilter();
  } catch (error) {
    if (!controller.signal.aborted) requestError(error, $("library-status"));
  }
}

async function loadLibrary(nextPage = 0) {
  reading?.abort();
  const controller = new AbortController();
  reading = controller;
  const query = new URLSearchParams({ tab: currentTab, page: nextPage, sort: $("sort").value,
    actors: $("actor-filter").checked });
  for (const [param, id] of Object.entries(libraryFilters)) {
    if ($(id).value.trim()) query.set(param, $(id).value.trim());
  }
  $("library-status").textContent = t("loading");
  try {
    const page = await api("/api/library?" + query, { signal: controller.signal });
    entries = nextPage ? [...entries, ...page.items] : page.items;
    lastPage = nextPage;
    $("library-status").textContent = "";
    $("more").hidden = !page.hasNext;
    renderEntries();
  } catch (error) {
    requestError(error, $("library-status"));
  }
}

function showFilmDetails() {
  const target = $("movie-details");
  const displayed = editing || catalogSelection;
  $("dialog-title").textContent = displayed ? titleOf(displayed.movie) : t("addTitle");
  if (!displayed) {
    target.replaceChildren();
    return;
  }
  const details = document.createElement("div");
  for (const text of [
    displayed.movie.originalTitle !== titleOf(displayed.movie) ? displayed.movie.originalTitle : "",
    [displayed.movie.releaseYear, displayed.movie.director, displayed.movie.genres].filter(Boolean).join(" · "),
    displayed.movie[{ en: "descriptionEn", fr: "descriptionFr", ru: "descriptionRu" }[
      displayed.movie.originalLanguage === "ru" ? "ru" : language]]
      || displayed.movie.descriptionEn || displayed.movie.description
  ].filter(Boolean)) {
    const paragraph = document.createElement("p");
    paragraph.textContent = text;
    details.append(paragraph);
  }
  target.replaceChildren(poster(displayed), details);
}

function renderMainGenre(selected = filmForm.elements.mainGenre.value) {
  const source = (editing || catalogSelection)?.movie.genres ?? filmForm.elements.genres.value;
  const choices = genreOptions(source, selected, language);
  const select = filmForm.elements.mainGenre;
  select.replaceChildren(new Option(t("unsetGenre"), ""));
  for (const [label, items] of [["filmGenres", choices.suggested], ["otherGenres", choices.other]]) {
    if (!items.length) continue;
    const group = document.createElement("optgroup");
    group.label = t(label);
    group.append(...items.map(item => new Option(item.label, item.value)));
    select.append(group);
  }
  select.value = choices.selected;
}

function openEditor(entry) {
  editing = entry;
  catalogSelection = null;
  catalogRequest?.abort();
  $("catalog").hidden = Boolean(entry);
  $("catalog-form").reset();
  $("catalog-year-label").hidden = false;
  $("catalog-results").replaceChildren();
  $("catalog-status").textContent = "";
  filmForm.hidden = !entry;
  filmForm.reset();
  filmForm.querySelector("details").open = false;
  $("manual-fields").hidden = Boolean(entry);
  for (const name of movieFields) filmForm.elements[name].disabled = Boolean(entry);
  $("movie-details").hidden = !entry;
  $("remove-film").hidden = !entry;
  $("film-status").textContent = "";
  if (entry) {
    for (const field of flagFields) filmForm.elements[field].checked = entry.impressions[field];
    for (const field of [...scoreFields, ...textFields]) filmForm.elements[field].value = entry.impressions[field] ?? "";
  }
  renderMainGenre(entry?.impressions.mainGenre ?? "");
  discovery.showCast(entry);
  showFilmDetails();
  filmDialog.showModal();
}

async function editFilm(id) {
  try {
    openEditor(await api("/api/library/" + id));
  } catch (error) {
    requestError(error, $("library-status"));
  }
}

filmForm.addEventListener("submit", async event => {
  event.preventDefault();
  const values = filmForm.elements;
  const text = name => values[name].value.trim() || null;
  const numeric = name => values[name].value === "" ? null : Number(values[name].value);
  const impressions = {};
  for (const name of flagFields) impressions[name] = values[name].checked;
  for (const name of scoreFields) impressions[name] = numeric(name);
  for (const name of textFields) impressions[name] = text(name);
  const savedGenre = editing?.impressions.mainGenre;
  if (savedGenre && genreValue(savedGenre) === impressions.mainGenre) impressions.mainGenre = savedGenre;
  const submit = filmForm.querySelector("[type=submit]");
  submit.disabled = true;
  try {
    const newFilm = !editing;
    let savedEntry;
    if (editing) {
      savedEntry = await api("/api/library/" + editing.id, { method: "PUT", data: impressions });
    } else if (catalogSelection) {
      savedEntry = await api("/api/catalog/films/" + catalogSelection.id + "/save?lang=" + language,
        { method: "POST", data: impressions });
    } else {
      const movie = Object.fromEntries(movieFields.map(name => [name, name === "releaseYear" ? numeric(name) : text(name)]));
      savedEntry = await api("/api/library", { method: "POST", data: { movie, impressions } });
    }
    discovery.updateLibraryEntry(savedEntry);
    filmDialog.close();
    if (newFilm && savedEntry) {
      clearTimeout(searchTimer);
      selectTab("all");
      for (const id of Object.values(libraryFilters)) $(id).value = "";
      $("sort").value = "recent";
      await showLibrary();
      if (entries.some(entry => entry.id === savedEntry.id)) $("library-status").textContent = t("filmSaved");
      return;
    }
    await Promise.all([loadLibrary(), loadMainGenres()]);
  } catch (error) {
    if (error.status === 409) $("film-status").textContent = t("catalogDuplicate");
    else if (error.status === 502 || error.status === 503) $("film-status").textContent = t("catalogUnavailable");
    else requestError(error, $("film-status"));
  } finally {
    submit.disabled = false;
  }
});

$("remove-film").addEventListener("click", async () => {
  if (!editing || !confirm(t("removePrompt"))) return;
  try {
    await api("/api/library/" + editing.id, { method: "DELETE" });
    filmDialog.close();
    await Promise.all([loadLibrary(), loadMainGenres()]);
  } catch (error) {
    requestError(error, $("film-status"));
  }
});

function selectTab(tab) {
  currentTab = tab;
  document.querySelectorAll("[data-tab]").forEach(button => button.setAttribute("aria-pressed", button.dataset.tab === tab));
}

function showLibrary() {
  discovery.close();
  $("library").hidden = false;
  $("show-library").setAttribute("aria-current", "page");
  $("show-discovery").removeAttribute("aria-current");
  return Promise.all([loadLibrary(), loadMainGenres()]);
}

document.querySelectorAll("[data-lang]").forEach(button => button.addEventListener("click", () => {
  language = button.dataset.lang;
  localStorage.setItem("movie-library-language", language);
  applyLanguage();
}));
document.querySelectorAll("[data-tab]").forEach(button => button.addEventListener("click", () => {
  selectTab(button.dataset.tab);
  loadLibrary();
}));
["search", "year-filter"].forEach(id => $(id).addEventListener("input", () => {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => { if (profile) loadLibrary(); }, 230);
}));
["genre-filter", "rating-filter", "sort", "actor-filter"].forEach(id => $(id).addEventListener("change", () => {
  clearTimeout(searchTimer);
  loadLibrary();
}));
compactPosters.addEventListener("change", () => {
  updatePosterSize();
  localStorage.setItem(compactPostersKey, String(compactPosters.checked));
});
$("show-library").addEventListener("click", showLibrary);
$("show-discovery").addEventListener("click", () => {
  $("library").hidden = true;
  $("show-library").removeAttribute("aria-current");
  $("show-discovery").setAttribute("aria-current", "page");
  discovery.show();
});
$("more").addEventListener("click", () => loadLibrary(lastPage + 1));
$("add-film").addEventListener("click", () => openEditor(null));
$("sign-out").addEventListener("click", () => signOut());
$("login-mode").addEventListener("click", () => { $("auth-status").textContent = ""; setAuthMode(false); });
$("register-mode").addEventListener("click", () => { $("auth-status").textContent = ""; setAuthMode(true); });
["close-dialog", "cancel-film"].forEach(id => $(id).addEventListener("click", () => filmDialog.close()));

function catalogQuery(path, render) {
  catalogRequest?.abort();
  const controller = new AbortController();
  catalogRequest = controller;
  $("catalog-results").replaceChildren();
  $("catalog-status").textContent = t("loading");
  return api(path, { signal: controller.signal }).then(result => {
    $("catalog-status").textContent = "";
    render(result);
  }).catch(error => {
    if (error.name === "AbortError") return;
    if (error.status === 502 || error.status === 503) {
      $("catalog-status").textContent = t("catalogUnavailable");
    } else {
      requestError(error, $("catalog-status"));
    }
  });
}

function resultButtons(items, label, onSelect) {
  if (!items.length) $("catalog-status").textContent = t("noFilms");
  for (const item of items) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label(item);
    button.addEventListener("click", () => onSelect(item));
    $("catalog-results").append(button);
  }
}

function selectCatalogFilm(film, watchlist = false) {
  catalogQuery("/api/catalog/films/" + film.id + "?lang=" + language, movie => {
    catalogSelection = { id: film.id, movie, impressions: {} };
    $("manual-fields").hidden = true;
    for (const name of movieFields) filmForm.elements[name].disabled = true;
    $("movie-details").hidden = false;
    filmForm.hidden = false;
    if (watchlist) filmForm.elements.watchlist.checked = true;
    renderMainGenre("");
    showFilmDetails();
  });
}

function showCatalogFilms(films) {
  resultButtons(films, film => [film.title, film.year].filter(Boolean).join(" · "), film => selectCatalogFilm(film));
}

$("catalog-form").addEventListener("submit", event => {
  event.preventDefault();
  const form = event.target.elements;
  const query = form.query.value.trim();
  if (!query) return;
  const params = new URLSearchParams({ q: query, lang: language });
  if ($("catalog-kind").value === "actor") {
    catalogQuery("/api/catalog/people?" + params, people => {
      resultButtons(people, person => person.name, person => {
        catalogQuery("/api/catalog/people/" + person.id + "/films?lang=" + language, showCatalogFilms);
      });
    });
  } else {
    if (form.year.value) params.set("year", form.year.value);
    catalogQuery("/api/catalog/films?" + params, showCatalogFilms);
  }
});
$("catalog-kind").addEventListener("change", () => {
  $("catalog-year-label").hidden = $("catalog-kind").value === "actor";
});
$("manual-film").addEventListener("click", () => {
  catalogSelection = null;
  catalogRequest?.abort();
  $("catalog-status").textContent = "";
  $("catalog-results").replaceChildren();
  $("manual-fields").hidden = false;
  for (const name of movieFields) filmForm.elements[name].disabled = false;
  $("movie-details").hidden = true;
  filmForm.hidden = false;
  renderMainGenre();
  showFilmDetails();
  filmForm.elements.title.focus();
});
filmForm.elements.genres.addEventListener("change", () => renderMainGenre());
filmDialog.addEventListener("close", () => {
  catalogRequest?.abort();
  discovery.showCast(null);
});

compactPosters.checked = localStorage.getItem(compactPostersKey) === "true";
updatePosterSize();
selectTab("all");
applyLanguage();
