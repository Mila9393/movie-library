export function createMovieCard(film, poster) {
  const card = document.createElement("article");
  card.className = "film suggestion";
  const title = document.createElement("strong");
  title.textContent = [film.title, film.year].filter(Boolean).join(" · ");
  card.title = title.textContent;
  card.append(poster({ movie: film, impressions: {} }), title);

  if (film.overview) {
    const overview = document.createElement("p");
    overview.className = "movie-card-overview";
    overview.textContent = film.overview;
    card.append(overview);
  }
  return card;
}
