package reservation.room;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.function.Consumer;

public class RoomListPanel {
    private static final Color BG_CHARCOAL = Color.decode("#343739");
    private static final Color CALENDAR_BG = Color.decode("#484c50");
    private static final Color ROOM_CARD_BACKGROUND = new Color(220, 239, 250);
    private static final Color ROOM_CARD_BORDER = new Color(144, 185, 210);
    private static final Color NAVY_ACCENT = Color.decode("#003d7f");
    private static final Color SKY_ACCENT = Color.decode("#96c6fa");
    private static final Color WHITE_SURFACE = Color.decode("#ffffff");
    private static final Color INK_BLACK = Color.decode("#000000");

    // GUI Designer components
    private JPanel rootPanel;
    private JPanel headerPanel;
    private JLabel titleLabel;
    private JScrollPane roomScrollPane;
    private JPanel roomContainer;
    private JButton BOOKButton;
    private JPanel calendarPnl;
    private JPanel totalPnl;
    private JLabel jlPrice;

    // Stores all hotel rooms
    private ArrayList<Room> rooms = new ArrayList<>();

    // The room the user last selected (null until one is chosen)
    private Room selectedRoom;

    // Callback triggered when a user clicks "Select" on an available room
    private Consumer<Room> onRoomSelected;

    // Constructor
    public RoomListPanel() {
        initializeComponents();

        // Arrange room cards vertically
        roomContainer.setLayout(
                new BoxLayout(roomContainer, BoxLayout.Y_AXIS)
        );

        roomContainer.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        // Scroll settings
        roomScrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        roomScrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        roomScrollPane.getVerticalScrollBar().setUnitIncrement(44);
        roomScrollPane.getVerticalScrollBar().setBlockIncrement(176);
        roomScrollPane.getViewport().setScrollMode(JViewport.BLIT_SCROLL_MODE);

        // Load and display rooms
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

    // Set what happens in Main when a room is selected (e.g., update the calendar price)
    public void setOnRoomSelected(Consumer<Room> onRoomSelected) {
        this.onRoomSelected = onRoomSelected;
    }

    // The room the user last selected, or null
    public Room getSelectedRoom() {
        return selectedRoom;
    }

    public void setTotalText(String text) {
        jlPrice.setText(text);
    }

    // Add hotel rooms (last argument of each is the placeholder price per night)
    private void loadRooms() {

        rooms.add(new Room(
                "Veldorra King",
                "1 King Size Bed",
                "2 pax",
                "35 sqm",
                "Room with one king-sized bed and views of Tempest.",
                true,
                3500.0
        ));

        rooms.add(new Room(
                "Rigurd Deluxe",
                "2 Queen Size Beds",
                "4 pax",
                "45 sqm",
                "Spacious room with two queen-sized beds.",
                true,
                5000.0
        ));

        rooms.add(new Room(
                "Diablo Twin",
                "1 Twin bed",
                "2 pax",
                "50 sqm",
                "Spacious room with two queen-sized beds.",
                true,
                4500.0
        ));

        rooms.add(new Room(
                "Rimuru Suite",
                "1 King Size Bed",
                "2 pax",
                "60 sqm",
                "Luxury suite with a spacious living area.",
                false,
                9000.0
        ));

        rooms.add(new Room(
                "KNF Presidential",
                "1 Kurt Sized Bed",
                "50 pax",
                "900 sqm",
                "Premium accommodation with 1 discord server per square meter.",
                false,
                50000.0
        ));
    }

    // Generate all room cards
    private void displayRooms() {

        roomContainer.removeAll();

        for (Room room : rooms) {

            JPanel card = createRoomCard(room);

            roomContainer.add(card);

            roomContainer.add(
                    Box.createVerticalStrut(12)
            );
        }

        roomContainer.revalidate();
        roomContainer.repaint();
    }

    // Generate an individual room card
    private JPanel createRoomCard(Room room) {

        // Main card
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setOpaque(true);
        card.setBackground(ROOM_CARD_BACKGROUND);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ROOM_CARD_BORDER, 1),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                )
        );

        // Room details and gallery
        JLabel nameLabel = new JLabel(room.getName());
        nameLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        nameLabel.setForeground(INK_BLACK);

        JLabel ratingBadge = new JLabel(
                "<html><div style='text-align:right'><b>&#9733; 4.9</b><br>"
                        + "<span>128 sample reviews &middot; demo</span></div></html>"
        );
        ratingBadge.setForeground(INK_BLACK);
        ratingBadge.setHorizontalAlignment(SwingConstants.RIGHT);
        ratingBadge.setOpaque(true);
        ratingBadge.setBackground(new Color(239, 247, 255));
        ratingBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROOM_CARD_BORDER),
                BorderFactory.createEmptyBorder(3, 7, 3, 7)
        ));
        ratingBadge.setToolTipText("Illustrative demo values, not verified guest reviews");
        ratingBadge.getAccessibleContext().setAccessibleName(
                "Sample rating 4.9; 128 sample reviews; illustrative demo data"
        );

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        titleRow.add(nameLabel, BorderLayout.WEST);
        titleRow.add(ratingBadge, BorderLayout.EAST);

        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 2));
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

        RoomImageProxy imageProxy = RoomImageProxy.forRoom(room.getName());
        int detailsWidth = 315;
        JTextArea description = new JTextArea(room.getDescription());
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(INK_BLACK);
        description.setOpaque(false);
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(BorderFactory.createEmptyBorder());
        FontMetrics descriptionMetrics = description.getFontMetrics(description.getFont());
        int descriptionLines = countWrappedLines(room.getDescription(), descriptionMetrics, detailsWidth);
        int descriptionHeight = Math.max(descriptionMetrics.getHeight(), descriptionLines * descriptionMetrics.getHeight());
        description.setPreferredSize(new Dimension(detailsWidth, descriptionHeight));
        description.setMinimumSize(new Dimension(0, descriptionHeight));
        description.setMaximumSize(new Dimension(Integer.MAX_VALUE, descriptionHeight));
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, titleRow.getPreferredSize().height));
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, infoPanel.getPreferredSize().height));

        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsPanel.add(titleRow);
        detailsPanel.add(Box.createVerticalStrut(3));
        detailsPanel.add(infoPanel);
        detailsPanel.add(Box.createVerticalStrut(5));
        detailsPanel.add(description);

        JPanel extraImages = imageProxy.createThumbnailGallery();
        extraImages.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (imageProxy.hasExtraImages()) {
            extraImages.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, extraImages.getPreferredSize().height)
            );
            detailsPanel.add(Box.createVerticalStrut(5));
            detailsPanel.add(extraImages);
        }

        JPanel cardContent = new JPanel(new BorderLayout(12, 0));
        cardContent.setOpaque(false);
        JButton mainImage = imageProxy.createMainImageButton();
        JPanel mainImagePanel = new JPanel(new GridBagLayout());
        mainImagePanel.setOpaque(false);
        mainImagePanel.add(mainImage, new GridBagConstraints());
        cardContent.add(mainImagePanel, BorderLayout.WEST);
        cardContent.add(detailsPanel, BorderLayout.CENTER);
        card.add(cardContent, BorderLayout.CENTER);

        // Availability and button
        JPanel bottomPanel = new JPanel(
                new BorderLayout()
        );
        bottomPanel.setOpaque(false);

        JLabel availabilityLabel = new JLabel(
                room.isAvailable() ? "Available" : "Unavailable"
        );
        availabilityLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton selectButton = new JButton("Select");
        selectButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectButton.setBackground(NAVY_ACCENT);
        selectButton.setForeground(WHITE_SURFACE);
        selectButton.setFocusPainted(false);

        selectButton.setEnabled(room.isAvailable());

        if (room.isAvailable()) {

            availabilityLabel.setForeground(
                    new Color(30, 150, 80)
            );

        } else {

            availabilityLabel.setForeground(Color.RED);

        }

        // Select button action
        selectButton.addActionListener(e -> {

            selectedRoom = room;

            JOptionPane.showMessageDialog(
                    rootPanel,
                    "You selected: " + room.getName()
            );

            if (onRoomSelected != null) {
                onRoomSelected.accept(room);
            }

        });

        bottomPanel.add(
                availabilityLabel,
                BorderLayout.WEST
        );

        bottomPanel.add(
                selectButton,
                BorderLayout.EAST
        );

        card.add(bottomPanel, BorderLayout.SOUTH);

        int cardHeight = Math.max(205, detailsPanel.getPreferredSize().height + 78);
        card.setPreferredSize(new Dimension(500, cardHeight));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, cardHeight));
        card.setMinimumSize(new Dimension(0, cardHeight));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        return card;
    }

    private static int countWrappedLines(String text, FontMetrics metrics, int width) {
        int lines = 1;
        int lineWidth = 0;
        for (String word : text.split("\\s+")) {
            int wordWidth = metrics.stringWidth(word);
            int separatorWidth = lineWidth == 0 ? 0 : metrics.charWidth(' ');
            if (lineWidth > 0 && lineWidth + separatorWidth + wordWidth > width) {
                lines++;
                lineWidth = wordWidth;
            } else {
                lineWidth += separatorWidth + wordWidth;
            }
        }
        return lines;
    }

    // Return the main panel
    public JPanel getRootPanel() {
        return rootPanel;
    }

    // Add a new room dynamically
    public void addRoom(Room room) {

        rooms.add(room);

        displayRooms();
    }

    // Remove a room dynamically
    public void removeRoom(Room room) {

        rooms.remove(room);

        if (room == selectedRoom) {
            selectedRoom = null;
        }

        displayRooms();
    }

    // Inside RoomListPanel
    private Runnable onBookClicked;

    public void setOnBookClicked(Runnable onBookClicked) {
        this.onBookClicked = onBookClicked;
    }

    public String getTotalText() {
        return jlPrice != null ? jlPrice.getText() : "";
    }

    public JPanel getCalendarPnl() { return calendarPnl;}
    public JPanel getTotalPnl() { return totalPnl;}

}
