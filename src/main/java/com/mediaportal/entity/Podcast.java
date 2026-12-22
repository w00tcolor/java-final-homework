package com.mediaportal.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Podcast is the aggregate root for its episodes: episodes are saved and deleted together with it,
 * and an episode removed from the list is deleted from the database (orphan removal).
 */
@Entity
@Table(name = "podcasts")
public class Podcast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private List<Episode> episodes = new ArrayList<>();

    protected Podcast() {
        // required by JPA
    }

    public Podcast(String title) {
        this.title = title;
    }

    /**
     * Adds an episode and keeps both sides of the relationship in sync.
     */
    public void addEpisode(Episode episode) {
        episodes.add(episode);
        episode.setPodcast(this);
    }

    /**
     * Removes an episode; it is deleted from the database on flush.
     */
    public void removeEpisode(Episode episode) {
        episodes.remove(episode);
        episode.setPodcast(null);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Episode> getEpisodes() {
        return Collections.unmodifiableList(episodes);
    }
}
