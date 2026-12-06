package be.movielibrary.library;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
class LibraryGenres {
    private final Map<String, List<String>> searchNames;

    LibraryGenres(JsonMapper mapper) throws IOException {
        List<Genre> catalog;
        try (var source = new ClassPathResource("static/assets/genres.json").getInputStream()) {
            catalog = mapper.readValue(source, new TypeReference<>() {});
        }
        Map<String, List<String>> namesByAlias = new HashMap<>();
        for (Genre genre : catalog) {
            List<String> names = new ArrayList<>();
            names.add(genre.key());
            names.addAll(genre.labels().values());
            names.addAll(genre.aliases());
            List<String> normalized = names.stream().map(LibraryGenres::normalize).distinct().toList();
            for (String name : normalized) {
                namesByAlias.put(name, normalized);
            }
        }
        searchNames = Map.copyOf(namesByAlias);
    }

    List<String> matchingValues(String query) {
        String normalized = normalize(query);
        return searchNames.getOrDefault(normalized, List.of(normalized));
    }

    private static String normalize(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }

    private record Genre(String key, Map<String, String> labels, List<String> aliases) {}
}
