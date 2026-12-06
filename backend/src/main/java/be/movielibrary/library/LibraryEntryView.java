package be.movielibrary.library;

record LibraryEntryView(long id, Long tmdbId, MovieInput movie, Impressions impressions) {
    static LibraryEntryView from(LibraryEntry entry) {
        return new LibraryEntryView(entry.id, entry.movie.externalId(), entry.movie.details(), entry.impressions());
    }
}
