package parkingsystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Data-Access Object for Bookings using plain SQL PreparedStatements
 * and JDBC transactions (commit / rollback) for safe spot updates.
 */
public class BookingDAO {

    /**
     * Books a spot inside a JDBC transaction:
     * 1. Check available_spots (with row lock)
     * 2. Prevent overlapping active booking for the same vehicle on the same date
     * 3. Assign lowest free spot_number via HashSet and insert booking
     * 4. Decrement available_spots by 1
     */
    public String bookSpot(int userId, int locationId, String vehicleNum,
                           String vehicleType, Date date, Time startTime, Time endTime) {
        String checkSql   = "SELECT available_spots, total_spots FROM locations WHERE location_id = ? FOR UPDATE";
        String overlapSql = "SELECT COUNT(*) FROM bookings WHERE vehicle_number = ? AND booking_date = ? " +
                            "AND status = 'Active' AND start_time < ? AND end_time > ?";
        String usedSql    = "SELECT spot_number FROM bookings WHERE location_id = ? AND status = 'Active'";
        String insertSql  = "INSERT INTO bookings (user_id, location_id, vehicle_number, vehicle_type, " +
                            "booking_date, start_time, end_time, spot_number, status) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Active')";
        String updateSql  = "UPDATE locations SET available_spots = available_spots - 1 WHERE location_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return "Database connection unavailable.";

            conn.setAutoCommit(false);
            try {
                int available = 0;
                int total     = 0;

                try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                    checkPs.setInt(1, locationId);
                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Selected location not found.";
                        }
                        available = rs.getInt("available_spots");
                        total     = rs.getInt("total_spots");
                    }
                }

                if (available <= 0) {
                    conn.rollback();
                    return "No spots available at this location!";
                }

                try (PreparedStatement overlapPs = conn.prepareStatement(overlapSql)) {
                    overlapPs.setString(1, vehicleNum);
                    overlapPs.setDate(2, date);
                    overlapPs.setTime(3, endTime);
                    overlapPs.setTime(4, startTime);
                    try (ResultSet rs = overlapPs.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            conn.rollback();
                            return "Vehicle " + vehicleNum + " already has an active booking during this time!";
                        }
                    }
                }

                Set<Integer> usedSpots = new HashSet<>();
                try (PreparedStatement usedPs = conn.prepareStatement(usedSql)) {
                    usedPs.setInt(1, locationId);
                    try (ResultSet rs = usedPs.executeQuery()) {
                        while (rs.next()) {
                            usedSpots.add(rs.getInt("spot_number"));
                        }
                    }
                }

                int spotNumber = 1;
                while (usedSpots.contains(spotNumber) && spotNumber <= total) {
                    spotNumber++;
                }

                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setInt(1, userId);
                    insertPs.setInt(2, locationId);
                    insertPs.setString(3, vehicleNum);
                    insertPs.setString(4, vehicleType);
                    insertPs.setDate(5, date);
                    insertPs.setTime(6, startTime);
                    insertPs.setTime(7, endTime);
                    insertPs.setInt(8, spotNumber);
                    insertPs.executeUpdate();
                }

                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setInt(1, locationId);
                    updatePs.executeUpdate();
                }

                conn.commit();
                return "Spot #" + spotNumber + " booked successfully!";
            } catch (SQLException ex) {
                conn.rollback();
                return "Booking failed: " + ex.getMessage();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /**
     * Fetches bookings for the logged-in user, with optional date & location filters.
     */
    public List<Booking> getUserBookings(int userId, String filterDate, String filterLocation) {
        List<Booking> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT b.booking_id, b.location_id, u.full_name, l.location_name, " +
            "b.vehicle_number, b.vehicle_type, b.booking_date, b.start_time, b.end_time, " +
            "b.spot_number, b.status " +
            "FROM bookings b " +
            "JOIN users u ON b.user_id = u.user_id " +
            "JOIN locations l ON b.location_id = l.location_id " +
            "WHERE b.user_id = ?"
        );

        boolean hasDate = filterDate != null && !filterDate.isEmpty();
        boolean hasLoc  = filterLocation != null && !filterLocation.isEmpty();

        if (hasDate) sql.append(" AND b.booking_date = ?");
        if (hasLoc)  sql.append(" AND l.location_name = ?");
        sql.append(" ORDER BY b.booking_date DESC, b.booking_id DESC");

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return list;

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                int idx = 1;
                ps.setInt(idx++, userId);
                if (hasDate) ps.setDate(idx++, Date.valueOf(filterDate));
                if (hasLoc)  ps.setString(idx++, filterLocation);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Booking b = new Booking();
                        b.setBookingId(rs.getInt("booking_id"));
                        b.setLocationId(rs.getInt("location_id"));
                        b.setUserName(rs.getString("full_name"));
                        b.setLocationName(rs.getString("location_name"));
                        b.setVehicleNumber(rs.getString("vehicle_number"));
                        b.setVehicleType(rs.getString("vehicle_type"));
                        b.setBookingDate(rs.getDate("booking_date"));
                        b.setStartTime(rs.getTime("start_time"));
                        b.setEndTime(rs.getTime("end_time"));
                        b.setSpotNumber(rs.getInt("spot_number"));
                        b.setStatus(rs.getString("status"));
                        list.add(b);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Cancels an Active booking and restores +1 available spot atomically.
     */
    public boolean cancelBooking(int bookingId, int locationId) {
        String cancelSql  = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ? AND status = 'Active'";
        String restoreSql = "UPDATE locations SET available_spots = LEAST(total_spots, available_spots + 1) WHERE location_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;

            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement ps = conn.prepareStatement(cancelSql)) {
                    ps.setInt(1, bookingId);
                    updated = ps.executeUpdate();
                }

                if (updated > 0) {
                    try (PreparedStatement ps2 = conn.prepareStatement(restoreSql)) {
                        ps2.setInt(1, locationId);
                        ps2.executeUpdate();
                    }
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            } catch (SQLException ex) {
                conn.rollback();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
