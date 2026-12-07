package com.conference.dao;

import com.conference.model.Conference;
import com.conference.model.RegistrationStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * This is the Wait List DAO class
 * SQL used inside registration transactions the caller owns the connection
 *
 * @author Jesse
 */
public class WaitlistDao {
    // ? is a blank in the SQL that java fills later in save

    public Conference findConference(Connection conn, int id) throws SQLException {
        try (PreparedStatement s = conn.prepareStatement("SELECT * FROM conferences WHERE conference_id = ?")) {
            s.setInt(1, id);
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Conference> findConfirmed(Connection conn, int userId) throws SQLException {
        String sql = "SELECT c.* FROM conferences c JOIN registrations r ON c.conference_id = r.conference_id "
                + "WHERE r.user_id = ? AND r.status = 'CONFIRMED'";
        List<Conference> list = new ArrayList<>();
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setInt(1, userId);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public String findStatus(Connection conn, int userId, int conferenceId) throws SQLException {
        String sql = "SELECT status FROM registrations WHERE user_id = ? AND conference_id = ?";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setInt(1, userId);
            s.setInt(2, conferenceId);
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public int countConfirmed(Connection conn, int conferenceId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM registrations WHERE conference_id = ? AND status = 'CONFIRMED'";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setInt(1, conferenceId);
            try (ResultSet rs = s.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // User ids on the waiting list, first in line first
    public Queue<Integer> waitingUsers(Connection conn, int conferenceId) throws SQLException {
        String sql = "SELECT user_id FROM registrations WHERE conference_id = ? AND status = 'WAITLISTED' "
                + "ORDER BY waitlist_position, registration_id";
        Queue<Integer> queue = new ArrayDeque<>();
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setInt(1, conferenceId);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next()) queue.offer(rs.getInt(1));
            }
        }
        return queue;
    }

    public void save(Connection conn, int userId, int conferenceId, RegistrationStatus status, Integer position)
            throws SQLException {
        String sql = "INSERT INTO registrations (user_id, conference_id, status, waitlist_position, registration_date) "
                + "VALUES (?, ?, ?, ?, ?) ON CONFLICT (user_id, conference_id) DO UPDATE SET "
                + "status = excluded.status, waitlist_position = excluded.waitlist_position";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setInt(1, userId);
            s.setInt(2, conferenceId);
            s.setString(3, status.name());
            s.setObject(4, position);
            s.setString(5, LocalDateTime.now().toString());
            s.executeUpdate();
        }
    }

    private Conference map(ResultSet rs) throws SQLException {
        return new Conference(rs.getInt("conference_id"), rs.getString("title"), rs.getInt("capacity"),
                rs.getString("start_date_time"), rs.getString("end_date_time"), rs.getString("location"));
    }
}
