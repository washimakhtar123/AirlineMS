package util;

import model.Booking;
import model.Flight;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Generates printable PDF tickets using iText library.
 */
public class PDFGenerator {

    /**
     * Generates a PDF ticket for a booking.
     * @param booking The booking details
     * @param flight  The flight details
     * @param filePath Where to save the PDF
     */
  public static void generateTicket(Booking booking, Flight flight, String filePath) throws Exception {

    Document document = new Document(PageSize.A5.rotate());
    PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
    document.open();

    BaseColor blue = new BaseColor(0, 121, 191);

    // ================= HEADER =================
    PdfPTable header = new PdfPTable(1);
    header.setWidthPercentage(100);

    PdfPCell headerCell = new PdfPCell(new Phrase("  ✈ BOARDING PASS",
            new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.WHITE)));
    headerCell.setBackgroundColor(blue);
    headerCell.setBorder(Rectangle.NO_BORDER);
    headerCell.setPadding(10);

    header.addCell(headerCell);
    document.add(header);

    document.add(Chunk.NEWLINE);

    // ================= MAIN LAYOUT =================
    PdfPTable mainTable = new PdfPTable(2);
    mainTable.setWidthPercentage(100);
    mainTable.setWidths(new float[]{3, 1});

    // ================= LEFT SIDE =================
    PdfPCell left = new PdfPCell();
    left.setPadding(10);

    Font big = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
    Font normal = new Font(Font.FontFamily.HELVETICA, 10);

    left.addElement(new Paragraph("Passenger: " + booking.getPassengerName(), big));
    left.addElement(new Paragraph("From: " + flight.getSource(), normal));
    left.addElement(new Paragraph("To: " + flight.getDestination(), normal));

    left.addElement(new Paragraph(" "));
    left.addElement(new Paragraph("Flight: " + flight.getFlightNumber(), normal));
    left.addElement(new Paragraph("Date: " + flight.getDepartureDate(), normal));
    left.addElement(new Paragraph("Time: " + flight.getDepartureTime(), normal));
    left.addElement(new Paragraph("Seat: " + booking.getSeatNumber(), normal));

    left.addElement(new Paragraph(" "));
    left.addElement(new Paragraph("Booking Ref: " + booking.getBookingRef(), normal));

    left.setBorder(Rectangle.BOX);
    mainTable.addCell(left);

    // ================= RIGHT SIDE =================
    PdfPCell right = new PdfPCell();
    right.setPadding(10);

    right.addElement(new Paragraph("BOARDING", big));
    right.addElement(new Paragraph("PASS", big));

    right.addElement(new Paragraph(" "));
    right.addElement(new Paragraph("Flight: " + flight.getFlightNumber()));
    right.addElement(new Paragraph("Seat: " + booking.getSeatNumber()));
    right.addElement(new Paragraph("Gate: 02"));
    right.addElement(new Paragraph("Time: " + flight.getDepartureTime()));

    right.addElement(new Paragraph(" "));

    // Fake barcode
    Paragraph barcode = new Paragraph("|||| |||| |||| |||| ||||");
    barcode.setAlignment(Element.ALIGN_CENTER);
    right.addElement(barcode);

    right.setBorder(Rectangle.BOX);
    mainTable.addCell(right);

    document.add(mainTable);

    document.close();
}

    private static void addRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }
}
