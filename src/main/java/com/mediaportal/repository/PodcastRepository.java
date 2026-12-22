package com.mediaportal.repository;

import com.mediaportal.entity.Podcast;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {

    /**
     * Loads podcasts together with their episodes in one query (avoids N+1 selects).
     */
    @EntityGraph(attributePaths = "episodes")
    @Query("select p from Podcast p order by p.id")
    List<Podcast> findAllWithEpisodes();

    @EntityGraph(attributePaths = "episodes")
    Optional<Podcast> findWithEpisodesById(Long id);
}
