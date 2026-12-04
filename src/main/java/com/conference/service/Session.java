package com.conference.service;

import com.conference.model.Role;
import com.conference.model.User;

/**
 * signed in user
 *
 * @author Jesse
 */
public final class Session {
    private static User user;

    private Session() { }

    public static User getUser() { return user; }

    public static void setUser(User signedIn) { user = signedIn; }

    //Refuses anyone who is not an administrator
    public static void requireAdmin(User actor) {
        if (actor == null || actor.getRole() != Role.ADMINISTRATOR) {
            throw new ServiceException("error.adminOnly");
        }
    }
}
