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
    }

    public RegistrationService(PromotionPolicy policy) {
        this.policy = policy;
    }

    public RegistrationStatus register(int userId, int conferenceId) {
        return inTransaction(conn -> {
            Conference target = dao.findConference(conn, conferenceId);
            if (target == null) throw new ServiceException("error.notFound");
            String current = dao.findStatus(conn, userId, conferenceId);
            if (current != null && !current.equals(RegistrationStatus.CANCELLED.name())) {
                throw new ServiceException("error.alreadyRegistered");
            }
            if (!policy.isEligible(target, dao.findConfirmed(conn, userId))) {
                throw new ServiceException("error.conflict");
            }
            if (dao.countConfirmed(conn, conferenceId) < target.getCapacity()) {
                dao.save(conn, userId, conferenceId, RegistrationStatus.CONFIRMED, null);
                return RegistrationStatus.CONFIRMED;
            }
            int position = dao.waitingUsers(conn, conferenceId).size() + 1;
            dao.save(conn, userId, conferenceId, RegistrationStatus.WAITLISTED, position);
            return RegistrationStatus.WAITLISTED;
        });
    }

    public void cancel(int userId, int conferenceId) {
        inTransaction(conn -> {
            String current = dao.findStatus(conn, userId, conferenceId);
            if (current == null || current.equals(RegistrationStatus.CANCELLED.name())) {
                throw new ServiceException("error.noRegistration");
            }
            dao.save(conn, userId, conferenceId, RegistrationStatus.CANCELLED, null);
            fillSeats(conn, conferenceId);
            return null;
        });
    }

    // Fills any free seats, for example after the capacity goes up
    public void promote(int conferenceId) {
        inTransaction(conn -> {
            fillSeats(conn, conferenceId);
            return null;
        });
    }

    private void fillSeats(Connection conn, int conferenceId) throws SQLException {
        Conference target = dao.findConference(conn, conferenceId);
        int free = target.getCapacity() - dao.countConfirmed(conn, conferenceId);
        Queue<Integer> queue = dao.waitingUsers(conn, conferenceId);
        int position = 1;
        while (!queue.isEmpty()) {
            int userId = queue.poll();
            if (free > 0 && policy.isEligible(target, dao.findConfirmed(conn, userId))) {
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
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = work.run(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "registration transaction failed", e);
            throw new DataAccessException("registration transaction failed", e);
        }
    }
}
