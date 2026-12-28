import { createSession } from "./assets/session.js";
import { accountWords, initAccountUi, takeAccountLink } from "./assets/account.js";
import { catalogWords, initCatalog } from "./assets/catalog.js";
import { discoveryWords, initDiscovery } from "./assets/discovery.js";
import { genreLabel, genreOptions, genreValue } from "./assets/genres.js";
import { initListCopy, listWords } from "./assets/list-copy.js";
import { initLibraryPages } from "./assets/library-pages.js";
import { initMovieDetailsEditor } from "./assets/movie-details-editor.js";

const words = {
  en: {
    remember:"Remember me on this device for 30 days", retrySession:"Retry sign-in",
    restoreFailed:"Could not restore your session. Check the connection and try again.",
    logoutFailed:"Still signed in. Check the connection and click Sign out again.",
    brand:"Movie Library", login:"Sign in", register:"Create account", logout:"Sign out", name:"Name", email:"Email",
    allGenres:"All genres",
    compactPosters:"Compact posters", allPosters:"Show all posters",
    collectionCount:{ one:"{count} film in your library", other:"{count} films in your library" },
    matchingCount:"Found {matches} of {total} films",
    editMovieDetails:"Edit film details", restoreCatalogDetails:"Restore catalog details", movieDetailsSaved:"Film details updated.",
    contactAuthor:"Contact the author", contactSubject:"Movie Library — feedback",
    password:"Password", myFilms:"My films", collectionSearchLabel:"Search my personal collection",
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
    remember:"Rester connecté sur cet appareil pendant 30 jours", retrySession:"Réessayer la connexion",
    restoreFailed:"Impossible de rétablir la session. Vérifiez la connexion et réessayez.",
    logoutFailed:"La session est toujours active. Vérifiez la connexion et cliquez à nouveau sur Se déconnecter.",
    brand:"Ma cinémathèque", login:"Se connecter", register:"Créer un compte", logout:"Se déconnecter", name:"Nom", email:"Adresse e-mail",
    allGenres:"Tous les genres",
    compactPosters:"Affiches compactes", allPosters:"Afficher toutes les affiches",
    collectionCount:{ one:"{count} film dans la collection", other:"{count} films dans la collection" },
    matchingCount:"Résultats : {matches} sur {total} films",
    editMovieDetails:"Modifier les informations du film", restoreCatalogDetails:"Rétablir les informations du catalogue",
    movieDetailsSaved:"Informations du film mises à jour.",
    contactAuthor:"Contacter l’autrice", contactSubject:"Ma cinémathèque — retour",
    password:"Mot de passe", myFilms:"Mes films", collectionSearchLabel:"Rechercher dans ma collection personnelle",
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
    remember:"Запомнить меня на этом устройстве на 30 дней", retrySession:"Повторить вход",
    restoreFailed:"Не удалось восстановить вход. Проверь соединение и попробуй ещё раз.",
    logoutFailed:"Ты всё ещё в аккаунте. Проверь соединение и снова нажми «Выйти».",
    brand:"Фильмотека", login:"Войти", register:"Создать аккаунт", logout:"Выйти", name:"Имя", email:"Электронная почта",
    allGenres:"Все жанры",
    compactPosters:"Компактные постеры", allPosters:"Показывать все постеры",
    collectionCount:{ one:"Всего {count} фильм", few:"Всего {count} фильма", many:"Всего {count} фильмов", other:"Всего {count} фильма" },
    matchingCount:"Найдено {matches} из {total}",
    editMovieDetails:"Редактировать сведения о фильме", restoreCatalogDetails:"Вернуть сведения из каталога",
    movieDetailsSaved:"Сведения о фильме обновлены.",
    contactAuthor:"Связаться с автором", contactSubject:"Фильмотека — обратная связь",
    password:"Пароль", myFilms:"Мои фильмы", collectionSearchLabel:"Поиск в моей личной коллекции",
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

for (const code of Object.keys(words)) Object.assign(words[code], catalogWords[code], discoveryWords[code], accountWords[code], listWords[code]);

const $ = id => document.getElementById(id);
const authForm = $("auth-form");
const filmForm = $("film-form");
const filmDialog = $("film-dialog");
const contactAuthor = $("contact-author");
const contactMailto = contactAuthor.getAttribute("href");
const compactPosters = $("compact-posters");
const compactPostersKey = "movie-library-compact-posters";
const allPosters = $("all-posters");
const allPostersKey = "movie-library-all-posters";
const librarySection = $("library");
const moreButton = $("more");
const nextPageMarker = $("library-next-page");
const movieFields = ["title", "titleEn", "titleRu", "originalTitle", "releaseYear", "director", "genres", "description", "posterUrl"];
const scoreFields = ["rating", "story", "atmosphere", "visualStyle", "music"];
const flagFields = ["watched", "favorite", "watchlist"];
const textFields = ["mainGenre", "liked", "disliked", "note", "posterOverride"];
const libraryFilters = { q: "search", genre: "genre-filter", year: "year-filter", minRating: "rating-filter" };
const savedLanguage = localStorage.getItem("movie-library-language");
let language = Object.hasOwn(words, savedLanguage) ? savedLanguage : "en";
const session = createSession();
const { api } = session;
let profile = null;
let registerMode = false;
const accountLink = takeAccountLink();
let invitation = accountLink?.action === "invite" ? accountLink.token : null;
let authOptions = { inviteOnly:false, requireVerifiedEmail:false, mailEnabled:false };
let currentTab = "all";
let editing = null;
let catalogSelection = null;
let filmDetailsRequest;
let genreRequest;
let savedMainGenres = [];
let searchTimer;

const t = key => words[language][key];
const accountUi = initAccountUi({
  api, t, profile: () => profile, options: () => authOptions, signOut,
  authEmail: () => authForm.elements.email.value
});
const number = value => new Intl.NumberFormat(language, { maximumFractionDigits: 1 }).format(value);
const discovery = initDiscovery({
  api, t, language: () => language, titleOf, poster, requestError,
  openFilm: film => openCatalogFilm(film, true, $("discovery-status")),
  onSaved: updateLibraryEntry
});
const catalog = initCatalog({
  api, t, language: () => language, poster, requestError,
  openFilm: (film, status) => openCatalogFilm(film, false, status),
  onSaved: updateLibraryEntry
});
const fetchPage = (query, signal) => api("/api/library?" + query, { signal });
const listCopy = initListCopy({
  button: $("copy-list"), status: $("copy-status"), dialog: $("copy-dialog"),
  fetchPage, titleOf, language: () => language, t, onError: requestError
});
const libraryPages = initLibraryPages({
  fetchPage,
  onChange: renderLibraryPage,
  onError: error => requestError(error, $("library-status"))
});
const pageObserver = typeof IntersectionObserver === "function" ? new IntersectionObserver(records => {
  if (!nextPageMarker.hidden && records.some(record => record.isIntersecting)) void libraryPages.more();
}, { rootMargin: "200px 0px" }) : null;
const movieDetailsEditor = initMovieDetailsEditor({
  dialog: $("movie-details-dialog"),
  form: $("movie-details-form"),
  restore: $("restore-catalog-details"),
  cancel: $("cancel-movie-details"),
  status: $("movie-details-status"),
  api,
  readDetails: entry => ({
    title: titleOf(entry.movie),
    releaseYear: entry.movie.releaseYear,
    director: entry.movie.director?.trim() || null,
    description: descriptionOf(entry.movie)?.trim() || null
  }),
  onSaved: showUpdatedMovieDetails,
  onError: requestError
});

function updateLibraryEntry(entry) {
  if (!entry) return;
  discovery.updateLibraryEntry(entry);
  catalog.updateLibraryEntry(entry);
}

function applyLanguage() {
  listCopy.reset();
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
  accountUi.render();
  if (filmDialog.open) {
    showFilmDetails();
    renderMainGenre();
  }
  if (profile) {
    $("films").replaceChildren(...libraryPages.view.items.map(filmCard));
    renderLibraryPage(libraryPages.view);
  }
  discovery.render();
  catalog.render();
}

function setAuthMode(register) {
  $("register-mode").hidden = authOptions.inviteOnly && !invitation;
  register = register && !$("register-mode").hidden;
  registerMode = register;
  const hint = invitation && register ? "invited" : authOptions.inviteOnly && !invitation ? "invitationRequired" : "";
  $("registration-hint").hidden = !hint;
  $("registration-hint").textContent = hint ? t(hint) : "";
  $("forgot-password").hidden = register || !authOptions.mailEnabled;
  $("resend-verification").hidden = register || !authOptions.mailEnabled;
  $("name-row").hidden = !register;
  $("remember-row").hidden = register;
  if (register) authForm.elements.remember.checked = false;
  authForm.elements.name.required = register;
  authForm.elements.password.minLength = register ? 12 : 1;
  authForm.elements.password.autocomplete = register ? "new-password" : "current-password";
  $("login-mode").setAttribute("aria-pressed", !register);
  $("register-mode").setAttribute("aria-pressed", register);
  $("auth-title").textContent = $("auth-submit").textContent = t(register ? "register" : "login");
}

function message(error, login = false) {
  if (error.status === 401) return t(login ? "invalidLogin" : "sessionEnded");
  if (error.status === 409 && login) return t("duplicateEmail");
  if (error.status === 400) return t("invalidFields");
  return t("failed");
}

function signOut(status = "") {
  librarySection.hidden = true;
  libraryPages.reset();
  clearTimeout(searchTimer);
  genreRequest?.abort();
  filmDetailsRequest?.abort();
  movieDetailsEditor.close();
  if (filmDialog.open) filmDialog.close();
  accountUi.reset();
  session.clear();
  $("logout-status").hidden = true;
  profile = null;
  savedMainGenres = [];
  $("genre-filter").value = "";
  renderGenreFilter();
  discovery.reset();
  catalog.reset();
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

async function openCollection() {
  profile = await api("/api/user/profile");
  authForm.reset();
  $("account-name").textContent = profile.name;
  $("section-nav").hidden = false;
  $("account-nav").hidden = false;
  $("auth").hidden = true;
  await showLibrary();
}

async function restoreSession() {
  $("auth").hidden = true;
  $("retry-session").hidden = true;
  $("auth-status").textContent = "";
  try {
    await session.refresh();
    await openCollection();
  } catch (error) {
    if (error.name === "AbortError") return;
    session.clear();
    $("auth").hidden = false;
    if (error.status !== 401) {
      $("auth-status").textContent = t("restoreFailed");
      $("retry-session").hidden = false;
    }
  }
}

authForm.addEventListener("submit", async event => {
  event.preventDefault();
  const values = Object.fromEntries(new FormData(authForm));
  const login = { email: values.email.trim(), password: values.password };
  $("retry-session").hidden = true;
  $("auth-status").textContent = "";
  if (registerMode && new TextEncoder().encode(login.password).length > 72) {
    $("auth-status").textContent = t("shortPassword");
    return;
  }
  $("auth-submit").disabled = true;
  try {
    if (registerMode) {
      const account = await api("/auth/register", {
        method:"POST", data:{ ...login, name:values.name.trim(), invitation }
      });
      invitation = null;
      setAuthMode(false);
      if (authOptions.requireVerifiedEmail && !account.emailVerified) {
        authForm.elements.password.value = "";
        $("auth-status").textContent = t("verifyBeforeLogin");
        return;
      }
    }
    await session.login({ ...login, remember: authForm.elements.remember.checked });
    await openCollection();
  } catch (error) {
    session.clear();
    $("auth-status").textContent = error.status === 403
      ? t(registerMode ? "invitationRequired" : "verifyBeforeLogin")
      : message(error, true);
  } finally {
    $("auth-submit").disabled = false;
  }
});

function titleOf(movie) {
  if (movie.originalLanguage === "ru") return movie.titleRu || movie.originalTitle || movie.title;
  const translated = { en: movie.titleEn, ru: movie.titleRu, fr: movie.titleFr };
  return translated[language] || movie.titleEn || movie.title || movie.originalTitle;
}

function descriptionOf(movie) {
  const preferredLanguage = movie.originalLanguage === "ru" ? "ru" : language;
  const translated = { en: movie.descriptionEn, fr: movie.descriptionFr, ru: movie.descriptionRu };
  return translated[preferredLanguage] || movie.descriptionEn || movie.description || "";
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
  card.title = title.textContent;
  const release = [entry.movie.releaseYear, genreLabel(entry.impressions.mainGenre, language)]
    .filter(Boolean).join(" · ");
  const flags = flagFields.filter(flag => entry.impressions[flag]);
  const badges = flags.map(flag => t(flag));
  if (entry.impressions.rating != null) badges.push(number(entry.impressions.rating / 2) + " ★");

  const meta = document.createElement("small");
  meta.className = "film-meta";
  meta.textContent = [release, ...badges].filter(Boolean).join(" · ");

  const compactMeta = document.createElement("small");
  compactMeta.className = "film-compact-meta";
  const yearAndGenre = document.createElement("span");
  yearAndGenre.textContent = release;
  yearAndGenre.title = release;
  const status = document.createElement("span");
  const statusFlag = flags.includes(currentTab) ? currentTab : flags[0];
  status.textContent = statusFlag ? t(statusFlag) : "";
  compactMeta.append(yearAndGenre, status);

  card.append(poster(entry), title, meta, compactMeta);
  card.addEventListener("click", () => editFilm(entry.id));
  return card;
}

function renderLibraryPage(view, added) {
  listCopy.update(view);
  if (added) {
    const cards = added.map(filmCard);
    if (view.page < 1) $("films").replaceChildren(...cards);
    else $("films").append(...cards);
  }
  renderLibraryCount(view);
  syncMoreControls(view);
  if (!view.failed) {
    const status = view.loading && view.page === -1 ? "loading"
      : view.page === 0 && !view.items.length ? (view.filtered ? "noFilms" : "empty") : null;
    $("library-status").textContent = status ? t(status) : "";
  }
}

function renderLibraryCount(view) {
  const count = $("library-count");
  count.hidden = view.collectionTotal == null;
  if (count.hidden) return;
  const total = number(view.collectionTotal);
  const plural = new Intl.PluralRules(language).select(view.collectionTotal);
  count.textContent = view.filtered
    ? t("matchingCount").replace("{matches}", number(view.total)).replace("{total}", total)
    : (t("collectionCount")[plural] ?? t("collectionCount").other).replace("{count}", total);
}

function syncMoreControls(view) {
  const hasNext = view.hasNext && !librarySection.hidden;
  const automatic = Boolean(pageObserver && allPosters.checked && hasNext && !view.failed);
  moreButton.hidden = !hasNext || automatic;
  moreButton.disabled = view.loading;
  nextPageMarker.hidden = !automatic || view.loading;
  pageObserver?.disconnect();
  if (!nextPageMarker.hidden) pageObserver.observe(nextPageMarker);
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

function loadLibrary() {
  const query = new URLSearchParams({ tab: currentTab, sort: $("sort").value,
    actors: $("actor-filter").checked });
  for (const [param, id] of Object.entries(libraryFilters)) {
    if ($(id).value.trim()) query.set(param, $(id).value.trim());
  }
  const filtered = currentTab !== "all" || Object.keys(libraryFilters).some(param => query.has(param));
  return libraryPages.reload(query, filtered);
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
    descriptionOf(displayed.movie)
  ].filter(Boolean)) {
    const paragraph = document.createElement("p");
    paragraph.textContent = text;
    details.append(paragraph);
  }
  target.replaceChildren(poster(displayed), details);
}

function showUpdatedMovieDetails(entry) {
  if (!profile || !filmDialog.open || editing?.id !== entry.id) return;
  editing = entry;
  updateLibraryEntry(entry);
  showFilmDetails();
  $("film-status").textContent = t("movieDetailsSaved");
  if (!librarySection.hidden) void loadLibrary();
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

function openEditor(entry, catalogFilm = null, watchlist = false) {
  filmDetailsRequest?.abort();
  editing = entry;
  catalogSelection = catalogFilm;
  const hasMovieDetails = Boolean(entry || catalogFilm);
  filmForm.reset();
  filmForm.elements.watchlist.checked = watchlist;
  filmForm.querySelector("details").open = false;
  $("manual-fields").hidden = hasMovieDetails;
  for (const name of movieFields) filmForm.elements[name].disabled = hasMovieDetails;
  $("movie-details").hidden = !hasMovieDetails;
  $("edit-movie-details").hidden = !entry;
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

async function editFilm(id, status = $("library-status")) {
  try {
    openEditor(await api("/api/library/" + id));
  } catch (error) {
    requestError(error, status);
  }
}

async function openCatalogFilm(film, watchlist, status) {
  if (film.libraryEntryId != null) return editFilm(film.libraryEntryId, status);

  filmDetailsRequest?.abort();
  const controller = new AbortController();
  filmDetailsRequest = controller;
  status.textContent = t("loading");
  try {
    const movie = await api("/api/catalog/films/" + film.id + "?lang=" + language, { signal: controller.signal });
    if (controller.signal.aborted) return;
    status.textContent = "";
    openEditor(null, { id: film.id, movie, impressions: {} }, watchlist);
  } catch (error) {
    if (controller.signal.aborted) return;
    if (error.status === 502 || error.status === 503) status.textContent = t("catalogUnavailable");
    else requestError(error, status);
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
    updateLibraryEntry(savedEntry);
    filmDialog.close();
    if (newFilm && savedEntry && catalogSelection && $("library").hidden) {
      if (!$("recommendation-panel").open) catalog.announceSaved();
      return;
    }
    if (newFilm && savedEntry) {
      clearTimeout(searchTimer);
      selectTab("all");
      for (const id of Object.values(libraryFilters)) $(id).value = "";
      $("sort").value = "recent";
      await showLibrary();
      if (libraryPages.view.items.some(entry => entry.id === savedEntry.id)) $("library-status").textContent = t("filmSaved");
      return;
    }
    if (!$("library").hidden) await Promise.all([loadLibrary(), loadMainGenres()]);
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
  const entry = editing;
  try {
    await api("/api/library/" + entry.id, { method: "DELETE" });
    catalog.removeLibraryEntry(entry);
    filmDialog.close();
    if (!$("library").hidden) await Promise.all([loadLibrary(), loadMainGenres()]);
  } catch (error) {
    requestError(error, $("film-status"));
  }
});

function selectTab(tab) {
  currentTab = tab;
  document.querySelectorAll("[data-tab]").forEach(button => button.setAttribute("aria-pressed", button.dataset.tab === tab));
}

function showLibrary() {
  filmDetailsRequest?.abort();
  discovery.close();
  librarySection.hidden = false;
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
  clearTimeout(searchTimer);
  selectTab(button.dataset.tab);
  loadLibrary();
}));
["search", "year-filter"].forEach(id => $(id).addEventListener("input", () => {
  clearTimeout(searchTimer);
  listCopy.update({});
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
allPosters.addEventListener("change", () => {
  localStorage.setItem(allPostersKey, String(allPosters.checked));
  syncMoreControls(libraryPages.view);
});
$("show-library").addEventListener("click", showLibrary);
$("show-discovery").addEventListener("click", () => {
  librarySection.hidden = true;
  syncMoreControls(libraryPages.view);
  $("show-library").removeAttribute("aria-current");
  $("show-discovery").setAttribute("aria-current", "page");
  discovery.show();
});
moreButton.addEventListener("click", () => void libraryPages.more());
$("add-film").addEventListener("click", () => openEditor(null));
$("edit-movie-details").addEventListener("click", () => {
  if (editing) movieDetailsEditor.open(editing);
});
$("retry-session").addEventListener("click", restoreSession);
$("sign-out").addEventListener("click", async () => {
  $("sign-out").disabled = true;
  try {
    await session.logout();
    signOut();
  } catch {
    $("logout-status").textContent = t("logoutFailed");
    $("logout-status").hidden = false;
  } finally {
    $("sign-out").disabled = false;
  }
});
$("login-mode").addEventListener("click", () => { $("auth-status").textContent = ""; setAuthMode(false); });
$("register-mode").addEventListener("click", () => { $("auth-status").textContent = ""; setAuthMode(true); });
["close-dialog", "cancel-film"].forEach(id => $(id).addEventListener("click", () => filmDialog.close()));

filmForm.elements.genres.addEventListener("change", () => renderMainGenre());
filmDialog.addEventListener("close", () => {
  movieDetailsEditor.close();
  filmDetailsRequest?.abort();
  discovery.showCast(null);
});

compactPosters.checked = localStorage.getItem(compactPostersKey) === "true";
allPosters.checked = localStorage.getItem(allPostersKey) === "true";
$("all-posters-option").hidden = !pageObserver;
updatePosterSize();
selectTab("all");
applyLanguage();
if (invitation) setAuthMode(true);
if (accountLink) {
  $("auth").hidden = false;
  accountUi.openLink(accountLink);
} else {
  void restoreSession();
}
if (accountLink?.action === "invite" && !invitation) $("auth-status").textContent = t("invalidAccountLink");

api("/auth/options").then(options => {
  authOptions = options;
  setAuthMode(registerMode);
  accountUi.render();
}).catch(() => {
  // The sign-in form can still report a connection error if options are unavailable.
});
