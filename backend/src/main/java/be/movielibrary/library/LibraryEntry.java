package be.movielibrary.library;

import be.movielibrary.account.Account;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(name = "library_entry")
@DynamicUpdate
class LibraryEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    Account owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    Movie movie;

    @Embedded
    PersonalMovieDetails personalDetails = new PersonalMovieDetails();

    boolean watched;
    boolean favorite;
    boolean watchlist;
    Integer rating;
    Integer story;
    Integer atmosphere;
    Integer visualStyle;
    Integer music;
    String mainGenre;
    String liked;
    String disliked;
    String note;
    String posterOverride;

    protected LibraryEntry() {}

    LibraryEntry(Account owner, Movie movie) {
        this.owner = owner;
        this.movie = movie;
    }

    void update(Impressions data) {
        watched = Boolean.TRUE.equals(data.watched());
        favorite = Boolean.TRUE.equals(data.favorite());
        watchlist = Boolean.TRUE.equals(data.watchlist());
        rating = data.rating();
        story = data.story();
        atmosphere = data.atmosphere();
        visualStyle = data.visualStyle();
        music = data.music();
        mainGenre = data.mainGenre();
        liked = data.liked();
        disliked = data.disliked();
        note = data.note();
        posterOverride = LibraryService.posterUrl(data.posterOverride());
    }

    Impressions impressions() {
        return new Impressions(watched, favorite, watchlist, rating, story, atmosphere,
            visualStyle, music, mainGenre, liked, disliked, note, posterOverride);
    }
}
