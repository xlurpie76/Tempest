import reservation.calendar.Calendar;
import reservation.contact.ContactInfoForm;
import reservation.payment_details.Payment_Details;
import reservation.payment_details.ReservationDetails;
import reservation.room.RoomListPanel;

import javax.swing.*;
import java.awt.*;

public class RunReservation {
    private static JFrame mainFrame;

    public static void showPanel(JPanel panel) {
        mainFrame.setContentPane(panel);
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
                                () -> showPanel(roomAndCalendarPanel),
                                () -> showPanel(contactRef[0].getRootPanel()),
                                () -> showPanel(roomAndCalendarPanel)
                        );
                        paymentDetails.setTotalPrice(calendar.getTotalPrice());
                        showPanel(paymentDetails.getRootPanel());
                    }
            );

            roomList.setOnRoomSelected(room -> {
                calendar.setBasePrice(room.getPricePerNight());
                updateTotal.run();
            });

            roomList.setOnBookClicked(() -> showPanel(contactRef[0].getRootPanel()));

            mainFrame.setContentPane(roomAndCalendarPanel);
            mainFrame.setVisible(true);
        });
    }
}