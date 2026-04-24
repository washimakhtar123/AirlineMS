package controller;

import dao.FlightDAO;
import model.Flight;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * Controller for flight operations.
 */
public class FlightController {
    private final FlightDAO flightDAO = new FlightDAO();

    public List<Flight> searchFlights(String source, String destination, String date) {
        return flightDAO.searchFlights(source, destination, date);
    }

    public List<Flight> getAllFlights() {
        return flightDAO.getAllFlights();
    }

    public Flight getFlightById(int id) {
        return flightDAO.getFlightById(id);
    }

    public boolean addFlight(String flightNumber, String airline, String source, String destination,
                             String date, String depTime, String arrTime, int seats, double price) {
        Flight flight = new Flight();
        flight.setFlightNumber(flightNumber);
        flight.setAirline(airline);
        flight.setSource(source);
        flight.setDestination(destination);
        flight.setDepartureDate(Date.valueOf(date));
        flight.setDepartureTime(Time.valueOf(depTime + ":00"));
        flight.setArrivalTime(Time.valueOf(arrTime + ":00"));
        flight.setTotalSeats(seats);
        flight.setAvailableSeats(seats);
        flight.setPrice(BigDecimal.valueOf(price));
        return flightDAO.addFlight(flight);
    }

    public boolean updateFlight(int id, String flightNumber, String airline, String source, String destination,
                                String date, String depTime, String arrTime, int seats, double price, String status) {
        Flight flight = new Flight();
        flight.setId(id);
        flight.setFlightNumber(flightNumber);
        flight.setAirline(airline);
        flight.setSource(source);
        flight.setDestination(destination);
        flight.setDepartureDate(Date.valueOf(date));
        flight.setDepartureTime(Time.valueOf(depTime + ":00"));
        flight.setArrivalTime(Time.valueOf(arrTime + ":00"));
        flight.setTotalSeats(seats);
        flight.setPrice(BigDecimal.valueOf(price));
        flight.setStatus(status);
        return flightDAO.updateFlight(flight);
    }

    public boolean deleteFlight(int id) {
        return flightDAO.deleteFlight(id);
    }

    public List<String> getBookedSeats(int flightId) {
        return flightDAO.getBookedSeats(flightId);
    }
}
