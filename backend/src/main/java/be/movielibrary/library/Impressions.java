package be.movielibrary.library;

import jakarta.validation.constraints.*;

public record Impressions(
    Boolean watched,
    Boolean favorite,
    Boolean watchlist,
    @Min(1) @Max(10) Integer rating,
    @Min(1) @Max(10) Integer story,
    @Min(1) @Max(10) Integer atmosphere,
    @Min(1) @Max(10) Integer visualStyle,
    @Min(1) @Max(10) Integer music,
    @Size(max = 100) String mainGenre,
    @Size(max = 400) String liked,
    @Size(max = 400) String disliked,
    @Size(max = 6000) String note,
    @Size(max = 2000) String posterOverride
) {}
