package be.movielibrary.library;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long>, JpaSpecificationExecutor<LibraryEntry> {
    Optional<LibraryEntry> findByOwnerEmailAndMovieTmdbId(String email, long tmdbId);
    Optional<LibraryEntry> findByIdAndOwnerEmail(long id, String email);

    @Query("""
        select distinct e.mainGenre from LibraryEntry e
        where e.owner.email = :email and e.mainGenre is not null and e.mainGenre <> ''
        """)
    List<String> findMainGenresByOwnerEmail(@Param("email") String email);

    @Query("""
        select e.id as entryId, m.tmdbId as tmdbId
        from LibraryEntry e join e.movie m
        where e.owner.email = :email and m.tmdbId in :tmdbIds
        """)
    List<CatalogEntryLink> findCatalogEntries(@Param("email") String email, @Param("tmdbIds") List<Long> tmdbIds);

    interface CatalogEntryLink {
        Long getEntryId();
        Long getTmdbId();
    }
}
