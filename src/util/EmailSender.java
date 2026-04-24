package util;

import model.Booking;
import model.Flight;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

/**
 * Sends email confirmation after booking using JavaMail API.
 * Update SMTP settings and credentials before use.
 */
public class EmailSender {

    // Update these with your SMTP credentials
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String SENDER_EMAIL = "washimakhtar171@gmail.com";
    private static final String SENDER_PASSWORD = "gagapzvgnpkrsfik"; // Use App Password for Gmail

    /**
     * Sends a booking confirmation email.
     * @param recipientEmail The recipient's email address
     * @param booking        The booking details
     * @param flight         The flight details
     */
    public static void sendBookingConfirmation(String recipientEmail, Booking booking, Flight flight) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Booking Confirmation - " + booking.getBookingRef());

            String body = String.format(
                "<html><body style='font-family:Arial;'>" +
                "<h2 style='color:#0066CC;'>Booking Confirmed!</h2>" +
                "<table style='border-collapse:collapse;'>" +
                "<tr><td><b>Booking Ref:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Flight:</b></td><td>%s (%s)</td></tr>" +
                "<tr><td><b>Route:</b></td><td>%s → %s</td></tr>" +
                "<tr><td><b>Date:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Seat:</b></td><td>%s</td></tr>" +
                "<tr><td><b>Passenger:</b></td><td>%s</td></tr>" +
                "</table>" +
                "<p>Thank you for choosing our airline!</p>" +
                "</body></html>",
                booking.getBookingRef(), flight.getFlightNumber(), flight.getAirline(),
                flight.getSource(), flight.getDestination(),
                flight.getDepartureDate(), booking.getSeatNumber(), booking.getPassengerName()
            );

            message.setContent(body, "text/html");
            Transport.send(message);
            System.out.println("Email sent successfully to " + recipientEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }
}
