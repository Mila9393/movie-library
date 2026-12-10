package be.movielibrary.library;

import be.movielibrary.account.AccountRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class LibraryService {
    private static final int PAGE_SIZE = 24;
    private final AccountRepository accounts;
    private final MovieRepository movies;
    private final LibraryEntryRepository entries;
    private final LibraryGenres genres;

    LibraryService(AccountRepository accounts, MovieRepository movies, LibraryEntryRepository entries, LibraryGenres genres) {
        this.accounts = accounts;
        this.movies = movies;
        this.entries = entries;
        this.genres = genres;
    }

    @Transactional(readOnly = true)
    LibraryPage list(String email, LibraryQuery filter) {
        if (filter.page() < 0 || filter.page() > 10000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page number.");
        }
        boolean byTitle = "title".equals(filter.sort());
        Sort sort = byTitle ? Sort.unsorted() : Sort.by(Sort.Direction.DESC, "id");
        var page = entries.findAll(matches(email, filter, byTitle), PageRequest.of(filter.page(), PAGE_SIZE, sort));
        long matchingTotal = page.getTotalElements();
        long collectionTotal = filter.isWholeCollection() ? matchingTotal : entries.countByOwnerEmail(email);
        return new LibraryPage(page.map(LibraryEntryView::from).getContent(), matchingTotal, page.hasNext(), collectionTotal);
    }

    @Transactional(readOnly = true)
    List<String> mainGenres(String email) {
        return entries.findMainGenresByOwnerEmail(email);
    }

    private Specification<LibraryEntry> matches(String email, LibraryQuery filter, boolean byTitle) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.join("owner").get("email"), email));
            String flag = switch (filter.tab()) {
                case "all" -> null;
                case "watched", "favorite", "watchlist" -> filter.tab();
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown list.");
            };
            if (flag != null) {
                predicates.add(cb.isTrue(root.get(flag)));
            }
            if (filter.genre() != null && !filter.genre().isBlank()) {
                predicates.add(cb.lower(cb.trim(root.get("mainGenre"))).in(genres.matchingValues(filter.genre())));
            }
            Join<LibraryEntry, Movie> movie = root.join("movie");
            var personal = root.<PersonalMovieDetails>get("personalDetails");
            if (byTitle && query.getResultType() != Long.class) {
                var title = cb.coalesce(personal.<String>get("title"), movie.<String>get("title"));
                query.orderBy(cb.asc(cb.lower(title)), cb.asc(root.get("id")));
            }
            if (filter.tmdbOnly()) {
                predicates.add(cb.isNotNull(movie.get("tmdbId")));
            }
            if (filter.year() != null) {
                var year = cb.<Integer>selectCase().when(cb.isTrue(personal.get("yearSet")), personal.get("releaseYear"))
                    .otherwise(movie.get("releaseYear"));
                predicates.add(cb.equal(year, filter.year()));
            }
            if (filter.minRating() != null) {
                predicates.add(cb.ge(root.get("rating"), filter.minRating()));
            }
            if (filter.query() != null && !filter.query().isBlank()) {
                String pattern = "%" + escapeLike(filter.query().strip().toLowerCase(Locale.ROOT)) + "%";
                List<Predicate> textMatches = new ArrayList<>();
                for (String field : List.of("title", "titleEn", "titleRu", "titleFr", "originalTitle")) {
                    textMatches.add(cb.like(cb.lower(movie.get(field)), pattern, '!'));
                }
                textMatches.add(cb.like(cb.lower(personal.get("title")), pattern, '!'));
                var director = cb.coalesce(personal.<String>get("director"), movie.<String>get("director"));
                textMatches.add(cb.like(cb.lower(director), pattern, '!'));
                if (filter.includeActors()) {
                    var cast = query.subquery(Integer.class);
                    var member = cast.from(MovieActor.class);
                    var actor = member.join("actor");
                    cast.select(cb.literal(1)).where(
                        cb.equal(member.get("movieId"), movie.get("id")),
                        cb.or(cb.like(cb.lower(actor.get("name")), pattern, '!'),
                            cb.like(cb.lower(actor.get("nameEn")), pattern, '!'),
                            cb.like(cb.lower(actor.get("nameRu")), pattern, '!')));
                    textMatches.add(cb.exists(cast));
                }
                predicates.add(cb.or(textMatches.toArray(Predicate[]::new)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    @Transactional
    LibraryEntryView add(String email, MovieInput data, Impressions impressions) {
        var owner = accounts.findByEmail(email).orElseThrow();
        var entry = new LibraryEntry(owner, movies.save(new Movie(data)));
        if (impressions != null) {
            entry.update(impressions);
        }
        return LibraryEntryView.from(entries.save(entry));
    }

    @Transactional(readOnly = true)
    LibraryEntryView get(String email, long id) {
        return LibraryEntryView.from(find(email, id));
    }

    @Transactional
    LibraryEntryView update(String email, long id, Impressions data) {
        LibraryEntry entry = find(email, id);
        entry.update(data);
        return LibraryEntryView.from(entry);
    }

    @Transactional
    void delete(String email, long id) {
        entries.delete(find(email, id));
    }

    private LibraryEntry find(String email, long id) {
        return entries.findByIdAndOwnerEmail(id, email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Film not in your library."));
    }

    private static String escapeLike(String value) {
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    static String posterUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            URI uri = URI.create(value.strip());
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                && uri.getUserInfo() == null) {
                return uri.toASCIIString();
            }
        } catch (IllegalArgumentException ignored) {
            // Malformed links are reported in the same way as other unsupported links.
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a public HTTPS image link.");
    }

    record LibraryQuery(String query, String tab, String genre, Integer year, Integer minRating, String sort, int page,
                        boolean includeActors, boolean tmdbOnly) {
        boolean isWholeCollection() {
            return "all".equals(tab) && (query == null || query.isBlank()) && (genre == null || genre.isBlank())
                && year == null && minRating == null && !tmdbOnly;
        }
    }

    record LibraryPage(List<LibraryEntryView> items, long total, boolean hasNext, long collectionTotal) {}
}
