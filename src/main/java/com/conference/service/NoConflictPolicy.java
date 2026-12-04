package com.conference.service;

import com.conference.model.Conference;
import java.util.List;

/**
 * Eligible only if no confirmed conference overlaps the target one
 *
 * @author Jesse
 */
public class NoConflictPolicy implements PromotionPolicy {
    @Override
    public boolean isEligible(Conference target, List<Conference> confirmed) {
        // ISO date-time strings in the same format sort chronologically
        return confirmed.stream()
                .filter(c -> c.getConferenceId() != target.getConferenceId())
                .noneMatch(c -> c.getStartDateTime().compareTo(target.getEndDateTime()) < 0
                        && target.getStartDateTime().compareTo(c.getEndDateTime()) < 0);
    }
}
