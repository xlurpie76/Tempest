package reservation.room;

import reservation.booking.RoomSelection;
import reservation.persistence.DemoAvailabilitySchedule;
import reservation.persistence.ReservationDatabase;
import reservation.persistence.RoomInventory;
import reservation.shared_designcomponents.CurrencyFormatter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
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
    private static final Dimension ROOM_TOGGLE_SIZE = new Dimension(44, 30);
    private static final Map<String, DemoRating> DEMO_RATINGS = Map.of(
            "Veldorra King", new DemoRating("4.9", 128),
            "Rigurd Deluxe", new DemoRating("4.8", 96),
            "Diablo Twin", new DemoRating("4.7", 74),
            "Rimuru Suite", new DemoRating("5.0", 212),
            "KNF Presidential", new DemoRating("4.6", 53)
    );

    private final List<Room> rooms = new ArrayList<>();
    private final Set<Integer> selectedRoomNumbers = new LinkedHashSet<>();
    private final Set<String> expandedRoomTypes = new HashSet<>();
    private final Map<Room, RoomCardView> roomCardViews = new LinkedHashMap<>();
    private final Set<Integer> availableRoomNumbers = new HashSet<>();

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

    private record DemoRating(String score, int reviewCount) {
    }

    private static final class RatingStarIcon implements Icon {
        private static final int SIZE = 12;
        private static final Color COLOR = new Color(190, 133, 18);

        private final Shape star;

        private RatingStarIcon() {
            Path2D.Double path = new Path2D.Double();
            double center = SIZE / 2.0;
            for (int point = 0; point < 10; point++) {
                double angle = -Math.PI / 2 + point * Math.PI / 5;
                double radius = point % 2 == 0 ? 5.5 : 2.4;
                double x = center + Math.cos(angle) * radius;
                double y = center + Math.sin(angle) * radius;
                if (point == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.closePath();
            star = path;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(x, y);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(COLOR);
                g.fill(star);
            } finally {
                g.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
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

        rootPanel.add(content, BorderLayout.CENTER);
    }

    private void loadRooms() {
        rooms.add(new Room("Veldorra King", "1 King Size Bed", "2 pax", "25 sqm",
                "Room with one king-sized bed and views of Tempest.", true, 3500.0,
                RoomInventory.getRoomNumbers("Veldorra King")));
        rooms.add(new Room("Rigurd Deluxe", "2 Queen Size Beds", "4 pax", "45 sqm",
                "Spacious room with two queen-sized beds.", true, 5000.0,
                RoomInventory.getRoomNumbers("Rigurd Deluxe")));
        rooms.add(new Room("Diablo Twin", "1 Twin bed", "2 pax", "50 sqm",
                "Spacious twin accommodation on Floor 1.", true, 4500.0,
                RoomInventory.getRoomNumbers("Diablo Twin")));
        rooms.add(new Room("Rimuru Suite", "1 King Size Bed", "2 pax", "60 sqm",
                "Luxury suite with a spacious living area.", true, 9000.0,
                RoomInventory.getRoomNumbers("Rimuru Suite")));
        rooms.add(new Room("KNF Presidential", "1 Kurt Sized Bed", "50 pax", "900 sqm",
                "Premium accommodation with 1 discord server per square meter.",
                true, 50000.0, RoomInventory.getRoomNumbers("KNF Presidential")));
    }

    public void setDatabase(ReservationDatabase database) {
        this.database = database;
        refreshAvailability(filterCheckIn, filterCheckOut);
    }

    public void refreshAvailability(LocalDate checkIn, LocalDate checkOut) {
        filterCheckIn = checkIn;
        filterCheckOut = checkOut;
        availableRoomNumbers.clear();

        if (hasValidStayDates()) {
            for (Room room : rooms) {
                int availableCount = 0;
                for (int roomNumber : room.getRoomNumbers()) {
                    if (isRoomAvailableForDates(roomNumber)) {
                        availableRoomNumbers.add(roomNumber);
                        availableCount++;
                    } else {
                        selectedRoomNumbers.remove(roomNumber);
                    }
                }
                room.setAvailable(availableCount > 0);
            }
        } else {
            for (Room room : rooms) {
                room.setAvailable(!room.getRoomNumbers().isEmpty());
            }
        }

        updateRoomCards();
    }

    private boolean hasValidStayDates() {
        return filterCheckIn != null
                && filterCheckOut != null
                && !filterCheckOut.isBefore(filterCheckIn);
    }

    private boolean isRoomNumberAvailable(int roomNumber) {
        return !hasValidStayDates() || availableRoomNumbers.contains(roomNumber);
    }

    private boolean isRoomAvailableForDates(int roomNumber) {
        return database == null
                ? DemoAvailabilitySchedule.isRoomAvailableForStay(
                        roomNumber, filterCheckIn, filterCheckOut)
                : database.isRoomNumberAvailable(roomNumber, filterCheckIn, filterCheckOut);
    }

    private void displayRooms() {
        Set<Room> currentRooms = new HashSet<>(rooms);
        roomCardViews.keySet().removeIf(room -> !currentRooms.contains(room));
        roomContainer.removeAll();
        for (Room room : rooms) {
            RoomCardView view = roomCardViews.computeIfAbsent(room, this::createRoomCard);
            roomContainer.add(view.card);
            roomContainer.add(Box.createVerticalStrut(12));
        }
        updateRoomCards();
        roomContainer.revalidate();
        roomContainer.repaint();
    }

    private RoomCardView createRoomCard(Room room) {
        boolean hasRoomNumbers = !room.getRoomNumbers().isEmpty();

        JPanel card = new JPanel(new BorderLayout(12, 10));
        card.setBackground(CARD_BG);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel name = new JLabel(room.getName());
        name.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        name.setForeground(BLACK);

        DemoRating demoRating = DEMO_RATINGS.get(room.getName());
        if (demoRating == null) {
            throw new IllegalStateException("Missing demo rating for room: " + room.getName());
        }
        JPanel rating = new JPanel();
        rating.setLayout(new BoxLayout(rating, BoxLayout.Y_AXIS));
        rating.setOpaque(true);
        rating.setBackground(new Color(239, 247, 255));
        rating.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(2, 7, 2, 7)
        ));
        rating.setToolTipText("Mock rating and review count; not based on verified guest reviews.");
        rating.getAccessibleContext().setAccessibleDescription(
                "Mock rating and review count; not based on verified guest reviews."
        );
        JLabel score = new JLabel(demoRating.score(), new RatingStarIcon(), SwingConstants.LEFT);
        score.setFont(new Font("Segoe UI", Font.BOLD, 12));
        score.setForeground(NAVY);
        score.setAlignmentX(Component.CENTER_ALIGNMENT);
        score.getAccessibleContext().setAccessibleName("Rating " + demoRating.score() + " out of 5");
        rating.add(score);
        JLabel reviewCount = new JLabel(demoRating.reviewCount() + " reviews");
        reviewCount.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        reviewCount.setForeground(new Color(65, 91, 120));
        reviewCount.setAlignmentX(Component.CENTER_ALIGNMENT);
        rating.add(reviewCount);

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        titleRow.add(name, BorderLayout.WEST);
        JPanel ratingContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        ratingContainer.setOpaque(false);
        ratingContainer.add(rating);
        titleRow.add(ratingContainer, BorderLayout.EAST);

        JPanel info = new JPanel(new GridLayout(2, 2, 10, 0));
        info.setOpaque(false);
        for (String text : new String[]{
                room.getBedType(),
                room.getCapacity(),
                room.getRoomSize(),
                CurrencyFormatter.formatPeso(room.getPricePerNight()) + " / night"
        }) {
            JLabel label = new JLabel(text);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            label.setForeground(BLACK);
            info.add(label);
        }

        JTextArea description = new WrappingDescription(room.getDescription());
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(BLACK);
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);
        description.setBorder(null);

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);
        details.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, titleRow.getPreferredSize().height));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, info.getPreferredSize().height));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(titleRow);
        details.add(Box.createVerticalGlue());
        details.add(info);
        details.add(Box.createVerticalGlue());
        details.add(description);

        RoomImageComponent image = new RoomImageComponent(room.getName());
        JButton mainImage = image.createMainImageButton();
        int imageHeight = mainImage.getPreferredSize().height;
        Dimension preferredDetailsSize = details.getPreferredSize();
        details.setPreferredSize(new Dimension(preferredDetailsSize.width, imageHeight));
        details.setMinimumSize(new Dimension(0, imageHeight));
        details.setMaximumSize(new Dimension(Integer.MAX_VALUE, imageHeight));
        JPanel imagePanel = new JPanel(new GridBagLayout());
        imagePanel.setOpaque(false);
        imagePanel.add(mainImage, new GridBagConstraints());

        JPanel cardContent = new JPanel(new GridBagLayout());
        cardContent.setOpaque(false);
        GridBagConstraints imageConstraints = new GridBagConstraints();
        imageConstraints.gridx = 0;
        imageConstraints.gridy = 0;
        imageConstraints.anchor = GridBagConstraints.WEST;
        imageConstraints.fill = GridBagConstraints.VERTICAL;
        cardContent.add(imagePanel, imageConstraints);
        GridBagConstraints detailsConstraints = new GridBagConstraints();
        detailsConstraints.gridx = 1;
        detailsConstraints.gridy = 0;
        detailsConstraints.weightx = 1;
        detailsConstraints.anchor = GridBagConstraints.WEST;
        detailsConstraints.fill = GridBagConstraints.HORIZONTAL;
        detailsConstraints.insets = new Insets(0, 12, 0, 0);
        cardContent.add(details, detailsConstraints);

        JPanel cardBody = new JPanel(new BorderLayout(0, 8));
        cardBody.setOpaque(false);
        cardBody.add(cardContent, BorderLayout.CENTER);

        JPanel roomChoices = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        roomChoices.setOpaque(false);
        JLabel chooseDatesPrompt = new JLabel("Choose your stay dates to see room availability.");
        chooseDatesPrompt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chooseDatesPrompt.setForeground(BLACK);
        roomChoices.add(chooseDatesPrompt);
        Map<Integer, JToggleButton> roomToggles = new LinkedHashMap<>();
        for (int roomNumber : room.getRoomNumbers()) {
            JToggleButton toggle = createRoomNumberToggle(roomNumber);
            roomToggles.put(roomNumber, toggle);
            roomChoices.add(toggle);
        }
        int choicesHeight = Math.max(chooseDatesPrompt.getPreferredSize().height,
                roomToggles.values().stream().mapToInt(toggle -> toggle.getPreferredSize().height)
                        .max().orElse(0)) + 4;
        roomChoices.setPreferredSize(new Dimension(1, choicesHeight));
        roomChoices.setMinimumSize(new Dimension(0, choicesHeight));
        roomChoices.setMaximumSize(new Dimension(Integer.MAX_VALUE, choicesHeight));

        JLabel floorLabel = new JLabel("Floor 1 rooms:");
        floorLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        floorLabel.setForeground(BLACK);

        JPanel choicesPanel = new JPanel(new BorderLayout(8, 0));
        choicesPanel.setOpaque(false);
        choicesPanel.add(floorLabel, BorderLayout.WEST);
        choicesPanel.add(roomChoices, BorderLayout.CENTER);
        choicesPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        cardBody.add(choicesPanel, BorderLayout.SOUTH);

        card.add(cardBody, BorderLayout.CENTER);

        JLabel statusLabel = new JLabel();
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.add(statusLabel, BorderLayout.WEST);

        JButton roomActionButton = new JButton();
        roomActionButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roomActionButton.setBackground(hasRoomNumbers ? NAVY : new Color(87, 101, 118));
        roomActionButton.setForeground(WHITE);
        roomActionButton.setFocusPainted(false);
        JButton roomButtonSizeReference = new JButton("Choose room");
        roomButtonSizeReference.setFont(roomActionButton.getFont());
        roomActionButton.setPreferredSize(roomButtonSizeReference.getPreferredSize());
        roomActionButton.setEnabled(hasRoomNumbers);
        if (hasRoomNumbers) {
            roomActionButton.setToolTipText("Show or hide the rooms in this room type.");
            roomActionButton.addActionListener(event -> {
                if (expandedRoomTypes.contains(room.getName())) {
                    expandedRoomTypes.remove(room.getName());
                } else {
                    expandedRoomTypes.add(room.getName());
                }
                updateRoomCards();
            });
        } else {
            roomActionButton.setToolTipText("No room numbers are assigned to this room type.");
        }
        footer.add(roomActionButton, BorderLayout.EAST);

        card.add(footer, BorderLayout.SOUTH);

        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoomCardView view = new RoomCardView(room, card, statusLabel, roomActionButton,
                choicesPanel, chooseDatesPrompt, roomToggles,
                details.getPreferredSize().height + 78);
        updateRoomCard(view);
        return view;
    }

    private JToggleButton createRoomNumberToggle(int roomNumber) {
        JToggleButton toggle = new JToggleButton();
        toggle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        toggle.setFocusPainted(false);
        toggle.setMargin(new Insets(3, 2, 3, 2));
        toggle.setPreferredSize(ROOM_TOGGLE_SIZE);
        toggle.setMinimumSize(ROOM_TOGGLE_SIZE);
        toggle.setMaximumSize(ROOM_TOGGLE_SIZE);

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
            updateRoomCards();
            fireSelectionChanged();
        });

        return toggle;
    }

    private void updateRoomCards() {
        for (RoomCardView view : roomCardViews.values()) {
            updateRoomCard(view);
        }
        roomContainer.revalidate();
        roomContainer.repaint();
    }

    private void updateRoomCard(RoomCardView view) {
        Room room = view.room;
        boolean hasRoomNumbers = !room.getRoomNumbers().isEmpty();
        boolean datesSelected = hasValidStayDates();
        int availableCount = (int) room.getRoomNumbers().stream()
                .filter(this::isRoomNumberAvailable)
                .count();

        if (!hasRoomNumbers) {
            view.statusLabel.setText("Unavailable");
            view.statusLabel.setForeground(RED);
        } else if (!datesSelected) {
            view.statusLabel.setText("Select dates to check availability");
            view.statusLabel.setForeground(BLACK);
        } else if (availableCount > 0) {
            view.statusLabel.setText(String.format("Available (%d left)", availableCount));
            view.statusLabel.setForeground(GREEN);
        } else {
            view.statusLabel.setText("Unavailable (0 left)");
            view.statusLabel.setForeground(RED);
        }

        boolean expanded = expandedRoomTypes.contains(room.getName());
        view.roomActionButton.setText(hasRoomNumbers
                ? expanded ? "Hide rooms" : "Choose room"
                : "Unavailable");
        view.choicesPanel.setVisible(expanded && hasRoomNumbers);
        view.chooseDatesPrompt.setVisible(!datesSelected);
        for (Map.Entry<Integer, JToggleButton> entry : view.roomToggles.entrySet()) {
            int roomNumber = entry.getKey();
            JToggleButton toggle = entry.getValue();
            boolean available = isRoomNumberAvailable(roomNumber);
            boolean selected = selectedRoomNumbers.contains(roomNumber);
            toggle.setVisible(datesSelected);
            toggle.setText(available
                    ? String.valueOf(roomNumber)
                    : "<html><strike>" + roomNumber + "</strike></html>");
            toggle.setEnabled(datesSelected && available);
            toggle.setSelected(selected);
            toggle.setToolTipText(available
                    ? "Click to select or deselect this room"
                    : "Unavailable for the selected dates");
            toggle.setBackground(!available ? RED_BG : selected ? NAVY : GREEN_BG);
            toggle.setForeground(!available ? RED : selected ? WHITE : GREEN);
            toggle.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(!available ? RED
                            : selected ? NAVY : GREEN, 1),
                            BorderFactory.createEmptyBorder(3, 4, 3, 4)
            ));
        }

        boolean selected = room.getRoomNumbers().stream().anyMatch(selectedRoomNumbers::contains);
        view.card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? NAVY : CARD_BORDER, selected ? 2 : 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        int expandedPanelHeight = expanded && hasRoomNumbers
                ? view.choicesPanel.getPreferredSize().height + 8
                : 0;
        int cardHeight = Math.max(205, view.baseCardHeight + expandedPanelHeight);
        view.card.setPreferredSize(new Dimension(500, cardHeight));
        view.card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardHeight));
        view.card.setMinimumSize(new Dimension(0, cardHeight));
        view.card.revalidate();
    }

    private static final class RoomCardView {
        private final Room room;
        private final JPanel card;
        private final JLabel statusLabel;
        private final JButton roomActionButton;
        private final JPanel choicesPanel;
        private final JLabel chooseDatesPrompt;
        private final Map<Integer, JToggleButton> roomToggles;
        private final int baseCardHeight;

        private RoomCardView(Room room, JPanel card, JLabel statusLabel, JButton roomActionButton,
                JPanel choicesPanel, JLabel chooseDatesPrompt,
                Map<Integer, JToggleButton> roomToggles, int baseCardHeight) {
            this.room = room;
            this.card = card;
            this.statusLabel = statusLabel;
            this.roomActionButton = roomActionButton;
            this.choicesPanel = choicesPanel;
            this.chooseDatesPrompt = chooseDatesPrompt;
            this.roomToggles = roomToggles;
            this.baseCardHeight = baseCardHeight;
        }
    }

    private void fireSelectionChanged() {
        if (onSelectionChanged != null) {
            onSelectionChanged.run();
        }
    }

    public List<RoomSelection> getSelectedRooms() {
        List<RoomSelection> result = new ArrayList<>();
        for (Room room : rooms) {
            for (int roomNumber : room.getRoomNumbers()) {
                if (selectedRoomNumbers.contains(roomNumber)) {
                    result.add(new RoomSelection(room, roomNumber));
                }
            }
        }
        return List.copyOf(result);
    }

    public double getSelectedNightlyRate() {
        return getSelectedRooms().stream()
                .mapToDouble(selection -> selection.room().getPricePerNight())
                .sum();
    }

    public String getSelectionSummary() {
        List<String> descriptions = new ArrayList<>();
        for (RoomSelection selection : getSelectedRooms()) {
            descriptions.add(selection.room().getName() + " #" + selection.roomNumber());
        }
        return String.join(", ", descriptions);
    }

    public void clearSelection() {
        selectedRoomNumbers.clear();
        updateRoomCards();
        fireSelectionChanged();
    }

    public Room getSelectedRoom() {
        List<RoomSelection> selected = getSelectedRooms();
        return selected.isEmpty() ? null : selected.get(0).room();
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
        roomCardViews.remove(room);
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

    private static final class WrappingDescription extends JTextArea {
        private static final int DEFAULT_WRAP_WIDTH = 360;

        private WrappingDescription(String text) {
            super(text);
            setRows(1);
            setColumns(1);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension preferredSize = super.getPreferredSize();
            int width = DEFAULT_WRAP_WIDTH;
            Container parent = getParent();
            if (parent != null && parent.getWidth() > 0) {
                Insets insets = parent.getInsets();
                width = Math.max(1, parent.getWidth() - insets.left - insets.right);
            }
            FontMetrics metrics = getFontMetrics(getFont());
            preferredSize.height = wrappedLineCount(getText(), metrics, width) * metrics.getHeight()
                    + getInsets().top + getInsets().bottom;
            return preferredSize;
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(0, getPreferredSize().height);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        private static int wrappedLineCount(String text, FontMetrics metrics, int width) {
            int lines = 1;
            int lineWidth = 0;
            int spaceWidth = metrics.charWidth(' ');
            for (String word : text.trim().split("\\s+")) {
                int wordWidth = metrics.stringWidth(word);
                if (lineWidth > 0 && lineWidth + spaceWidth + wordWidth > width) {
                    lines++;
                    lineWidth = wordWidth;
                } else {
                    lineWidth += (lineWidth == 0 ? 0 : spaceWidth) + wordWidth;
                }
            }
            return lines;
        }
    }
}