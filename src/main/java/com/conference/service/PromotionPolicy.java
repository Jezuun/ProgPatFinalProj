package com.conference.service;

import com.conference.model.Conference;
import java.util.List;

/**
 * Strategy: decides whether a wait-listed participant may take a free seat
 *
 * @author Jesse
 */
@FunctionalInterface
//The promotion policy interface
public interface PromotionPolicy {
    boolean isEligible(Conference target, List<Conference> confirmed);
}
