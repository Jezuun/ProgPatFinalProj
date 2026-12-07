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
        // Checking for OVERLAPS
        return confirmed.stream()
                .filter(c -> c.getConferenceId() != target.getConferenceId())// Gets rid of all conferences that aren't the target aka the one we're trying to join
                .noneMatch(c -> c.getStartDateTime().compareTo(target.getEndDateTime()) < 0 //checks if the other conference starts before the target conf ends
                        && target.getStartDateTime().compareTo(c.getEndDateTime()) < 0);// Checks if the target starts before the other conference ends
        // When both are true, time windows overlap -> negative marks true, positive num marks false
    }
}
