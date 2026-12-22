package com.mediaportal.repository;

import com.mediaportal.entity.Episode;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {

    List<Episode> findAllByPodcastIdOrderByNumberAsc(Long podcastId);

    Optional<Episode> findByIdAndPodcastId(Long id, Long podcastId);

    boolean existsByPodcastIdAndNumber(Long podcastId, int number);
}
