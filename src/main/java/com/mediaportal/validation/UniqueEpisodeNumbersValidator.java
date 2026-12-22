package com.mediaportal.validation;

import com.mediaportal.dto.podcast.EpisodeRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Checks {@link UniqueEpisodeNumbers}. Missing episodes or numbers are reported by other constraints,
 * so they are skipped here.
 */
public class UniqueEpisodeNumbersValidator implements ConstraintValidator<UniqueEpisodeNumbers, List<EpisodeRequest>> {

    @Override
    public boolean isValid(List<EpisodeRequest> episodes, ConstraintValidatorContext context) {
        if (episodes == null) {
            return true;
        }
        Set<Integer> seenNumbers = new HashSet<>();
        return episodes.stream()
                .filter(Objects::nonNull)
                .map(EpisodeRequest::number)
                .filter(Objects::nonNull)
                .allMatch(seenNumbers::add);
    }
}
