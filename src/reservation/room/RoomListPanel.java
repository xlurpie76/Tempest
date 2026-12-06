package reservation.room;

import reservation.persistence.ReservationDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RoomListPanel {
    private static final Color BG_CHARCOAL = Color.decode("#343739");
    private static final Color CALENDAR_BG = Color.decode("#484c50");
    private static final Color MIST_BORDER = Color.decode("#cdd5d7");
    private static final Color NAVY_ACCENT = Color.decode("#003d7f");
    private static final Color SKY_ACCENT = Color.decode("#96c6fa");
    private static final Color WHITE_SURFACE = Color.decode("#ffffff");
    private static final Color INK_BLACK = Color.decode("#000000");
    // [Availability Badges] Green for available rooms, red for booked/unavailable rooms
    private static final Color AVAILABLE_GREEN = new Color(30, 150, 80);
    private static final Color UNAVAILABLE_RED = new Color(200, 35, 51);
    private static final Color GREEN_BADGE_BG = new Color(224, 247, 233);
    private static final Color RED_BADGE_BG = new Color(253, 228, 231);

    private JPanel rootPanel;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JScrollPane roomScrollPane;
    private JPanel roomContainer;
    private JButton BOOKButton;
    private JPanel calendarPnl;
    private JPanel totalPnl;
    private JLabel jlPrice;

    private ArrayList<Room> rooms = new ArrayList<>();
    private Room selectedRoom;
    private Consumer<Room> onRoomSelected;
    private Runnable onBookClicked;

    // [DB Availability] Optional database & selected dates used to highlight room numbers
    private ReservationDatabase database;
    private LocalDate filterCheckIn;
    private LocalDate filterCheckOut;

    public RoomListPanel() {
        initializeComponents();

        roomContainer.setLayout(new BoxLayout(roomContainer, BoxLayout.Y_AXIS));
        roomContainer.setBorder(new EmptyBorder(10, 10, 10, 10));

        roomScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        roomScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        loadRooms();
        displayRooms();

        BOOKButton.addActionListener(e -> {
            if (selectedRoom == null) {
                JOptionPane.showMessageDialog(
                        rootPanel,
                        "Please select an available room first.",
                        "No Room Selected",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (onBookClicked != null) {
                onBookClicked.run();
            }
        });
    }

    // [DB Availability] Connects SQLite database and refreshes room availability/badges
    public void setDatabase(ReservationDatabase database) {
        this.database = database;
        refreshAvailability(filterCheckIn, filterCheckOut);
    }

    // [DB Availability] Updates green/red room badges and available counts for the selected dates
    public void refreshAvailability(LocalDate checkIn, LocalDate checkOut) {
        this.filterCheckIn = checkIn;
        this.filterCheckOut = checkOut;

        for (Room room : rooms) {
            if (room.getRoomNumbers().isEmpty()) {
                continue;
            }
            if (database == null) {
                room.setAvailable(true);
                continue;
            }
            int freeCount = 0;
            for (int roomNum : room.getRoomNumbers()) {
                if (checkIn == null || checkOut == null || database.isRoomNumberAvailable(roomNum, checkIn, checkOut)) {
                    freeCount++;
                }
            }
            room.setAvailable(freeCount > 0);
            if (selectedRoom == room && !room.isAvailable()) {
                selectedRoom = null;
            }
        }
        displayRooms();
    }

    private void initializeComponents() {
        rootPanel = new JPanel(new BorderLayout(12, 0));
        rootPanel.setOpaque(true);
        rootPanel.setBackground(BG_CHARCOAL);

        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(true);
        headerPanel.setBackground(BG_CHARCOAL);
        titleLabel = new JLabel("TEMPEST HOTEL");
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 20));
        titleLabel.setForeground(WHITE_SURFACE);
        titleLabel.setIconTextGap(5);
        java.net.URL logoUrl = getClass().getResource("/reservation/room/tlogo.png");
        if (logoUrl != null) {
            ImageIcon rawIcon = new ImageIcon(logoUrl);
            Image scaledImage = rawIcon.getImage().getScaledInstance(40, 28, Image.SCALE_SMOOTH);
            titleLabel.setIcon(new ImageIcon(scaledImage));
        }
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        roomContainer = new JPanel();
        roomContainer.setOpaque(true);
        roomContainer.setBackground(BG_CHARCOAL);
        roomScrollPane = new JScrollPane(roomContainer);
        roomScrollPane.setOpaque(true);
        roomScrollPane.setBorder(BorderFactory.createLineBorder(SKY_ACCENT));
        roomScrollPane.getViewport().setOpaque(true);
        roomScrollPane.getViewport().setBackground(BG_CHARCOAL);
        roomScrollPane.setMinimumSize(new Dimension(0, 0));
        roomScrollPane.setPreferredSize(new Dimension(0, 0));

        calendarPnl = new JPanel(new BorderLayout());
        calendarPnl.setOpaque(true);
        calendarPnl.setBackground(CALENDAR_BG);
        totalPnl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPnl.setOpaque(true);
        totalPnl.setBackground(BG_CHARCOAL);
        JLabel totalLabel = new JLabel("TotalPrice:");
        totalLabel.setForeground(WHITE_SURFACE);
        jlPrice = new JLabel("0");
        jlPrice.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jlPrice.setForeground(WHITE_SURFACE);
        totalPnl.add(totalLabel);
        totalPnl.add(jlPrice);
        BOOKButton = new JButton("BOOK");
        BOOKButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        BOOKButton.setBackground(NAVY_ACCENT);
        BOOKButton.setForeground(WHITE_SURFACE);
        BOOKButton.setFocusPainted(false);

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setOpaque(false);
        detailsPanel.setMinimumSize(new Dimension(0, 0));
        detailsPanel.setPreferredSize(new Dimension(0, 0));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.insets = new Insets(0, 0, 12, 0);
        detailsPanel.add(calendarPnl, constraints);
        constraints.gridy = 1;
        constraints.weighty = 0;
        detailsPanel.add(totalPnl, constraints);
        constraints.gridy = 2;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(12, 0, 0, 0);
        detailsPanel.add(BOOKButton, constraints);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints contentConstraints = new GridBagConstraints();
        contentConstraints.gridy = 0;
        contentConstraints.fill = GridBagConstraints.BOTH;
        contentConstraints.weighty = 1;
        contentConstraints.gridx = 0;
        contentConstraints.weightx = 0.56;
        contentConstraints.insets = new Insets(0, 0, 0, 20);
        contentPanel.add(roomScrollPane, contentConstraints);

        contentConstraints.gridx = 1;
        contentConstraints.weightx = 0.44;
        contentConstraints.insets = new Insets(0, 0, 0, 0);
        contentPanel.add(detailsPanel, contentConstraints);

        rootPanel.add(headerPanel, BorderLayout.NORTH);
        rootPanel.add(contentPanel, BorderLayout.CENTER);
    }

    public void setOnRoomSelected(Consumer<Room> onRoomSelected) {
        this.onRoomSelected = onRoomSelected;
    }

    public Room getSelectedRoom() {
        return selectedRoom;
    }

    public void setTotalText(String text) {
        jlPrice.setText(text);
    }

    private void loadRooms() {
        // [Floor 1 Inventory] Floor 1 room assignments: 101,102,105,106 | 103,104,107,108 | 109,110
        rooms.add(new Room(
                "Veldorra King",
                "1 King Size Bed",
                "2 pax",
                "25 sqm",
                "Room with one king-sized bed and views of Tempest.",
                true,
                3500.0,
                List.of(101, 102, 105, 106)
        ));

        rooms.add(new Room(
                "Rigurd Deluxe",
                "2 Queen Size Beds",
                "4 pax",
                "45 sqm",
                "Spacious room with two queen-sized beds.",
                true,
                5000.0,
                List.of(103, 104, 107, 108)
        ));

        rooms.add(new Room(
                "Diablo Twin",
                "1 Twin bed",
                "2 pax",
                "50 sqm",
                "Spacious twin accommodation on Floor 1.",
                true,
                4500.0,
                List.of(109, 110)
        ));

        rooms.add(new Room(
                "Rimuru Suite",
                "1 King Size Bed",
                "2 pax",
                "60 sqm",
                "Luxury suite with a spacious living area.",
                false,
                9000.0,
                List.of()
        ));

        rooms.add(new Room(
                "KNF Presidential",
                "1 Kurt Sized Bed",
                "50 pax",
                "900 sqm",
                "Premium accommodation with 1 discord server per square meter.",
                false,
                50000.0,
                List.of()
        ));
    }

    private void displayRooms() {
        roomContainer.removeAll();

        for (Room room : rooms) {
            JPanel card = createRoomCard(room);
            roomContainer.add(card);
            roomContainer.add(Box.createVerticalStrut(12));
        }

        roomContainer.revalidate();
        roomContainer.repaint();
    }

    private JPanel createRoomCard(Room room) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setOpaque(true);
        card.setBackground(WHITE_SURFACE);
        boolean isSelected = selectedRoom == room;
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(isSelected ? NAVY_ACCENT : MIST_BORDER, isSelected ? 2 : 1),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                )
        );

        JLabel nameLabel = new JLabel(room.getName());
        nameLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        nameLabel.setForeground(INK_BLACK);
        card.add(nameLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        infoPanel.setOpaque(false);

        JLabel bedLabel = new JLabel(room.getBedType());
        JLabel capacityLabel = new JLabel(room.getCapacity());
        JLabel sizeLabel = new JLabel(room.getRoomSize());
        JLabel priceLabel = new JLabel(String.format("%.2f / night", room.getPricePerNight()));
        for (JLabel label : new JLabel[]{bedLabel, capacityLabel, sizeLabel, priceLabel}) {
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setForeground(INK_BLACK);
            infoPanel.add(label);
        }

        JPanel centerPanel = new JPanel(new BorderLayout(5, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(infoPanel, BorderLayout.NORTH);

        JLabel descriptionLabel = new JLabel("<html>" + room.getDescription() + "</html>");
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriptionLabel.setForeground(INK_BLACK);
        centerPanel.add(descriptionLabel, BorderLayout.CENTER);

        // [Availability Badges] Render Floor 1 room numbers highlighted green (free) or red (booked)
        int availableRoomsCount = 0;
        if (!room.getRoomNumbers().isEmpty()) {
            JPanel roomsBadgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            roomsBadgePanel.setOpaque(false);

            JLabel floorLabel = new JLabel("Floor 1 Rooms:");
            floorLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            floorLabel.setForeground(INK_BLACK);
            roomsBadgePanel.add(floorLabel);

            for (int roomNum : room.getRoomNumbers()) {
                boolean isFree = database == null
                        || filterCheckIn == null
                        || filterCheckOut == null
                        || database.isRoomNumberAvailable(roomNum, filterCheckIn, filterCheckOut);
                if (isFree) {
                    availableRoomsCount++;
                }

                JLabel badge = new JLabel(String.valueOf(roomNum));
                badge.setOpaque(true);
                badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                badge.setBackground(isFree ? GREEN_BADGE_BG : RED_BADGE_BG);
                badge.setForeground(isFree ? AVAILABLE_GREEN : UNAVAILABLE_RED);
                badge.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(isFree ? AVAILABLE_GREEN : UNAVAILABLE_RED, 1),
                        BorderFactory.createEmptyBorder(2, 6, 2, 6)
                ));
                roomsBadgePanel.add(badge);
            }
            centerPanel.add(roomsBadgePanel, BorderLayout.SOUTH);
        }

        card.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        boolean canSelect = !room.getRoomNumbers().isEmpty()
                ? (room.isAvailable() && availableRoomsCount > 0)
                : room.isAvailable();

        String statusText;
        if (!room.getRoomNumbers().isEmpty()) {
            statusText = canSelect
                    ? String.format("Available (%d left)", availableRoomsCount)
                    : "Unavailable (0 left)";
        } else {
            statusText = canSelect ? "Available" : "Unavailable";
        }

        JLabel availabilityLabel = new JLabel(statusText);
        availabilityLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        availabilityLabel.setForeground(canSelect ? AVAILABLE_GREEN : UNAVAILABLE_RED);

        JButton selectButton = new JButton(isSelected ? "Selected" : "Select");
        selectButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectButton.setBackground(NAVY_ACCENT);
        selectButton.setForeground(WHITE_SURFACE);
        selectButton.setFocusPainted(false);
        selectButton.setEnabled(canSelect);

        selectButton.addActionListener(e -> {
            selectedRoom = room;
            displayRooms();

            JOptionPane.showMessageDialog(
                    rootPanel,
                    "You selected: " + room.getName()
            );

            if (onRoomSelected != null) {
                onRoomSelected.accept(room);
            }
        });

        bottomPanel.add(availabilityLabel, BorderLayout.WEST);
        bottomPanel.add(selectButton, BorderLayout.EAST);
        card.add(bottomPanel, BorderLayout.SOUTH);

        card.setPreferredSize(new Dimension(500, 165));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        card.setMinimumSize(new Dimension(0, 165));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    public JPanel getRootPanel() {
        return rootPanel;
    }

    public void addRoom(Room room) {
        rooms.add(room);
        displayRooms();
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
        if (room == selectedRoom) {
            selectedRoom = null;
        }
        displayRooms();
    }

    public void setOnBookClicked(Runnable onBookClicked) {
        this.onBookClicked = onBookClicked;
    }

    public String getTotalText() {
        return jlPrice != null ? jlPrice.getText() : "";
    }

    public JPanel getCalendarPnl() {
        return calendarPnl;
    }

    public JPanel getTotalPnl() {
        return totalPnl;
    }
}