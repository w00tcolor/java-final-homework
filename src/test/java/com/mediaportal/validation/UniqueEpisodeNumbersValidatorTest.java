package com.mediaportal.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.mediaportal.dto.podcast.EpisodeRequest;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class UniqueEpisodeNumbersValidatorTest {

    private static final String AUDIO_URL = "https://cdn.example.com/audio/episode.mp3";

    private final UniqueEpisodeNumbersValidator validator = new UniqueEpisodeNumbersValidator();

    @Test
    void acceptsDistinctNumbers() {
        assertThat(validator.isValid(List.of(episode(1), episode(2), episode(3)), null)).isTrue();
    }

    @Test
    void rejectsRepeatedNumber() {
        assertThat(validator.isValid(List.of(episode(1), episode(2), episode(1)), null)).isFalse();
    }

    @Test
    void acceptsMissingOrEmptyList() {
        assertThat(validator.isValid(null, null)).isTrue();
        assertThat(validator.isValid(List.of(), null)).isTrue();
    }

    @Test
    void ignoresMissingEpisodesAndNumbersReportedByOtherConstraints() {
        List<EpisodeRequest> episodes = Arrays.asList(episode(1), null, episode(null), episode(null));

        assertThat(validator.isValid(episodes, null)).isTrue();
    }

    private static EpisodeRequest episode(Integer number) {
        return new EpisodeRequest(number, "Episode", AUDIO_URL, 1800);
    }
}
