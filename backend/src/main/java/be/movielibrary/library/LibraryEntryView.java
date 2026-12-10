package be.movielibrary.library;

record LibraryEntryView(long id, Long tmdbId, MovieInput movie, Impressions impressions, boolean detailsEdited) {
    static LibraryEntryView from(LibraryEntry entry) {
        return new LibraryEntryView(entry.id, entry.movie.externalId(),
            entry.personalDetails.applyTo(entry.movie.details()), entry.impressions(), entry.personalDetails.hasChanges());
    }
}
