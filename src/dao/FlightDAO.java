package dao;

import model.Flight;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Flight operations.
 */
public class FlightDAO {

    /**
     * Searches flights by source, destination, and date.
     */
    public List<Flight> searchFlights(String source, String destination, String date) {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE LOWER(source) LIKE ? AND LOWER(destination) LIKE ? " +
                     "AND departure_date = ? AND status = 'ACTIVE' AND available_seats > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + source.toLowerCase() + "%");
            stmt.setString(2, "%" + destination.toLowerCase() + "%");
            stmt.setString(3, date);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                flights.add(mapFlight(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }

    /**
     * Retrieves all flights.
     */
    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights ORDER BY departure_date, departure_time";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                flights.add(mapFlight(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }

    /**
     * Gets a flight by ID.
     */
    public Flight getFlightById(int id) {
        String sql = "SELECT * FROM flights WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapFlight(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Adds a new flight (Admin).
     */
    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, airline, source, destination, departure_date, " +
                     "departure_time, arrival_time, total_seats, available_seats, price) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getAirline());
            stmt.setString(3, flight.getSource());
            stmt.setString(4, flight.getDestination());
            stmt.setDate(5, flight.getDepartureDate());
            stmt.setTime(6, flight.getDepartureTime());
            stmt.setTime(7, flight.getArrivalTime());
            stmt.setInt(8, flight.getTotalSeats());
            stmt.setInt(9, flight.getAvailableSeats());
            stmt.setBigDecimal(10, flight.getPrice());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Updates an existing flight (Admin).
     */
    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET flight_number=?, airline=?, source=?, destination=?, " +
                     "departure_date=?, departure_time=?, arrival_time=?, total_seats=?, price=?, status=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getAirline());
            stmt.setString(3, flight.getSource());
            stmt.setString(4, flight.getDestination());
            stmt.setDate(5, flight.getDepartureDate());
            stmt.setTime(6, flight.getDepartureTime());
            stmt.setTime(7, flight.getArrivalTime());
            stmt.setInt(8, flight.getTotalSeats());
            stmt.setBigDecimal(9, flight.getPrice());
            stmt.setString(10, flight.getStatus());
            stmt.setInt(11, flight.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Deletes a flight by ID (Admin).
     */
    public boolean deleteFlight(int id) {
        String sql = "DELETE FROM flights WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Decrements available seats when a booking is made.
     */
    public boolean decrementSeats(int flightId) {
        String sql = "UPDATE flights SET available_seats = available_seats - 1 WHERE id = ? AND available_seats > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Increments available seats when a booking is cancelled.
     */
    public boolean incrementSeats(int flightId) {
        String sql = "UPDATE flights SET available_seats = available_seats + 1 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gets booked seat numbers for a specific flight.
     */
    public List<String> getBookedSeats(int flightId) {
        List<String> seats = new ArrayList<>();
        String sql = "SELECT seat_number FROM bookings WHERE flight_id = ? AND status = 'CONFIRMED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                seats.add(rs.getString("seat_number"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seats;
    }

    private Flight mapFlight(ResultSet rs) throws SQLException {
        Flight flight = new Flight();
        flight.setId(rs.getInt("id"));
        flight.setFlightNumber(rs.getString("flight_number"));
        flight.setAirline(rs.getString("airline"));
        flight.setSource(rs.getString("source"));
        flight.setDestination(rs.getString("destination"));
        flight.setDepartureDate(rs.getDate("departure_date"));
        flight.setDepartureTime(rs.getTime("departure_time"));
        flight.setArrivalTime(rs.getTime("arrival_time"));
        flight.setTotalSeats(rs.getInt("total_seats"));
        flight.setAvailableSeats(rs.getInt("available_seats"));
        flight.setPrice(rs.getBigDecimal("price"));
        flight.setStatus(rs.getString("status"));
        return flight;
    }
}
