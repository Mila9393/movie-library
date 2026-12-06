package be.movielibrary.library;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@ConditionalOnProperty(name = "movie.sync-catalog-languages", havingValue = "true")
class CatalogLanguageRefresh implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(CatalogLanguageRefresh.class);
    private final TmdbClient catalog;
    private final CatalogImportService imports;
    private final CatalogImportRepository records;

    CatalogLanguageRefresh(TmdbClient catalog, CatalogImportService imports, CatalogImportRepository records) {
        this.catalog = catalog;
        this.imports = imports;
        this.records = records;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!catalog.configured()) {
            log.warn("Catalog language update skipped because TMDB is unavailable.");
            return;
        }
        int failures = 0;
        var films = records.filmsMissingLanguage();
        for (long id : films) {
            try {
                imports.refreshCatalogLanguage(id, catalog.metadataForImport(id, "en"));
            } catch (ResponseStatusException failure) {
                failures++;
                log.warn("Could not refresh language information for TMDB film {} ({}).", id, failure.getStatusCode());
            }
        }
        var actors = records.actorsMissingNames();
        for (var actor : actors) {
            try {
                if (actor.englishMissing()) records.refreshActorNames(actor.id(), catalog.personName(actor.id(), "en"), null);
                if (actor.russianMissing()) records.refreshActorNames(actor.id(), null, catalog.personName(actor.id(), "ru"));
            } catch (ResponseStatusException failure) {
                failures++;
                log.warn("Could not refresh the name of TMDB actor {} ({}).", actor.id(), failure.getStatusCode());
            }
        }
        log.info("Catalog language update finished. Films checked: {}, individual actors checked: {}, failures: {}.",
            films.size(), actors.size(), failures);
    }
}
