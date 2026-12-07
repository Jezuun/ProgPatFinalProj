package com.conference.service;

import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.model.Conference;
import com.conference.model.User;


/**
 * Administrator only conference operations
 *
 * @author Jesse
 */
public class ConferenceService {
    private final ConferenceDao dao = new ConferenceDao();

    public void create(User actor, Conference conference) {
        Session.requireAdmin(actor); //checks if user is admin using the method from session class
        dao.create(conference);
    }

    public void update(User actor, Conference conference) {
        Session.requireAdmin(actor);
        if (conference.getCapacity() < RegistrationDao.findRegistCountById(conference.getConferenceId())) {
            throw new ServiceException("error.capacityTooLow"); // Can't shrink the amount of confirmed people for a conference
        }
        dao.update(conference);
        new RegistrationService().promote(conference.getConferenceId());
    }

    public void delete(User actor, int conferenceId) {
        Session.requireAdmin(actor);
        dao.delete(conferenceId);
    }
}
