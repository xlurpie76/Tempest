import reservation.calendar.Calendar;
import reservation.about_usPage.AboutUs;
import reservation.contact.ContactInfoForm;
import reservation.payment_details.Payment_Details;
import reservation.payment_details.ReservationDetails;
import reservation.room.RoomListPanel;
import reservation.shared_designcomponents.FooterDecorator;
import reservation.shared_designcomponents.TopNavigationBar;

import javax.swing.*;
import java.awt.*;

public class RunReservation {
    private static final Dimension BOOKING_WINDOW_SIZE = new Dimension(1100, 600);
    private static JFrame mainFrame;
    private static JPanel homePanel;
    private static JPanel contactPanel;
    private static JPanel aboutPanel;
    private static JPanel paymentPanel;
    private static JPanel currentPanel;
    private static JPanel returnFromAboutPanel;

    public static void showPanel(JPanel panel) {
        currentPanel = panel;
        JPanel screen = panel;
        if (panel != aboutPanel && panel != paymentPanel) {
            TopNavigationBar.ActivePage activePage = panel == homePanel
                    ? TopNavigationBar.ActivePage.HOME
                    : TopNavigationBar.ActivePage.NONE;
            Runnable backAction = panel == contactPanel ? RunReservation::showHomePanel : null;
            JPanel navigationShell = new JPanel(new BorderLayout());
            navigationShell.add(
                    new TopNavigationBar(
                            RunReservation::showHomePanel,
                            RunReservation::openAboutPanel,
                            activePage,
                            backAction
                    ),
                    BorderLayout.NORTH
            );
            navigationShell.add(panel, BorderLayout.CENTER);
            screen = navigationShell;
        }
        mainFrame.setContentPane(new FooterDecorator(screen));
        mainFrame.setSize(BOOKING_WINDOW_SIZE);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private static void showHomePanel() {
        showPanel(homePanel);
    }

    private static void openAboutPanel() {
        if (currentPanel != aboutPanel) {
            returnFromAboutPanel = currentPanel;
        }
        showPanel(aboutPanel);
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
            mainFrame.setSize(BOOKING_WINDOW_SIZE);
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
            homePanel = roomAndCalendarPanel;
            aboutPanel = new AboutUs(
                    RunReservation::showHomePanel,
                    () -> showPanel(returnFromAboutPanel != null ? returnFromAboutPanel : homePanel),
                    RunReservation::openAboutPanel
            ).getRootPanel();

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
                        final Payment_Details[] paymentDetailsRef = new Payment_Details[1];
                        paymentDetailsRef[0] = new Payment_Details(
                                reservationDetails,
                                () -> showHomePanel(),
                                () -> showPanel(contactRef[0].getRootPanel()),
                                RunReservation::showHomePanel,
                                RunReservation::openAboutPanel
                        );
                        paymentPanel = paymentDetailsRef[0].getRootPanel();
                        paymentDetailsRef[0].setTotalPrice(calendar.getTotalPrice());
                        showPaymentPanel(paymentDetailsRef[0].getRootPanel());
                    }
            );
            contactPanel = contactRef[0].getRootPanel();

            roomList.setOnRoomSelected(room -> {
                calendar.setBasePrice(room.getPricePerNight());
                updateTotal.run();
            });

            roomList.setOnBookClicked(() -> showPanel(contactRef[0].getRootPanel()));

            showPanel(roomAndCalendarPanel);
            mainFrame.setVisible(true);
        });
    }
}