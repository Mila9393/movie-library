package be.movielibrary.library;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "movie_actor")
@IdClass(MovieActor.Key.class)
class MovieActor {
    @Id
    long movieId;

    @Id
    @Column(name = "actor_id")
    int actorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id", insertable = false, updatable = false)
    Actor actor;

    protected MovieActor() {}

    record Key(long movieId, int actorId) implements Serializable {}
}

@Entity
@Table(name = "actor")
class Actor {
    @Id
    int id;
    String name;
    String nameEn;
    String nameRu;

    protected Actor() {}
}
