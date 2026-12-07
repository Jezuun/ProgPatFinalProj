package com.conference.service;

import com.conference.dao.WaitlistDao;
import com.conference.db.Database;
import com.conference.exception.DataAccessException;
import com.conference.model.Conference;
import com.conference.model.RegistrationStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Queue;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Registration cancellation and waiting-list rules. Each operation is one transaction
 *
 * @author Jesse
 */
public class RegistrationService {
    private static final Logger LOGGER = Logger.getLogger(RegistrationService.class.getName());
    private final WaitlistDao dao = new WaitlistDao();
    private final PromotionPolicy policy;

    public RegistrationService() {
        this(new NoConflictPolicy());
    }// by default uses this policy

    public RegistrationService(PromotionPolicy policy) {
        this.policy = policy;
    } // if another policy is needed, ability to put it is given

    public RegistrationStatus register(int userId, int conferenceId) {
        return inTransaction(conn -> {
            Conference target = dao.findConference(conn, conferenceId);
            if (target == null) throw new ServiceException("error.notFound");// if the conf doesn't exist -> return error
            String current = dao.findStatus(conn, userId, conferenceId);
            if (current != null && !current.equals(RegistrationStatus.CANCELLED.name())) { //null = never registered, cancelled is cancelled
                throw new ServiceException("error.alreadyRegistered");
            }
            if (!policy.isEligible(target, dao.findConfirmed(conn, userId))) {//Checking overlapping
                throw new ServiceException("error.conflict");
            }
            if (dao.countConfirmed(conn, conferenceId) < target.getCapacity()) {// is there a free seat in the conference?
                dao.save(conn, userId, conferenceId, RegistrationStatus.CONFIRMED, null);
                return RegistrationStatus.CONFIRMED;//if so registered as confirmed
            }
            int position = dao.waitingUsers(conn, conferenceId).size() + 1;//if not, waitlisted and added after the person/ppl already waitlisted
            dao.save(conn, userId, conferenceId, RegistrationStatus.WAITLISTED, position);
            return RegistrationStatus.WAITLISTED;
        });
    }

    public void cancel(int userId, int conferenceId) {
        inTransaction(conn -> {
            String current = dao.findStatus(conn, userId, conferenceId);
            if (current == null || current.equals(RegistrationStatus.CANCELLED.name())) {
                throw new ServiceException("error.noRegistration"); // already canceled/ no reservation
            }
            dao.save(conn, userId, conferenceId, RegistrationStatus.CANCELLED, null);// else changes status to cancelled
            fillSeats(conn, conferenceId);
            return null;
        });
    }

    // Fills any free seats-> eg after the capacity goes up
    public void promote(int conferenceId) {
        inTransaction(conn -> {
            fillSeats(conn, conferenceId);
            return null;
        });
    }

    private void fillSeats(Connection conn, int conferenceId) throws SQLException {
        Conference target = dao.findConference(conn, conferenceId); //loads conference
        int free = target.getCapacity() - dao.countConfirmed(conn, conferenceId); // number of free seats
        Queue<Integer> queue = dao.waitingUsers(conn, conferenceId); //waitingList in queue
        int position = 1;
        while (!queue.isEmpty()) { // loop until everyone has been delt with
            int userId = queue.poll();
            if (free > 0 && policy.isEligible(target, dao.findConfirmed(conn, userId))) { //if a seat is free, and this person has no time conflict
                // they are saved as confirmed and there is one less free seat
                dao.save(conn, userId, conferenceId, RegistrationStatus.CONFIRMED, null);
                free--;
            } else {
                // skipped people stay on the list in the same order
                dao.save(conn, userId, conferenceId, RegistrationStatus.WAITLISTED, position++);
            }
        }
    }

    private interface Work<T> {
        T run(Connection conn) throws SQLException;
    }

    private <T> T inTransaction(Work<T> work) {
        try (Connection conn = Database.getConnection()) { // opens a connection then closes it
            conn.setAutoCommit(false);  //stops the sql statements from saving immediately -> changes now wait until you manually commit
            try {
                T result = work.run(conn);
                conn.commit();// saves evrything at once
                return result;// result of saves is returned
            } catch (SQLException | RuntimeException e) {
                conn.rollback(); //undoes everything if something happens
                throw e;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "registration transaction failed", e);
            throw new DataAccessException("registration transaction failed", e);
        }
    }
}
