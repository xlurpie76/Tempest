import reservation.calendar.Calendar;
import reservation.contact.ContactInfoForm;
import reservation.payment_details.Payment_Details;
import reservation.payment_details.ReservationDetails;
import reservation.room.RoomListPanel;

import javax.swing.*;
import java.awt.*;

public class RunReservation {
    private static final Dimension BOOKING_WINDOW_SIZE = new Dimension(1100, 550);
    private static JFrame mainFrame;

    public static void showPanel(JPanel panel) {
        mainFrame.setContentPane(panel);
        mainFrame.setSize(BOOKING_WINDOW_SIZE);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private static void showPaymentPanel(JPanel panel) {
        showPanel(panel);

        Rectangle usableBounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int width = Math.min(BOOKING_WINDOW_SIZE.width, usableBounds.width);
        int preferredHeight = panel.getPreferredSize().height + 40;
        int height = Math.min(Math.max(BOOKING_WINDOW_SIZE.height, preferredHeight), usableBounds.height);

        mainFrame.setSize(width, height);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new JFrame("Tempest Hotel");
            mainFrame.setSize(1100, 550);
            mainFrame.setLocationRelativeTo(null);
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            RoomListPanel roomList = new RoomListPanel();
            Calendar calendar = new Calendar();

            Runnable updateTotal = () -> roomList.setTotalText(
                    String.format(
                            "%d days | Total: %.2f",
                            calendar.getNumberOfDays(), calendar.getTotalPrice()
                    )
            );

            calendar.setOnSelectionChanged(updateTotal);
            updateTotal.run();

            JPanel calendarPnl = roomList.getCalendarPnl();
            calendarPnl.setOpaque(true);
            calendarPnl.setBackground(Color.decode("#484c50"));
            calendarPnl.setLayout(new BorderLayout());
            calendarPnl.add(calendar.getRootPanel(), BorderLayout.CENTER);
            JPanel roomAndCalendarPanel = new JPanel(new BorderLayout(12, 0));
            roomAndCalendarPanel.setOpaque(true);
            roomAndCalendarPanel.setBackground(Color.decode("#343739"));
            roomAndCalendarPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            roomAndCalendarPanel.add(roomList.getRootPanel(), BorderLayout.CENTER);

            final ContactInfoForm[] contactRef = new ContactInfoForm[1];
            Runnable onPaymentComplete = () -> {
                calendar.clearSelection();
                updateTotal.run();
                if (contactRef[0] != null) {
                    contactRef[0].resetFormFields();
                }
                showPanel(roomAndCalendarPanel);
            };

            contactRef[0] = new ContactInfoForm(
                    () -> showPanel(roomAndCalendarPanel),
                    () -> {
                        ReservationDetails reservationDetails = new ReservationDetails(
                                contactRef[0].getFullName(),
                                contactRef[0].getPhoneNum(),
                                contactRef[0].getEmailAdd(),
                                contactRef[0].getLocationAddress(),
                                roomList.getSelectedRoom().getName(),
                                calendar.getStartDate(),
                                calendar.getEndDate()
                        );
                        Payment_Details paymentDetails = new Payment_Details(
                                reservationDetails,
                                onPaymentComplete,
                                () -> showPanel(contactRef[0].getRootPanel()),
                                () -> showPanel(roomAndCalendarPanel)
                        );
                        paymentDetails.setTotalPrice(calendar.getTotalPrice());
                        showPaymentPanel(paymentDetails.getRootPanel());
                    }
            );

            roomList.setOnRoomSelected(room -> {
                calendar.setBasePrice(room.getPricePerNight());
                updateTotal.run();
            });

            // [One-day & date validation] Require a room and at least 1 selected day before proceeding
            roomList.setOnBookClicked(() -> {
                if (roomList.getSelectedRoom() == null) {
                    JOptionPane.showMessageDialog(
                            mainFrame,
                            "Please select an available room first.",
                            "Room Not Selected",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                if (calendar.getStartDate() == null
                        || calendar.getEndDate() == null
                        || calendar.getNumberOfDays() < 1) {
                    JOptionPane.showMessageDialog(
                            mainFrame,
                            "Please select your stay dates on the calendar before booking.",
                            "Dates Not Selected",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                showPanel(contactRef[0].getRootPanel());
            });

            mainFrame.setContentPane(roomAndCalendarPanel);
            mainFrame.setVisible(true);
        });
    }
}