package be.movielibrary.library;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

record RecommendationRequest(@NotNull @Size(min = 1, max = 10) List<@NotNull @Positive Long> entries,
                             Boolean genres, Boolean themes, Boolean directors, Boolean cast, Boolean favoriteActors,
                             Boolean likedPerformances, Boolean gothic, Boolean limitDark,
                             @Min(1870) @Max(2200) Integer fromYear, @Min(1870) @Max(2200) Integer toYear,
                             @Min(1) @Max(600) Integer maxMinutes, @Min(1) @Max(10) Integer resultCount,
                             @Size(max = 300) String want, @Size(max = 300) String avoid) {}
