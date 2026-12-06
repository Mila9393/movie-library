import catalog from "./genres.json" with { type: "json" };

const normalize = value => value.trim().toLowerCase();
const genresByName = new Map(catalog.flatMap(genre =>
  [genre.key, ...Object.values(genre.labels), ...genre.aliases].map(name => [normalize(name), genre])
));

export function genreValue(value) {
  return value ? genresByName.get(normalize(value))?.key ?? value.trim() : "";
}

export function genreLabel(value, language) {
  return value ? genresByName.get(normalize(value))?.labels[language] ?? value : "";
}

export function genreOptions(filmGenres, selected, language) {
  const suggested = new Map();
  for (const name of (filmGenres ?? "").split(/[,;\n]+/)) {
    const value = genreValue(name);
    if (value && value.length <= 100) {
      suggested.set(normalize(value), { value, label: genreLabel(name.trim(), language) });
    }
  }
  const collator = new Intl.Collator(language);
  const other = catalog.filter(genre => !suggested.has(genre.key))
    .map(genre => ({ value: genre.key, label: genre.labels[language] }))
    .sort((left, right) => collator.compare(left.label, right.label));
  const preferred = genreValue(selected);
  const currentSuggestion = suggested.get(normalize(preferred));
  if (preferred && !currentSuggestion && !other.some(option => option.value === preferred)) {
    other.unshift({ value: preferred, label: genreLabel(selected, language) });
  }
  return { suggested: [...suggested.values()], other, selected: currentSuggestion?.value ?? preferred };
}
