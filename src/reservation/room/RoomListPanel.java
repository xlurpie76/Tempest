package reservation.room;

import reservation.persistence.ReservationDatabase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RoomListPanel {
    private static final Color BG_CHARCOAL = Color.decode("#343739");
    private static final Color CALENDAR_BG = Color.decode("#484c50");
    private static final Color CARD_BG = new Color(220, 239, 250);
    private static final Color CARD_BORDER = new Color(144, 185, 210);
    private static final Color NAVY = Color.decode("#003d7f");
    private static final Color SKY = Color.decode("#96c6fa");
    private static final Color WHITE = Color.WHITE;
    private static final Color BLACK = Color.BLACK;
    private static final Color GREEN = new Color(30, 150, 80);
    private static final Color RED = new Color(200, 35, 51);
    private static final Color GREEN_BG = new Color(224, 247, 233);
    private static final Color RED_BG = new Color(253, 228, 231);

    private final List<Room> rooms = new ArrayList<>();
    private final Set<Integer> selectedRoomNumbers = new LinkedHashSet<>();
    private final Set<String> expandedRoomTypes = new HashSet<>();

    private JPanel rootPanel;
    private JPanel roomContainer;
    private JScrollPane roomScrollPane;
    private JPanel calendarPnl;
    private JPanel totalPnl;
    private JLabel jlPrice;
    private JButton bookButton;

    private Runnable onBookClicked;
    private Runnable onSelectionChanged;

    private ReservationDatabase database;
    private LocalDate filterCheckIn;
    private LocalDate filterCheckOut;

    public static final class SelectedRoom {
        private final Room room;
        private final int roomNumber;

        public SelectedRoom(Room room, int roomNumber) {
            this.room = room;
            this.roomNumber = roomNumber;
        }

        public Room getRoom() {
            return room;
        }

        public int getRoomNumber() {
            return roomNumber;
        }
    }

    public RoomListPanel() {
        initializeComponents();
        roomContainer.setLayout(new BoxLayout(roomContainer, BoxLayout.Y_AXIS));
        roomContainer.setBorder(new EmptyBorder(10, 10, 10, 10));
        roomScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        roomScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        roomScrollPane.getVerticalScrollBar().setUnitIncrement(44);

        loadRooms();
        displayRooms();

        bookButton.addActionListener(event -> {
            if (getSelectedRooms().isEmpty()) {
                JOptionPane.showMessageDialog(
                        rootPanel,
                        "Select at least one available room first.",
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

    private void initializeComponents() {
        rootPanel = new JPanel(new BorderLayout(12, 0));
        rootPanel.setBackground(BG_CHARCOAL);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CHARCOAL);
        JLabel title = new JLabel("TEMPEST HOTEL");
        title.setFont(new Font("Segoe UI Black", Font.BOLD, 20));
        title.setForeground(WHITE);

        java.net.URL logoUrl = getClass().getResource("/reservation/room/tlogo.png");
        if (logoUrl != null) {
            Image image = new ImageIcon(logoUrl).getImage()
                    .getScaledInstance(40, 28, Image.SCALE_SMOOTH);
            title.setIcon(new ImageIcon(image));
        }
        header.add(title, BorderLayout.CENTER);

        roomContainer = new RoomCardContainer();
        roomContainer.setBackground(BG_CHARCOAL);
        roomScrollPane = new JScrollPane(roomContainer);
        roomScrollPane.setBorder(BorderFactory.createLineBorder(SKY));
        roomScrollPane.getViewport().setBackground(BG_CHARCOAL);
        roomScrollPane.setMinimumSize(new Dimension(0, 0));
        roomScrollPane.setPreferredSize(new Dimension(0, 0));

        calendarPnl = new JPanel(new BorderLayout());
        calendarPnl.setBackground(CALENDAR_BG);

        totalPnl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPnl.setBackground(BG_CHARCOAL);
        JLabel totalLabel = new JLabel("TotalPrice:");
        totalLabel.setForeground(WHITE);
        jlPrice = new JLabel("0");
        jlPrice.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jlPrice.setForeground(WHITE);
        totalPnl.add(totalLabel);
        totalPnl.add(jlPrice);

        bookButton = new JButton("BOOK");
        bookButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookButton.setBackground(NAVY);
        bookButton.setForeground(WHITE);
        bookButton.setFocusPainted(false);

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setOpaque(false);
        detailsPanel.setMinimumSize(new Dimension(0, 0));
        detailsPanel.setPreferredSize(new Dimension(0, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 12, 0);
        detailsPanel.add(calendarPnl, c);
        c.gridy = 1;
        c.weighty = 0;
        detailsPanel.add(totalPnl, c);
        c.gridy = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(12, 0, 0, 0);
        detailsPanel.add(bookButton, c);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints cc = new GridBagConstraints();
        cc.gridy = 0;
        cc.fill = GridBagConstraints.BOTH;
        cc.weighty = 1;
        cc.gridx = 0;
        cc.weightx = 0.56;
        cc.insets = new Insets(0, 0, 0, 20);
        content.add(roomScrollPane, cc);
        cc.gridx = 1;
        cc.weightx = 0.44;
        cc.insets = new Insets(0, 0, 0, 0);
        content.add(detailsPanel, cc);

        rootPanel.add(header, BorderLayout.NORTH);
        rootPanel.add(content, BorderLayout.CENTER);
    }

    private void loadRooms() {
        rooms.add(new Room("Veldorra King", "1 King Size Bed", "2 pax", "25 sqm",
                "Room with one king-sized bed and views of Tempest.", true, 3500.0,
                List.of(101, 102, 105, 106)));
        rooms.add(new Room("Rigurd Deluxe", "2 Queen Size Beds", "4 pax", "45 sqm",
                "Spacious room with two queen-sized beds.", true, 5000.0,
                List.of(103, 104, 107, 108)));
        rooms.add(new Room("Diablo Twin", "1 Twin bed", "2 pax", "50 sqm",
                "Spacious twin accommodation on Floor 1.", true, 4500.0,
                List.of(109, 110)));
        rooms.add(new Room("Rimuru Suite", "1 King Size Bed", "2 pax", "60 sqm",
                "Luxury suite with a spacious living area.", false, 9000.0, List.of()));
        rooms.add(new Room("KNF Presidential", "1 Kurt Sized Bed", "50 pax", "900 sqm",
                "Premium accommodation with 1 discord server per square meter.",
                false, 50000.0, List.of()));
    }

    public void setDatabase(ReservationDatabase database) {
        this.database = database;
        refreshAvailability(filterCheckIn, filterCheckOut);
    }

    public void refreshAvailability(LocalDate checkIn, LocalDate checkOut) {
        filterCheckIn = checkIn;
        filterCheckOut = checkOut;

        if (hasValidStayDates()) {
            for (Room room : rooms) {
                if (room.getRoomNumbers().isEmpty()) {
                    continue;
                }

                int availableCount = 0;
                for (int roomNumber : room.getRoomNumbers()) {
                    if (isRoomNumberAvailable(roomNumber)) {
                        availableCount++;
                    } else {
                        selectedRoomNumbers.remove(roomNumber);
                    }
                }
                room.setAvailable(availableCount > 0);
            }
        }

        displayRooms();
    }

    private boolean hasValidStayDates() {
        return filterCheckIn != null
                && filterCheckOut != null
                && !filterCheckOut.isBefore(filterCheckIn);
    }

    private boolean isRoomNumberAvailable(int roomNumber) {
        return database == null
                || !hasValidStayDates()
                || database.isRoomNumberAvailable(roomNumber, filterCheckIn, filterCheckOut);
    }

    private void displayRooms() {
        roomContainer.removeAll();
        for (Room room : rooms) {
            roomContainer.add(createRoomCard(room));
            roomContainer.add(Box.createVerticalStrut(12));
        }
        roomContainer.revalidate();
        roomContainer.repaint();
    }

    private JPanel createRoomCard(Room room) {
        boolean hasRoomNumbers = !room.getRoomNumbers().isEmpty();
        boolean expanded = expandedRoomTypes.contains(room.getName());
        boolean datesSelected = hasValidStayDates();

        JPanel card = new JPanel(new BorderLayout(12, 10));
        card.setBackground(CARD_BG);

        boolean selected = room.getRoomNumbers().stream().anyMatch(selectedRoomNumbers::contains);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? NAVY : CARD_BORDER, selected ? 2 : 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel name = new JLabel(room.getName());
        name.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        name.setForeground(BLACK);

        JLabel rating = new JLabel(
                "<html><div style='text-align:right'><b>&#9733; 4.9</b><br>"
                        + "<span>128 sample reviews &middot; demo</span></div></html>"
        );
        rating.setOpaque(true);
        rating.setBackground(new Color(239, 247, 255));
        rating.setForeground(BLACK);
        rating.setHorizontalAlignment(SwingConstants.RIGHT);
        rating.setToolTipText("Illustrative demo values, not verified guest reviews");
        rating.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(3, 7, 3, 7)
        ));

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        titleRow.add(name, BorderLayout.WEST);
        titleRow.add(rating, BorderLayout.EAST);

        JPanel info = new JPanel(new GridLayout(2, 2, 10, 2));
        info.setOpaque(false);
        for (String text : new String[]{
                room.getBedType(),
                room.getCapacity(),
                room.getRoomSize(),
                String.format("%.2f / night", room.getPricePerNight())
        }) {
            JLabel label = new JLabel(text);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setForeground(BLACK);
            info.add(label);
        }

        JLabel description = new JLabel("<html>" + room.getDescription() + "</html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(BLACK);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(titleRow);
        details.add(Box.createVerticalStrut(4));
        details.add(info);
        details.add(Box.createVerticalStrut(5));
        details.add(description);

        int availableCount = 0;
        if (hasRoomNumbers && datesSelected) {
            for (int roomNumber : room.getRoomNumbers()) {
                if (isRoomNumberAvailable(roomNumber)) {
                    availableCount++;
                }
            }
        }

        RoomImageProxy imageProxy = RoomImageProxy.forRoom(room.getName());
        JButton mainImage = imageProxy.createMainImageButton();
        JPanel imagePanel = new JPanel(new GridBagLayout());
        imagePanel.setOpaque(false);
        imagePanel.add(mainImage, new GridBagConstraints());

        JPanel cardContent = new JPanel(new BorderLayout(12, 0));
        cardContent.setOpaque(false);
        cardContent.add(imagePanel, BorderLayout.WEST);
        cardContent.add(details, BorderLayout.CENTER);

        JPanel cardBody = new JPanel(new BorderLayout(0, 8));
        cardBody.setOpaque(false);
        cardBody.add(cardContent, BorderLayout.CENTER);

        int expandedPanelHeight = 0;
        if (expanded && hasRoomNumbers) {
            JPanel roomChoices = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            roomChoices.setOpaque(false);

            if (!datesSelected) {
                JLabel chooseDatesPrompt = new JLabel("Choose your stay dates to see room availability.");
                chooseDatesPrompt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                chooseDatesPrompt.setForeground(BLACK);
                roomChoices.add(chooseDatesPrompt);
            } else {
                for (int roomNumber : room.getRoomNumbers()) {
                    boolean available = isRoomNumberAvailable(roomNumber);
                    roomChoices.add(createRoomNumberToggle(roomNumber, available));
                }
            }

            JLabel floorLabel = new JLabel("Floor 1 rooms:");
            floorLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            floorLabel.setForeground(BLACK);

            JPanel choicesPanel = new JPanel(new BorderLayout(8, 0));
            choicesPanel.setOpaque(false);
            choicesPanel.add(floorLabel, BorderLayout.WEST);
            choicesPanel.add(roomChoices, BorderLayout.CENTER);
            choicesPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
            cardBody.add(choicesPanel, BorderLayout.SOUTH);
            expandedPanelHeight = choicesPanel.getPreferredSize().height + 8;
        }

        card.add(cardBody, BorderLayout.CENTER);

        boolean canSelect = hasRoomNumbers && datesSelected && availableCount > 0;
        String status;
        Color statusColor;

        if (!hasRoomNumbers) {
            status = "Unavailable";
            statusColor = RED;
        } else if (!datesSelected) {
            status = "Select dates to check availability";
            statusColor = BLACK;
        } else if (canSelect) {
            status = String.format("Available (%d left)", availableCount);
            statusColor = GREEN;
        } else {
            status = "Unavailable (0 left)";
            statusColor = RED;
        }

        JLabel statusLabel = new JLabel(status);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(statusColor);

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.add(statusLabel, BorderLayout.WEST);

        if (hasRoomNumbers) {
            JButton chooseRoomButton = new JButton(expanded ? "Hide rooms" : "Choose room");
            chooseRoomButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chooseRoomButton.setBackground(NAVY);
            chooseRoomButton.setForeground(WHITE);
            chooseRoomButton.setFocusPainted(false);
            chooseRoomButton.addActionListener(event -> {
                if (expanded) {
                    expandedRoomTypes.remove(room.getName());
                } else {
                    expandedRoomTypes.add(room.getName());
                }
                displayRooms();
            });
            footer.add(chooseRoomButton, BorderLayout.EAST);
        }

        card.add(footer, BorderLayout.SOUTH);

        int cardHeight = Math.max(
                205,
                details.getPreferredSize().height + expandedPanelHeight + 78
        );
        card.setPreferredSize(new Dimension(500, cardHeight));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardHeight));
        card.setMinimumSize(new Dimension(0, cardHeight));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JToggleButton createRoomNumberToggle(int roomNumber, boolean available) {
        String roomNumberText = available
                ? String.valueOf(roomNumber)
                : "<html><strike>" + roomNumber + "</strike></html>";

        JToggleButton toggle = new JToggleButton(roomNumberText);
        toggle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        toggle.setEnabled(available);
        toggle.setSelected(selectedRoomNumbers.contains(roomNumber));
        toggle.setToolTipText(available
                ? "Click to select or deselect this room"
                : "Booked for the selected dates");
        toggle.setBackground(!available ? RED_BG
                : toggle.isSelected() ? NAVY : GREEN_BG);
        toggle.setForeground(!available ? RED
                : toggle.isSelected() ? WHITE : GREEN);
        toggle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(!available ? RED
                        : toggle.isSelected() ? NAVY : GREEN, 1),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        toggle.setFocusPainted(false);

        toggle.addActionListener(event -> {
            if (!isRoomNumberAvailable(roomNumber)) {
                refreshAvailability(filterCheckIn, filterCheckOut);
                return;
            }
            if (toggle.isSelected()) {
                selectedRoomNumbers.add(roomNumber);
            } else {
                selectedRoomNumbers.remove(roomNumber);
            }
            displayRooms();
            fireSelectionChanged();
        });

        return toggle;
    }

    private void fireSelectionChanged() {
        if (onSelectionChanged != null) {
            onSelectionChanged.run();
        }
    }

    public List<SelectedRoom> getSelectedRooms() {
        List<SelectedRoom> result = new ArrayList<>();
        for (Room room : rooms) {
            for (int roomNumber : room.getRoomNumbers()) {
                if (selectedRoomNumbers.contains(roomNumber)) {
                    result.add(new SelectedRoom(room, roomNumber));
                }
            }
        }
        return List.copyOf(result);
    }

    public double getSelectedNightlyRate() {
        return getSelectedRooms().stream()
                .mapToDouble(selection -> selection.getRoom().getPricePerNight())
                .sum();
    }

    public String getSelectionSummary() {
        List<String> descriptions = new ArrayList<>();
        for (SelectedRoom selection : getSelectedRooms()) {
            descriptions.add(selection.getRoom().getName() + " #" + selection.getRoomNumber());
        }
        return String.join(", ", descriptions);
    }

    public void clearSelection() {
        selectedRoomNumbers.clear();
        displayRooms();
        fireSelectionChanged();
    }

    public Room getSelectedRoom() {
        List<SelectedRoom> selected = getSelectedRooms();
        return selected.isEmpty() ? null : selected.get(0).getRoom();
    }

    public void setOnSelectionChanged(Runnable onSelectionChanged) {
        this.onSelectionChanged = onSelectionChanged;
    }

    public JPanel getRootPanel() {
        return rootPanel;
    }

    public void setTotalText(String text) {
        jlPrice.setText(text);
    }

    public String getTotalText() {
        return jlPrice == null ? "" : jlPrice.getText();
    }

    public JPanel getCalendarPnl() {
        return calendarPnl;
    }

    public JPanel getTotalPnl() {
        return totalPnl;
    }

    public void setOnBookClicked(Runnable onBookClicked) {
        this.onBookClicked = onBookClicked;
    }

    public void addRoom(Room room) {
        rooms.add(room);
        displayRooms();
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
        selectedRoomNumbers.removeAll(room.getRoomNumbers());
        expandedRoomTypes.remove(room.getName());
        displayRooms();
    }

    private static final class RoomCardContainer extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 44;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 176;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}