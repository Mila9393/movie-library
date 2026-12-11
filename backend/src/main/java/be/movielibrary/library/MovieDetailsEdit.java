package be.movielibrary.library;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

record MovieDetailsEdit(
    @Size(max = 250) String title,
    @Min(1870) @Max(2200) Integer releaseYear,
    @Size(max = 250) String director,
    @Size(max = 8000) String description,
    @NotEmpty Set<@NotNull Field> changed
) {
    enum Field { TITLE, RELEASE_YEAR, DIRECTOR, DESCRIPTION }

    boolean includes(Field field) {
        return changed != null && changed.contains(field);
    }

    @JsonIgnore
    @AssertTrue(message = "Title is required when changing it.")
    public boolean isTitleValid() {
        return !includes(Field.TITLE) || (title != null && !title.isBlank());
    }
}
