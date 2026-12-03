package com.conference.service;

import com.conference.dao.ConferenceDao;
import com.conference.dao.UserDao;
import com.conference.db.TestDb;
import com.conference.model.Conference;
import com.conference.validation.Validate;
import com.conference.model.Role;
import com.conference.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountAndAdminTest {
    @BeforeEach
    void setUp() {
        TestDb.create();
    }

    // A participant is refused when deleting a conference.
    @Test
    void participantCannotDeleteConference() {
        User participant = new User(2, "P", "p@example.com", 20, Role.PARTICIPANT);
        assertThrows(ServiceException.class, () -> new ConferenceService().delete(participant, 1));
    }

    // Sign-up refuses an email that is already used.
    @Test
    void duplicateEmailIsRefused() {
        assertThrows(ServiceException.class,
                () -> new UserService().signUp("X", "lebron@example.com", 20, "password1"));
    }

    // Sign-up refuses a password shorter than 6 characters.
    @Test
    void shortPasswordIsRefused() {
        assertThrows(ServiceException.class,
                () -> new UserService().signUp("X", "x@example.com", 20, "abc"));
    }

    // A participant is refused when creating or updating a conference.
    @Test
    void participantCannotCreateOrUpdateConference() {
        User participant = new User(2, "P", "p@example.com", 20, Role.PARTICIPANT);
        Conference conference = new ConferenceDao().findById(1);
        assertThrows(ServiceException.class, () -> new ConferenceService().create(participant, conference));
        assertThrows(ServiceException.class, () -> new ConferenceService().update(participant, conference));
    }

    // After signing up, the new email and password work.
    @Test
    void newAccountCanLogIn() {
        new UserService().signUp("New Person", "new@example.com", 20, "secret1");
        assertNotNull(new Validate().login("new@example.com", "secret1"));
    }

    // A wrong password does not log in.
    @Test
    void wrongPasswordCannotLogIn() {
        assertNull(new Validate().login("lebron@example.com", "wrong-password"));
    }

    // Profile update refuses a non-number age or another user's email.
    @Test
    void badProfileChangesAreRefused() {
        User lebron = new UserDao().findByEmail("lebron@example.com");
        UserService service = new UserService();
        assertThrows(ServiceException.class, () -> service.updateProfile(lebron, "", "", "abc", ""));
        assertThrows(ServiceException.class,
                () -> service.updateProfile(lebron, "", "chen@example.com", "", ""));
    }
}
