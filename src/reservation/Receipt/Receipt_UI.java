package reservation.Receipt;

import reservation.payment_details.ReservationDetails;
import reservation.shared_designcomponents.CurrencyFormatter;
import reservation.shared_designcomponents.FooterDecorator;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.*;
import javax.swing.table.*;
import javax.imageio.*;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.net.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Receipt_UI extends JFrame {
    // Set the date format and colors used by the receipt.
    private static final String UNAVAILABLE = "unavailable";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private static final Color BACKGROUND = new Color(11, 18, 32);
    private static final Color PANEL_BACKGROUND = new Color(17, 28, 46);
    private static final Color INPUT_BACKGROUND = new Color(13, 23, 38);
    private static final Color ACCENT_BLUE = new Color(56, 139, 253);
    private static final Color BORDER_COLOR = new Color(48, 63, 82);
    private static final Color TABLE_GRID_COLOR = new Color(65, 83, 106);
    private static final Color TEXT_PRIMARY = new Color(230, 237, 243);
    private static final Color TEXT_SECONDARY = new Color(139, 148, 158);
    private static final int PRICING_PANE_HEIGHT = 120;

    // These components are connected to the receipt form.
    private JPanel pnlMain;
    private JLabel HRlabel;
    private JPanel Wholepnl;
    private JPanel Hrpnl;
    private JPanel JColorBg1;
    private JLabel billToLabel;

    // These labels mark fixed sections of the receipt.
    private JLabel Namejbl;
    private JLabel contactjbl;
    private JLabel cInjlb;
    private JLabel rdjbl;
    private JLabel emjbl;
    private JLabel cOjbl;

    // These labels are filled with reservation details.
    private JLabel nmplder;
    private JLabel contactplder;
    private JLabel Emlplder;
    private JLabel rdplder;
    private JLabel chkinplder;
    private JLabel cOplder;
    private JLabel addressjbl;
    private JLabel addressplder;

    private JScrollPane pricingPane;
    private JTable PricingTable;
    private DefaultTableModel pricingTableModel;
    private JButton downloadReceiptButton;

    // Set up the receipt window.
    public Receipt_UI() {
        setTitle("Hotel Receipt");
        // Initialize the form components when the IDE-generated bindings are unavailable.
        if (pnlMain == null) {
            initializeFormComponents();
        }
        JScrollPane receiptScrollPane = new JScrollPane(
                pnlMain,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        receiptScrollPane.setWheelScrollingEnabled(true);
        receiptScrollPane.setBorder(BorderFactory.createEmptyBorder());
        receiptScrollPane.setBackground(BACKGROUND);
        receiptScrollPane.getViewport().setBackground(BACKGROUND);
        receiptScrollPane.getViewport().setScrollMode(JViewport.BLIT_SCROLL_MODE);
        receiptScrollPane.getVerticalScrollBar().setUnitIncrement(24);
        receiptScrollPane.getVerticalScrollBar().setBlockIncrement(120);
        setContentPane(new FooterDecorator(receiptScrollPane));
        initPricingTable();
        applyReceiptTheme();
        downloadReceiptButton.addActionListener(event -> chooseReceiptSavePath());
        setSize(600, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public Receipt_UI(Window owner) {
        this();
        if (owner != null) {
            setLocationRelativeTo(owner);
        }
    }

    private void initializeFormComponents() {
        pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(BACKGROUND);
        pnlMain.setPreferredSize(new Dimension(600, 560));

        Wholepnl = new JPanel(new GridBagLayout());
        Wholepnl.setBackground(PANEL_BACKGROUND);
        pnlMain.add(Wholepnl, BorderLayout.CENTER);

        Hrpnl = new JPanel(new BorderLayout(12, 0));
        Hrpnl.setOpaque(false);
        JLabel logo = new JLabel();
        URL logoUrl = Receipt_UI.class.getResource("/reservation/Receipt/Logo.png");
        if (logoUrl == null) {
            throw new IllegalStateException("Could not find the Tempest logo resource.");
        }
        Image logoImage = new ImageIcon(logoUrl).getImage()
                .getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        logo.setIcon(new ImageIcon(logoImage));
        HRlabel = new JLabel("HOTEL RECEIPT", SwingConstants.CENTER);
        Hrpnl.add(logo, BorderLayout.WEST);
        Hrpnl.add(HRlabel, BorderLayout.CENTER);

        JColorBg1 = new JPanel();
        JColorBg1.setPreferredSize(new Dimension(1, 3));
        billToLabel = new JLabel("BILL TO");

        Namejbl = new JLabel("Name");
        contactjbl = new JLabel("Contact no.");
        cInjlb = new JLabel("Check In");
        rdjbl = new JLabel("Receipt Date");
        emjbl = new JLabel("Email");
        cOjbl = new JLabel("Check out");

        nmplder = new JLabel("Placeholder");
        contactplder = new JLabel("Placeholder");
        Emlplder = new JLabel("Placeholder");
        rdplder = new JLabel("Placeholder");
        chkinplder = new JLabel("Placeholder");
        cOplder = new JLabel("Placeholder");
        addressjbl = new JLabel("Address");
        addressplder = new JLabel("Placeholder");

        PricingTable = new JTable();
        PricingTable.setAutoCreateRowSorter(true);
        pricingPane = new JScrollPane(
                PricingTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        pricingPane.setPreferredSize(new Dimension(1, PRICING_PANE_HEIGHT));

        downloadReceiptButton = new JButton("Download Receipt");
        JPanel downloadButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        downloadButtonPanel.setOpaque(false);
        downloadButtonPanel.add(downloadReceiptButton);

        addReceiptFormComponent(Hrpnl, 0, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(JColorBg1, 1, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(billToLabel, 2, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL);

        addReceiptFormComponent(Namejbl, 3, 0, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(rdjbl, 3, 2, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(nmplder, 4, 0, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(rdplder, 4, 2, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(contactjbl, 5, 0, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(cInjlb, 5, 2, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(contactplder, 6, 0, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(chkinplder, 6, 2, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(emjbl, 7, 0, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(cOjbl, 7, 2, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(Emlplder, 8, 0, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(cOplder, 8, 2, 1, 0.5, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(addressjbl, 9, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(addressplder, 10, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL);
        addReceiptFormComponent(
                pricingPane, 11, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL
        );
        addReceiptFormComponent(downloadButtonPanel, 12, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL);
        JPanel bottomSpacer = new JPanel();
        bottomSpacer.setOpaque(false);
        addReceiptFormComponent(
                bottomSpacer, 13, 0, 3, 1, 1, GridBagConstraints.VERTICAL
        );
    }

    private void addReceiptFormComponent(
            Component component,
            int row,
            int column,
            int columnSpan,
            double weightX,
            double weightY,
            int fill
    ) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = columnSpan;
        constraints.weightx = weightX;
        constraints.weighty = weightY;
        constraints.fill = fill;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(row < 2 ? 0 : 4, 8, 4, 8);
        Wholepnl.add(component, constraints);
    }

    // Provide access to the receipt panel and its reservation details.
    public JPanel getRootPanel() {
        return pnlMain;
    }

    public void setReceiptDetails(
            String fullName,
            String contactNumber,
            String email,
            LocalDate receiptDate,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        setReceiptDetails(
                fullName,
                contactNumber,
                email,
                receiptDate,
                checkInDate,
                checkOutDate,
                ""
        );
    }

    public void setReceiptDetails(
            String fullName,
            String contactNumber,
            String email,
            LocalDate receiptDate,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            String address
    ) {
        if (nmplder != null) {
            nmplder.setText(safeText(fullName));
        }
        if (contactplder != null) {
            contactplder.setText(safeText(contactNumber));
        }
        if (Emlplder != null) {
            Emlplder.setText(safeText(email));
        }
        if (rdplder != null) {
            rdplder.setText(formatDate(receiptDate != null ? receiptDate : LocalDate.now()));
        }
        if (chkinplder != null) {
            chkinplder.setText(formatDate(checkInDate));
        }
        if (cOplder != null) {
            cOplder.setText(formatDate(checkOutDate));
        }
        if (addressplder != null) {
            addressplder.setText(safeText(address));
        }
    }

    public void setReservationDetails(
            ReservationDetails reservationDetails,
            LocalDate receiptDate,
            double totalPrice
    ) {
        // Show the room type and total in the receipt window title.
        String resolvedRoom = resolveRoomName(
                reservationDetails != null ? reservationDetails.getSelectedRoomType() : null,
                totalPrice
        );
        setTitle(String.format(
                Locale.ROOT,
                "Hotel Receipt - %s (%s)",
                resolvedRoom,
                CurrencyFormatter.formatPeso(totalPrice)
        ));
    }

    public void setReservationDetails(
            ReservationDetails reservationDetails,
            String guestNameFallback,
            LocalDate receiptDate,
            double totalPrice
    ) {
        if (reservationDetails == null) {
            setReceiptDetails(guestNameFallback, "", "", receiptDate, null, null, "");
            setPricingSummary(null, totalPrice, null, null);
            return;
        }

        String guestName = reservationDetails.getGuestName();
        if (guestName.isBlank()) {
            guestName = guestNameFallback;
        }
        setReceiptDetails(
                guestName,
                reservationDetails.getGuestPhone(),
                reservationDetails.getGuestEmail(),
                receiptDate,
                reservationDetails.getCheckInDate(),
                reservationDetails.getCheckOutDate(),
                reservationDetails.getGuestAddress()
        );
        if (reservationDetails.getRoomCharges().isEmpty()) {
            setPricingSummary(
                    reservationDetails.getSelectedRoomType(),
                    totalPrice,
                    reservationDetails.getCheckInDate(),
                    reservationDetails.getCheckOutDate()
            );
        } else {
            setPricingSummary(
                    reservationDetails.getRoomCharges(),
                    reservationDetails.getCheckInDate(),
                    reservationDetails.getCheckOutDate()
            );
        }
    }

    // Let the guest save the receipt as a PDF or text file.
    private void chooseReceiptSavePath() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save receipt");
        chooser.setAcceptAllFileFilterUsed(false);
        FileNameExtensionFilter pdfFilter = new FileNameExtensionFilter("PDF files (*.pdf)", "pdf");
        FileNameExtensionFilter textFilter = new FileNameExtensionFilter("Text files (*.txt)", "txt");
        chooser.addChoosableFileFilter(pdfFilter);
        chooser.addChoosableFileFilter(textFilter);
        chooser.setFileFilter(pdfFilter);
        chooser.setSelectedFile(new File("Tempest-Hotel-Receipt.pdf"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No file was selected.",
                    "Receipt export failed",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        boolean exportPdf = chooser.getFileFilter() == pdfFilter;
        String extension = exportPdf ? ".pdf" : ".txt";
        File destination = ensureReceiptExtension(selectedFile, extension);
        try {
            if (destination.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(
                        this,
                        "Replace the existing file?",
                        "Confirm overwrite",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            ReceiptExporter.ReceiptData receipt = captureReceiptData();
            if (exportPdf) {
                ReceiptExporter.export(destination.toPath(), receipt);
            } else {
                ReceiptExporter.exportText(destination.toPath(), receipt);
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Receipt saved to:\n" + destination.getAbsolutePath(),
                    "Receipt saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | SecurityException ex) {
            String reason = ex.getMessage() == null ? ex.toString() : ex.getMessage();
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save the receipt:\n" + reason,
                    "Receipt export failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private ReceiptExporter.ReceiptData captureReceiptData() {
        List<ReceiptExporter.PricingRow> rows = new ArrayList<>();
        for (int row = 0; row < PricingTable.getRowCount(); row++) {
            rows.add(new ReceiptExporter.PricingRow(
                    getVisibleCellText(row, 0),
                    getVisibleCellText(row, 1),
                    getVisibleCellText(row, 2),
                    getVisibleCellText(row, 3)
            ));
        }

        return new ReceiptExporter.ReceiptData(
                labelText(nmplder),
                labelText(contactplder),
                labelText(Emlplder),
                labelText(rdplder),
                labelText(chkinplder),
                labelText(cOplder),
                labelText(addressplder),
                rows
        );
    }

    private String getVisibleCellText(int row, int column) {
        TableCellRenderer renderer = PricingTable.getCellRenderer(row, column);
        Component renderedCell = PricingTable.prepareRenderer(renderer, row, column);
        if (renderedCell instanceof JLabel label) {
            return label.getText();
        }
        Object value = PricingTable.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private static String labelText(JLabel label) {
        return label == null ? "" : label.getText();
    }

    private static File ensureReceiptExtension(File file, String extension) {
        String fileName = file.getName();
        String lowerFileName = fileName.toLowerCase(Locale.ROOT);
        if (lowerFileName.endsWith(extension)) {
            return file;
        }

        if (lowerFileName.endsWith(".pdf") || lowerFileName.endsWith(".txt")) {
            fileName = fileName.substring(0, fileName.lastIndexOf('.'));
            return new File(file.getAbsoluteFile().getParentFile(), fileName + extension);
        }
        return new File(file.getAbsolutePath() + extension);
    }

    // Prepare the room pricing summary.
    public void setPricingSummary(double totalPrice, LocalDate checkInDate, LocalDate checkOutDate) {
        setPricingSummary(null, totalPrice, checkInDate, checkOutDate);
    }

    public void setPricingSummary(
            String selectedRoomType,
            double totalPrice,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        clearPricingRows();
        int nights = (checkInDate != null && checkOutDate != null)
                ? (int) Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate))
                : 1;
        double rawRoomPrice = totalPrice / nights;
        double roomPrice = Math.round(rawRoomPrice * 100.0) / 100.0;
        double roundedTotal = Math.round(totalPrice * 100.0) / 100.0;
        String roomName = resolveRoomName(selectedRoomType, rawRoomPrice);
        addPricingRow(roomName, roomPrice, nights, roundedTotal);
    }

    private void setPricingSummary(
            List<ReservationDetails.RoomCharge> roomCharges,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        clearPricingRows();
        int nights = (checkInDate != null && checkOutDate != null)
                ? (int) Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate))
                : 1;
        for (ReservationDetails.RoomCharge charge : roomCharges) {
            double roundedTotal = Math.round(charge.totalPrice() * 100.0) / 100.0;
            double averageNightlyPrice = roundedTotal / nights;
            double roundedNightlyPrice = Math.round(averageNightlyPrice * 100.0) / 100.0;
            String roomName = charge.roomName() + " #" + charge.roomNumber();
            addPricingRow(roomName, roundedNightlyPrice, nights, roundedTotal);
        }
    }

    static String resolveRoomName(String selectedRoomType, double pricePerNight) {
        if (selectedRoomType != null && !selectedRoomType.trim().isEmpty()) {
            return selectedRoomType.trim();
        }
        return resolveRoomNameByPrice(pricePerNight);
    }

    private static String resolveRoomNameByPrice(double pricePerNight) {
        double[] basePrices = {3500.0, 4500.0, 5000.0, 9000.0, 50000.0};
        String[] roomNames = {
                "Veldorra King",
                "Diablo Twin",
                "Rigurd Deluxe",
                "Rimuru Suite",
                "KNF Presidential"
        };

        int bestIndex = 0;
        double smallestDiff = Math.abs(pricePerNight - basePrices[0]);

        for (int i = 1; i < basePrices.length; i++) {
            double diff = Math.abs(pricePerNight - basePrices[i]);
            if (diff < smallestDiff) {
                smallestDiff = diff;
                bestIndex = i;
            }
        }

        return roomNames[bestIndex];
    }

    // Build the receipt pricing table.
    private void initPricingTable() {
        if (PricingTable == null) {
            return;
        }

        String[] columns = {"Room Type", "Price", "Nights Stayed", "Total"};
        pricingTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        PricingTable.setModel(pricingTableModel);
    }

    public void addPricingRow(String roomType, double price, int nightsStayed, double totalPrice) {
        if (pricingTableModel == null) {
            initPricingTable();
        }
        if (pricingTableModel != null) {
            pricingTableModel.addRow(new Object[]{
                    safeText(roomType),
                    price,
                    nightsStayed,
                    totalPrice
            });
        }
    }

    public void clearPricingRows() {
        if (pricingTableModel != null) {
            pricingTableModel.setRowCount(0);
        }
    }

    public DefaultTableModel getPricingTableModel() {
        return pricingTableModel;
    }

    // Apply the receipt header and theme.
    private void applyReceiptTheme() {
        pnlMain.setBackground(BACKGROUND);
        Wholepnl.setBackground(PANEL_BACKGROUND);
        applyHeaderBackground(Wholepnl, Hrpnl, JColorBg1);
        JColorBg1.setBackground(ACCENT_BLUE);
        Hrpnl.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        Wholepnl.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        billToLabel.setForeground(ACCENT_BLUE);
        billToLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        billToLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(36, 83, 139)),
                BorderFactory.createEmptyBorder(0, 0, 4, 0)
        ));

        JLabel[] captions = {Namejbl, contactjbl, cInjlb, rdjbl, emjbl, cOjbl, addressjbl};
        for (JLabel caption : captions) {
            caption.setForeground(ACCENT_BLUE);
            caption.setFont(new Font("Segoe UI", Font.BOLD, 12));
        }

        JLabel[] values = {
                nmplder, contactplder, Emlplder, rdplder, chkinplder, cOplder,
                addressplder
        };
        for (JLabel value : values) {
            value.setForeground(TEXT_PRIMARY);
            value.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        HRlabel.setForeground(TEXT_PRIMARY);
        HRlabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        HRlabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        stylePricingTable();

        downloadReceiptButton.setBackground(ACCENT_BLUE);
        downloadReceiptButton.setForeground(Color.WHITE);
        downloadReceiptButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        downloadReceiptButton.setFocusPainted(false);
        downloadReceiptButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_BLUE, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
    }

    private static void applyHeaderBackground(JPanel backgroundPanel, JPanel headerPanel, JPanel dividerPanel) {
        URL imageUrl = Receipt_UI.class.getResource("receipt-header.png");
        if (imageUrl == null) {
            throw new IllegalStateException("Could not find Receipt header background image.");
        }

        BufferedImage headerImage;
        try {
            headerImage = ImageIO.read(imageUrl);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load Receipt header background image.", ex);
        }
        if (headerImage == null) {
            throw new IllegalStateException("Receipt header background is not a supported image.");
        }

        headerPanel.setOpaque(false);
        backgroundPanel.setUI(new PanelUI() {
            @Override
            public void paint(Graphics graphics, JComponent component) {
                int width = component.getWidth();
                int componentHeight = component.getHeight();
                int bandHeight = Math.min(
                        componentHeight,
                        Math.max(
                                headerPanel.getY() + headerPanel.getHeight(),
                                dividerPanel.getY()
                        )
                );
                if (width <= 0 || bandHeight <= 0) {
                    return;
                }

                double scale = Math.max(
                        width / (double) headerImage.getWidth(),
                        bandHeight / (double) headerImage.getHeight()
                );
                int imageWidth = (int) Math.ceil(headerImage.getWidth() * scale);
                int imageHeight = (int) Math.ceil(headerImage.getHeight() * scale);

                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setClip(0, 0, width, bandHeight);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.drawImage(
                        headerImage,
                        (width - imageWidth) / 2,
                        (bandHeight - imageHeight) / 2,
                        imageWidth,
                        imageHeight,
                        null
                );
                g2.setComposite(AlphaComposite.SrcOver.derive(0.35f));
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, width, bandHeight);
                g2.dispose();
            }
        });
    }

    // Style the pricing table and its renderers.
    private void stylePricingTable() {
        PricingTable.setBackground(INPUT_BACKGROUND);
        PricingTable.setForeground(TEXT_PRIMARY);
        PricingTable.setSelectionBackground(new Color(36, 83, 139));
        PricingTable.setSelectionForeground(Color.WHITE);
        PricingTable.setGridColor(TABLE_GRID_COLOR);
        PricingTable.setRowHeight(30);
        PricingTable.setIntercellSpacing(new Dimension(0, 0));
        PricingTable.setShowGrid(false);
        PricingTable.setFillsViewportHeight(true);
        PricingTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = PricingTable.getTableHeader();
        header.setBackground(PANEL_BACKGROUND);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setDefaultRenderer(createPricingHeaderRenderer());

        setPricingColumnPreferredWidths(PricingTable);
        for (int column = 0; column < PricingTable.getColumnModel().getColumnCount(); column++) {
            final int alignment = pricingColumnAlignment(column);
            PricingTable.getColumnModel().getColumn(column)
                    .setCellRenderer(createPricingCellRenderer(
                            alignment,
                            column == 1 || column == 3
                    ));
        }

        Dimension paneSize = pricingPane.getPreferredSize();
        pricingPane.setPreferredSize(new Dimension(
                Math.max(1, paneSize.width), PRICING_PANE_HEIGHT
        ));
        pricingPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        pricingPane.getViewport().setBackground(INPUT_BACKGROUND);
    }

    private static void setPricingColumnPreferredWidths(JTable table) {
        table.getColumnModel().getColumn(0).setPreferredWidth(180);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
    }

    private static int pricingColumnAlignment(int column) {
        if (column == 1 || column == 2) {
            return SwingConstants.CENTER;
        }
        return column == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT;
    }

    private static DefaultTableCellRenderer createPricingHeaderRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                Component cell = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );
                cell.setBackground(PANEL_BACKGROUND);
                cell.setForeground(TEXT_PRIMARY);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(pricingHeaderAlignment(column));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return cell;
            }
        };
    }

    private static int pricingHeaderAlignment(int column) {
        return column == 3 ? SwingConstants.CENTER : pricingColumnAlignment(column);
    }

    private static DefaultTableCellRenderer createPricingCellRenderer(
            int alignment,
            boolean currencyColumn
    ) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                Component cell = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );
                if (currencyColumn && value instanceof Number amount) {
                    setText(CurrencyFormatter.formatPeso(amount));
                }
                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? INPUT_BACKGROUND : PANEL_BACKGROUND);
                    cell.setForeground(TEXT_PRIMARY);
                }
                setHorizontalAlignment(alignment);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID_COLOR),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return cell;
            }
        };
    }

    // Format receipt dates and missing values.
    private String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : UNAVAILABLE;
    }

    private String safeText(String value) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : UNAVAILABLE;
    }

    // Open a standalone preview of the receipt.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Receipt_UI receipt = new Receipt_UI();
            ReservationDetails reservationDetails = new ReservationDetails(
                    null,
                    "",
                    "   ",
                    "",
                    null,
                    LocalDate.of(2026, 12, 24),
                    LocalDate.of(2026, 12, 27)
            );
            receipt.setReservationDetails(reservationDetails, LocalDate.now(), 16450.0);
            receipt.setVisible(true);
        });
    }
}