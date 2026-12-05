package reservation.Receipt;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Receipt_UI extends JFrame {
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

    private JPanel pnlMain;
    private JLabel HRlabel;
    private JPanel Wholepnl;
    private JPanel Hrpnl;
    private JPanel JColorBg1;
    private JLabel billToLabel;

    // Static section/heading labels
    private JLabel Namejbl;
    private JLabel contactjbl;
    private JLabel cInjlb;
    private JLabel rdjbl;
    private JLabel emjbl;
    private JLabel cOjbl;

    // Dynamic placeholder labels bound from Receipt_UI.form
    private JLabel nmplder;
    private JLabel contactplder;
    private JLabel Emlplder;
    private JLabel rdplder;
    private JLabel chkinplder;
    private JLabel cOplder;

    private JScrollPane pricingPane;
    private JTable PricingTable;
    private DefaultTableModel pricingTableModel;

    public Receipt_UI() {
        setTitle("Hotel Receipt");
        if (pnlMain != null) {
            setContentPane(pnlMain);
        }
        initPricingTable();
        applyReceiptTheme();
        setSize(600, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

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
    }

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

    private void initPricingTable() {
        if (PricingTable == null) {
            return;
        }

        String[] columns = {"Room Type", "Price", "Nights Stayed", "Total Price"};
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

    private void applyReceiptTheme() {
        pnlMain.setBackground(BACKGROUND);
        Wholepnl.setBackground(PANEL_BACKGROUND);
        Hrpnl.setBackground(PANEL_BACKGROUND);
        JColorBg1.setBackground(ACCENT_BLUE);
        Hrpnl.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        Wholepnl.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        billToLabel.setForeground(TEXT_SECONDARY);
        billToLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel[] captions = {Namejbl, contactjbl, cInjlb, rdjbl, emjbl, cOjbl};
        for (JLabel caption : captions) {
            caption.setForeground(ACCENT_BLUE);
            caption.setFont(new Font("Segoe UI", Font.BOLD, 12));
        }

        JLabel[] values = {
                nmplder, contactplder, Emlplder, rdplder, chkinplder, cOplder
        };
        for (JLabel value : values) {
            value.setForeground(TEXT_PRIMARY);
            value.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        HRlabel.setForeground(TEXT_PRIMARY);
        HRlabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        HRlabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        stylePricingTable();
    }

    private void stylePricingTable() {
        PricingTable.setBackground(INPUT_BACKGROUND);
        PricingTable.setForeground(TEXT_PRIMARY);
        PricingTable.setSelectionBackground(new Color(36, 83, 139));
        PricingTable.setSelectionForeground(Color.WHITE);
        PricingTable.setGridColor(TABLE_GRID_COLOR);
        PricingTable.setRowHeight(30);
        PricingTable.setIntercellSpacing(new Dimension(0, 1));
        PricingTable.setShowVerticalLines(true);
        PricingTable.setShowHorizontalLines(true);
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
                    .setCellRenderer(createPricingCellRenderer(alignment));
        }

        pricingPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        pricingPane.getViewport().setBackground(INPUT_BACKGROUND);
    }

    private static void setPricingColumnPreferredWidths(JTable table) {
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
                setHorizontalAlignment(pricingColumnAlignment(column));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return cell;
            }
        };
    }

    private static DefaultTableCellRenderer createPricingCellRenderer(int alignment) {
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
                if (!isSelected) {
                    cell.setBackground(row % 2 == 0 ? INPUT_BACKGROUND : PANEL_BACKGROUND);
                    cell.setForeground(TEXT_PRIMARY);
                }
                setHorizontalAlignment(alignment);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return cell;
            }
        };
    }

    private String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : UNAVAILABLE;
    }

    private String safeText(String value) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : UNAVAILABLE;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Receipt_UI receipt = new Receipt_UI();
            receipt.setReceiptDetails(
                    null,
                    "",
                    "   ",
                    LocalDate.now(),
                    null,
                    null
            );
            receipt.setPricingSummary(16450.0, LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 27));
            receipt.setVisible(true);
        });
    }
}