package com.conference.service;

import com.conference.dao.ConferenceDao;
import com.conference.dao.RegistrationDao;
import com.conference.model.Conference;
import com.conference.model.Role;
import com.conference.model.User;
import com.conference.db.TestDb;
import com.conference.model.RegistrationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationServiceTest {
    private final RegistrationService service = new RegistrationService();

    @BeforeEach
    void setUp() {
        TestDb.create();
    }

    // Joining a full conference puts you next on the waiting list.
    @Test
    void fullConferenceWaitlists() {
        assertEquals(RegistrationStatus.WAITLISTED, service.register(5, 2));
        assertEquals(2, RegistrationDao.findWLPos(2, 5));
    }

    // Cannot register for a conference that overlaps a confirmed one.
    @Test
    void overlappingConferenceIsRefused() {
        assertThrows(ServiceException.class, () -> service.register(2, 3));
    }

    // Cancelling a confirmed seat promotes the first person waiting.
    @Test
    void cancellationPromotesFirstInLine() {
        service.cancel(2, 2);
        assertEquals("CONFIRMED", RegistrationDao.findStatus(2, 4));
    }

    // A waiting person with a time conflict is skipped but stays listed.
    @Test
    void ineligibleCandidateIsSkipped() {
        service.register(5, 2);
        service.register(4, 3); // overlaps conference 2
        service.cancel(2, 2);
        assertEquals("CONFIRMED", RegistrationDao.findStatus(2, 5));
        assertEquals(1, RegistrationDao.findWLPos(2, 4));
    }

    // Adding a seat promotes someone from the waiting list.
    @Test
    void raisingCapacityPromotes() {
        User admin = new User(1, "A", "admin@conference.com", 35, Role.ADMINISTRATOR);
        Conference java = new ConferenceDao().findById(2);
        java.setCapacity(3);
        new ConferenceService().update(admin, java);
        assertEquals("CONFIRMED", RegistrationDao.findStatus(2, 4));
    }

    // Capacity cannot drop below the confirmed count, and stays unchanged.
    @Test
    void capacityBelowConfirmedIsRefused() {
        User admin = new User(1, "A", "admin@conference.com", 35, Role.ADMINISTRATOR);
        Conference java = new ConferenceDao().findById(2);
        java.setCapacity(1);
        assertThrows(ServiceException.class, () -> new ConferenceService().update(admin, java));
        assertEquals(2, new ConferenceDao().findById(2).getCapacity());
    }

    // Leaving the waiting list moves the people behind up.
    @Test
    void cancellingWaitlistEntryMovesOthersUp() {
        service.register(5, 2);
        service.cancel(4, 2);
        assertEquals(1, RegistrationDao.findWLPos(2, 5));
    }

    // A cancelled registration can be made again.
    @Test
    void canRegisterAgainAfterCancelling() {
        service.cancel(2, 1);
        assertEquals(RegistrationStatus.CONFIRMED, service.register(2, 1));
    }

    // The service refuses a second registration for the same conference.
    @Test
    void registeringTwiceIsRefused() {
        assertThrows(ServiceException.class, () -> service.register(2, 1));
    }
}
