package view;

import controller.FlightController;
import model.Flight;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dialog for visual seat selection.
 * Displays a grid of seats (10 rows x 6 columns: A-F).
 */
public class SeatSelectionDialog extends JDialog {
    private String selectedSeat = null;
    private static final int ROWS = 10;
    private static final String[] COLS = {"A", "B", "C", "D", "E", "F"};

    public SeatSelectionDialog(JFrame parent, Flight flight, FlightController flightController) {
        super(parent, "Select Seat - " + flight.getFlightNumber(), true);
        setSize(450, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("Select Your Seat", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(title, BorderLayout.NORTH);

        // Legend
        JPanel legendPanel = new JPanel(new FlowLayout());
        legendPanel.add(createLegendItem("Available", new Color(144, 238, 144)));
        legendPanel.add(createLegendItem("Booked", new Color(255, 99, 71)));
        legendPanel.add(createLegendItem("Selected", new Color(100, 149, 237)));

        // Seat grid
        JPanel seatPanel = new JPanel(new GridLayout(ROWS + 1, COLS.length + 1, 5, 5));
        seatPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Get booked seats
        List<String> bookedSeats = flightController.getBookedSeats(flight.getId());

        // Header row
        seatPanel.add(new JLabel("")); // Empty corner
        for (String col : COLS) {
            JLabel colLabel = new JLabel(col, SwingConstants.CENTER);
            colLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            seatPanel.add(colLabel);
        }

        // Seat buttons
        for (int row = 1; row <= ROWS; row++) {
            JLabel rowLabel = new JLabel(String.valueOf(row), SwingConstants.CENTER);
            rowLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            seatPanel.add(rowLabel);

            for (String col : COLS) {
                String seatId = row + col;
                JButton seatBtn = new JButton(seatId);
                seatBtn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                seatBtn.setMargin(new Insets(2, 2, 2, 2));

                if (bookedSeats.contains(seatId)) {
                    seatBtn.setBackground(new Color(255, 99, 71));
                    seatBtn.setEnabled(false);
                } else {
                    seatBtn.setBackground(new Color(144, 238, 144));
                    seatBtn.addActionListener(e -> {
                        selectedSeat = seatId;
                        dispose();
                    });
                }
                seatPanel.add(seatBtn);
            }
        }

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(legendPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(seatPanel), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Cancel button
        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnCancel);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JLabel colorBox = new JLabel("  ");
        colorBox.setOpaque(true);
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        item.add(colorBox);
        item.add(new JLabel(text));
        return item;
    }

    public String getSelectedSeat() {
        return selectedSeat;
    }
}
