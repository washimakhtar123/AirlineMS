package dao;

import model.Booking;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Data Access Object for Booking operations.
 */
public class BookingDAO {

    /**
     * Creates a new booking.
     * @return The generated booking reference, or null on failure.
     */
    public String createBooking(Booking booking) {
        String bookingRef = generateBookingRef();
        String sql = "INSERT INTO bookings (booking_ref, user_id, flight_id, seat_number, passenger_name) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bookingRef);
            stmt.setInt(2, booking.getUserId());
            stmt.setInt(3, booking.getFlightId());
            stmt.setString(4, booking.getSeatNumber());
            stmt.setString(5, booking.getPassengerName());
            if (stmt.executeUpdate() > 0) {
                return bookingRef;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Cancels a booking by ID and returns the flight_id for seat restoration.
     */
    public int cancelBooking(int bookingId) {
        String selectSql = "SELECT flight_id FROM bookings WHERE id = ? AND status = 'CONFIRMED'";
        String updateSql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            // Get flight_id first
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            selectStmt.setInt(1, bookingId);
            ResultSet rs = selectStmt.executeQuery();
            if (rs.next()) {
                int flightId = rs.getInt("flight_id");
                // Cancel the booking
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, bookingId);
                if (updateStmt.executeUpdate() > 0) {
                    return flightId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Gets all bookings for a specific user.
     */
    public List<Booking> getUserBookings(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, f.flight_number, f.source, f.destination, f.departure_date " +
                     "FROM bookings b JOIN flights f ON b.flight_id = f.id " +
                     "WHERE b.user_id = ? ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapBookingWithFlight(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Gets all bookings (Admin view).
     */
    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.*, f.flight_number, f.source, f.destination, f.departure_date, u.username " +
                     "FROM bookings b JOIN flights f ON b.flight_id = f.id JOIN users u ON b.user_id = u.id " +
                     "ORDER BY b.booking_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Booking b = mapBookingWithFlight(rs);
                b.setUsername(rs.getString("username"));
                bookings.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    /**
     * Gets a booking by its reference number.
     */
    public Booking getBookingByRef(String bookingRef) {
        String sql = "SELECT b.*, f.flight_number, f.source, f.destination, f.departure_date " +
                     "FROM bookings b JOIN flights f ON b.flight_id = f.id WHERE b.booking_ref = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bookingRef);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapBookingWithFlight(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
public String getUserEmailById(int userId) {
    String email = null;
    String query = "SELECT email FROM users WHERE id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(query)) {

        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            email = rs.getString("email");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return email;
}
    private String generateBookingRef() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder("BK");
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private Booking mapBookingWithFlight(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setId(rs.getInt("id"));
        booking.setBookingRef(rs.getString("booking_ref"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setFlightId(rs.getInt("flight_id"));
        booking.setSeatNumber(rs.getString("seat_number"));
        booking.setPassengerName(rs.getString("passenger_name"));
        booking.setBookingDate(rs.getTimestamp("booking_date"));
        booking.setStatus(rs.getString("status"));
        booking.setFlightNumber(rs.getString("flight_number"));
        booking.setSource(rs.getString("source"));
        booking.setDestination(rs.getString("destination"));
        booking.setDepartureDate(rs.getString("departure_date"));
        return booking;
    }
}
