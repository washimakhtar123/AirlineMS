package controller;

import dao.BookingDAO;
import dao.FlightDAO;
import model.Booking;
import model.Flight;
import util.PDFGenerator;

import java.util.List;
import util.EmailSender; 

/**
 * Controller for booking operations.
 */
public class BookingController {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final FlightDAO flightDAO = new FlightDAO();

    /**
     * Books a flight ticket.
     * @return Booking reference on success, null on failure.
     */

public String bookFlight(int userId, int flightId, String seatNumber, String passengerName) {
    if (seatNumber == null || seatNumber.isEmpty() || passengerName == null || passengerName.trim().isEmpty()) {
        return null;
    }

    Booking booking = new Booking();
    booking.setUserId(userId);
    booking.setFlightId(flightId);
    booking.setSeatNumber(seatNumber);
    booking.setPassengerName(passengerName.trim());

    String bookingRef = bookingDAO.createBooking(booking);

    if (bookingRef != null) {
        flightDAO.decrementSeats(flightId);

        try {
            // 🔹 Get full booking + flight data
            Booking fullBooking = bookingDAO.getBookingByRef(bookingRef);
            Flight flight = flightDAO.getFlightById(flightId);

            // 🔹 Generate PDF
            String filePath = "tickets/" + bookingRef + ".pdf";
            PDFGenerator.generateTicket(fullBooking, flight, filePath);

            // 🔹 Get user email (IMPORTANT)
            String userEmail = bookingDAO.getUserEmailById(userId); // 👈 YOU MUST CREATE THIS METHOD

            // 🔥 Send Email AUTOMATICALLY
            EmailSender.sendBookingConfirmation(userEmail, fullBooking, flight);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    return bookingRef;
}



    // public String bookFlight(int userId, int flightId, String seatNumber, String passengerName) {
    //     if (seatNumber == null || seatNumber.isEmpty() || passengerName == null || passengerName.trim().isEmpty()) {
    //         return null;
    //     }

    //     Booking booking = new Booking();
    //     booking.setUserId(userId);
    //     booking.setFlightId(flightId);
    //     booking.setSeatNumber(seatNumber);
    //     booking.setPassengerName(passengerName.trim());

    //     String bookingRef = bookingDAO.createBooking(booking);
    //     if (bookingRef != null) {
    //         flightDAO.decrementSeats(flightId);
    //     }
    //     return bookingRef;
    // }
    
    /**
     * Cancels a booking.
     * @return true on success.
     */
    public boolean cancelBooking(int bookingId) {
        int flightId = bookingDAO.cancelBooking(bookingId);
        if (flightId > 0) {
            flightDAO.incrementSeats(flightId);
            return true;
        }
        return false;
    }
    

    public List<Booking> getUserBookings(int userId) {
        return bookingDAO.getUserBookings(userId);
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.getAllBookings();
    }

    /**
     * Generates a PDF ticket for a booking.
     * @param bookingRef The booking reference
     * @param filePath   Where to save the PDF
     * @return true on success.
     */
    public boolean generateTicketPDF(String bookingRef, String filePath) {
        try {
            Booking booking = bookingDAO.getBookingByRef(bookingRef);
            if (booking == null) return false;
            Flight flight = flightDAO.getFlightById(booking.getFlightId());
            if (flight == null) return false;
            PDFGenerator.generateTicket(booking, flight, filePath);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
