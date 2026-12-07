import reservation.calendar.Calendar;
import reservation.calendar.Day;
import reservation.about_usPage.AboutUs;
import reservation.contact.ContactInfoForm;
import reservation.payment_details.Payment_Details;
import reservation.payment_details.ReservationDetails;
import reservation.persistence.ReservationDatabase;
import reservation.persistence.ReservationRecord;
import reservation.room.Room;
import reservation.room.RoomListPanel;
import reservation.shared_designcomponents.FooterDecorator;
import reservation.shared_designcomponents.TopNavigationBar;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RunReservation {
    private static final Dimension BOOKING_WINDOW_SIZE = new Dimension(1100, 550);
    private static JFrame mainFrame;

    public static void showPanel(JPanel panel) {
        mainFrame.setContentPane(new FooterDecorator(panel));
        mainFrame.setSize(BOOKING_WINDOW_SIZE);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private static void showPaymentPanel(JPanel panel) {
        showPanel(panel);
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int width = Math.min(BOOKING_WINDOW_SIZE.width, bounds.width);
        int height = Math.min(
                Math.max(BOOKING_WINDOW_SIZE.height, panel.getPreferredSize().height + 88),
                bounds.height
        );
        mainFrame.setSize(width, height);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private static double calculateRoomTotal(double nightlyRate, LocalDate start, LocalDate end) {
        double total = 0.0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            total += new Day(date).getPrice(nightlyRate);
        }
        return total;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            mainFrame = new JFrame("Tempest Hotel");
            mainFrame.setSize(BOOKING_WINDOW_SIZE);
            mainFrame.setLocationRelativeTo(null);
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            RoomListPanel roomList = new RoomListPanel();
            ReservationDatabase database = new ReservationDatabase();
            roomList.setDatabase(database);
            Calendar calendar = new Calendar();
            calendar.setBasePriceSupplier(roomList::getSelectedNightlyRate);

            Runnable updateTotal = () -> {
                roomList.refreshAvailability(calendar.getStartDate(), calendar.getEndDate());
                roomList.setTotalText(String.format(
                        "%d days | Total: %.2f",
                        calendar.getNumberOfDays(),
                        calendar.getTotalPrice()
                ));
            };

            calendar.setOnSelectionChanged(updateTotal);
            roomList.setOnSelectionChanged(() -> {
                updateTotal.run();
                calendar.refresh();
            });
            updateTotal.run();

            JPanel calendarPanel = roomList.getCalendarPnl();
            calendarPanel.setOpaque(true);
            calendarPanel.setBackground(Color.decode("#484c50"));
            calendarPanel.setLayout(new BorderLayout());
            calendarPanel.add(calendar.getRootPanel(), BorderLayout.CENTER);

            JPanel roomAndCalendarPanel = new JPanel(new BorderLayout(12, 0));
            roomAndCalendarPanel.setOpaque(true);
            roomAndCalendarPanel.setBackground(Color.decode("#343739"));
            roomAndCalendarPanel.setBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
            );
            roomAndCalendarPanel.add(roomList.getRootPanel(), BorderLayout.CENTER);

            final JPanel[] roomSelectionScreen = new JPanel[1];
            final JPanel[] aboutScreen = new JPanel[1];
            final JPanel[] currentScreen = new JPanel[1];
            final JPanel[] previousScreen = new JPanel[1];
            Runnable onHome = () -> {
                currentScreen[0] = roomSelectionScreen[0];
                showPanel(roomSelectionScreen[0]);
            };
            Runnable onAbout = () -> {
                if (aboutScreen[0] == null) {
                    throw new IllegalStateException("The About Us screen is not initialized.");
                }
                if (currentScreen[0] != aboutScreen[0]) {
                    previousScreen[0] = currentScreen[0];
                }
                currentScreen[0] = aboutScreen[0];
                showPanel(aboutScreen[0]);
            };
            roomSelectionScreen[0] = createNavigableScreen(
                    roomAndCalendarPanel,
                    TopNavigationBar.ActivePage.HOME,
                    onHome,
                    onAbout
            );
            aboutScreen[0] = new AboutUs(
                    onHome,
                    () -> {
                        JPanel destination = previousScreen[0] != null
                                ? previousScreen[0]
                                : roomSelectionScreen[0];
                        currentScreen[0] = destination;
                        showPanel(destination);
                    },
                    onAbout
            ).getRootPanel();

            final ContactInfoForm[] contactRef = new ContactInfoForm[1];
            final JPanel[] contactScreen = new JPanel[1];

            Runnable onPaymentComplete = () -> {
                List<RoomListPanel.SelectedRoom> selections = roomList.getSelectedRooms();
                if (selections.isEmpty()) {
                    throw new IllegalArgumentException("Select at least one room before payment.");
                }

                LocalDate checkIn = calendar.getStartDate();
                LocalDate checkOut = calendar.getEndDate();
                List<ReservationRecord> records = new ArrayList<>();

                for (RoomListPanel.SelectedRoom selection : selections) {
                    RoomListPanel.SelectedRoom selected = selection;
                    double roomTotal = calculateRoomTotal(
                            selected.getRoom().getPricePerNight(),
                            checkIn,
                            checkOut
                    );
                    records.add(new ReservationRecord(
                            contactRef[0].getFullName(),
                            contactRef[0].getPhoneNum(),
                            contactRef[0].getEmailAdd(),
                            selected.getRoom().getName(),
                            selected.getRoomNumber(),
                            1,
                            checkIn,
                            checkOut,
                            roomTotal,
                            LocalDate.now()
                    ));
                }

                try {
                    database.saveReservations(records);
                } catch (RuntimeException exception) {
                    throw new IllegalArgumentException(
                            "Could not save the booking: " + exception.getMessage(),
                            exception
                    );
                }

                calendar.clearSelection();
                roomList.clearSelection();
                updateTotal.run();
                if (contactRef[0] != null) {
                    contactRef[0].resetFormFields();
                }
                currentScreen[0] = roomSelectionScreen[0];
                showPanel(roomSelectionScreen[0]);
            };

            contactRef[0] = new ContactInfoForm(
                    () -> {
                        currentScreen[0] = roomSelectionScreen[0];
                        showPanel(roomSelectionScreen[0]);
                    },
                    () -> {
                        LocalDate checkIn = calendar.getStartDate();
                        LocalDate checkOut = calendar.getEndDate();
                        List<ReservationDetails.RoomCharge> roomCharges = new ArrayList<>();
                        for (RoomListPanel.SelectedRoom selection : roomList.getSelectedRooms()) {
                            Room room = selection.getRoom();
                            roomCharges.add(new ReservationDetails.RoomCharge(
                                    room.getName(),
                                    selection.getRoomNumber(),
                                    calculateRoomTotal(
                                            room.getPricePerNight(),
                                            checkIn,
                                            checkOut
                                    )
                            ));
                        }
                        ReservationDetails details = new ReservationDetails(
                                contactRef[0].getFullName(),
                                contactRef[0].getPhoneNum(),
                                contactRef[0].getEmailAdd(),
                                contactRef[0].getLocationAddress(),
                                roomList.getSelectionSummary(),
                                checkIn,
                                checkOut,
                                roomCharges
                        );

                        Payment_Details payment = new Payment_Details(
                                details,
                                onPaymentComplete,
                                () -> {
                                    currentScreen[0] = contactScreen[0];
                                    showPanel(contactScreen[0]);
                                },
                                onHome,
                                onAbout
                        );
                        payment.setTotalPrice(calendar.getTotalPrice());
                        currentScreen[0] = payment.getRootPanel();
                        showPaymentPanel(payment.getRootPanel());
                    }
            );
            contactScreen[0] = createNavigableScreen(
                    contactRef[0].getRootPanel(),
                    TopNavigationBar.ActivePage.NONE,
                    onHome,
                    onAbout
            );

            roomList.setOnBookClicked(() -> {
                roomList.refreshAvailability(calendar.getStartDate(), calendar.getEndDate());

                if (roomList.getSelectedRooms().isEmpty()) {
                    JOptionPane.showMessageDialog(
                            mainFrame,
                            "Select at least one available room first.",
                            "No Room Selected",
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

                currentScreen[0] = contactScreen[0];
                showPanel(contactScreen[0]);
            });

            currentScreen[0] = roomSelectionScreen[0];
            showPanel(roomSelectionScreen[0]);
            mainFrame.setVisible(true);
        });
    }

    private static JPanel createNavigableScreen(
            JPanel content,
            TopNavigationBar.ActivePage activePage,
            Runnable onHome,
            Runnable onAbout
    ) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.add(new TopNavigationBar(onHome, onAbout, activePage), BorderLayout.NORTH);
        screen.add(content, BorderLayout.CENTER);
        return screen;
    }
}