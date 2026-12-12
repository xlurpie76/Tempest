package reservation.calendar;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.DoubleSupplier;

public class Calendar {
    private JLabel lMonth;
    private JButton btnNext;
    private JPanel pnlMain;
    private JButton btnBack;

    private static final String[] HEADERS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private static final Color BG_CHARCOAL = Color.decode("#343739");
    private static final Color CAL_PANEL_BG = Color.decode("#424547");
    private static final Color MIST_SURFACE = Color.decode("#cdd5d7");
    private static final Color WHITE_SURFACE = Color.decode("#ffffff");
    private static final Color INK_BLACK = Color.decode("#000000");
    private static final Color WEEKDAY_BG = WHITE_SURFACE;
    private static final Color WEEKEND_BG = MIST_SURFACE;
    private static final Color HOLIDAY_BG = new Color(255, 205, 205);
    private static final Color PAST_BG = MIST_SURFACE;
    private static final Color PAST_FG = new Color(110, 115, 120);
    private static final Color HOVER_BG = Color.decode("#96c6fa");
    private static final Color ENDPOINT_BG = Color.decode("#003d7f");
    private static final Color RANGE_BG = Color.decode("#96c6fa");

    private DoubleSupplier basePriceSupplier = () -> 100.0;

    private YearMonth currentMonth;
    private final YearMonth minMonth = YearMonth.now();
    private final List<Day> days = new ArrayList<>();
    private final JPanel pnlDays = new JPanel(new GridLayout(0, 7, 4, 4));
    private final JPanel rootPanel = new JPanel(new BorderLayout());

    private LocalDate startDate;
    private LocalDate endDate;
    private int numberOfDays;
    private BiConsumer<LocalDate, LocalDate> onRangeSelected;

    public Calendar() {
        this(100.0);
    }

    public Calendar(double basePrice) {
        this(() -> basePrice);
    }

    public Calendar(DoubleSupplier basePriceSupplier) {
        this.basePriceSupplier = basePriceSupplier;
        this.currentMonth = YearMonth.now();

        if (pnlMain == null) {
            pnlMain = new JPanel(new BorderLayout());
        }
        if (lMonth == null) {
            lMonth = new JLabel("", SwingConstants.CENTER);
            pnlMain.add(lMonth, BorderLayout.CENTER);
        }
        if (btnBack == null) {
            btnBack = new JButton("Back");
            pnlMain.add(btnBack, BorderLayout.WEST);
        }
        if (btnNext == null) {
            btnNext = new JButton("Next");
            pnlMain.add(btnNext, BorderLayout.EAST);
        }

        rootPanel.add(pnlMain, BorderLayout.NORTH);
        rootPanel.add(pnlDays, BorderLayout.CENTER);

        rootPanel.setOpaque(true);
        rootPanel.setBackground(BG_CHARCOAL);

        rootPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.decode("#96c6fa"), 1),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)
                )
        );

        pnlMain.setOpaque(true);
        pnlMain.setBackground(BG_CHARCOAL);

        pnlDays.setOpaque(true);
        pnlDays.setBackground(BG_CHARCOAL);

        pnlDays.setBorder(
                BorderFactory.createCompoundBorder(

                )
        );

        javax.swing.border.Border topOnlyLine = BorderFactory.createMatteBorder(1, 0, 0, 0, RANGE_BG);

        if (pnlMain.getBorder() instanceof javax.swing.border.TitledBorder titledBorder) {
            titledBorder.setBorder(topOnlyLine);
            titledBorder.setTitleColor(WHITE_SURFACE);
            titledBorder.setTitleFont(new Font("Segoe UI", Font.BOLD, 12));
            pnlMain.repaint();
        } else {
            javax.swing.border.TitledBorder tb = BorderFactory.createTitledBorder(
                    topOnlyLine,
                    "Calendar",
                    javax.swing.border.TitledBorder.LEFT,
                    javax.swing.border.TitledBorder.TOP,
                    new Font("Segoe UI", Font.BOLD, 12),
                    Color.decode("#ffffff")
            );
            pnlMain.setBorder(tb);
        }

        pnlDays.setOpaque(true);
        pnlDays.setBackground(BG_CHARCOAL);

        if (lMonth != null) {
            lMonth.setFont(new Font("Segoe UI Black", Font.BOLD, 15));
            lMonth.setForeground(WHITE_SURFACE);
        }
        for (JButton btn : new JButton[]{btnBack, btnNext}) {
            if (btn != null) {
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setBackground(RANGE_BG);
                btn.setForeground(INK_BLACK);
                btn.setFocusPainted(false);
            }
        }

        btnNext.addActionListener(e -> showMonth(currentMonth.plusMonths(1)));
        btnBack.addActionListener(e -> showMonth(currentMonth.minusMonths(1)));

        showMonth(currentMonth);
    }

    private Runnable onSelectionChanged;

    public void setOnSelectionChanged(Runnable r) {
        this.onSelectionChanged = r;
    }

    private void fireChanged() {
        if (onSelectionChanged != null) onSelectionChanged.run();
    }

    public JPanel getRootPanel() {
        return rootPanel;
    }

    public void setBasePrice(double basePrice) {
        this.basePriceSupplier = () -> basePrice;
        refresh();
        fireChanged();
    }

    public void setBasePriceSupplier(DoubleSupplier supplier) {
        this.basePriceSupplier = supplier;
        refresh();
        fireChanged();
    }

    public double getBasePrice() {
        return basePriceSupplier.getAsDouble();
    }

    public void refresh() {
        showMonth(currentMonth);
    }

    public double getTotalPrice() {
        if (startDate == null || endDate == null) return 0.0;
        double base = getBasePrice();
        double total = 0.0;
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            total += new Day(d).getPrice(base);
        }
        return total;
    }

    public void setOnRangeSelected(BiConsumer<LocalDate, LocalDate> listener) {
        this.onRangeSelected = listener;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getNumberOfDays() {
        return numberOfDays;
    }

    public void clearSelection() {
        startDate = null;
        endDate = null;
        numberOfDays = 0;
        showMonth(currentMonth);
    }

    public void showMonth(YearMonth month) {
        if (month.isBefore(minMonth)) {
            month = minMonth;
        }
        currentMonth = month;
        btnBack.setEnabled(currentMonth.isAfter(minMonth));

        days.clear();
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            days.add(new Day(month.atDay(d)));
        }

        lMonth.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + month.getYear());

        pnlDays.removeAll();
        for (String h : HEADERS) {
            JLabel l = new JLabel(h, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setForeground(WHITE_SURFACE);
            pnlDays.add(l);
        }

        int offset = month.atDay(1).getDayOfWeek().getValue() % 7;
        for (int i = 0; i < offset; i++) {
            JLabel spacer = new JLabel();
            spacer.setOpaque(false);
            pnlDays.add(spacer);
        }

        LocalDate today = LocalDate.now();
        double base = getBasePrice();
        for (Day day : days) {
            pnlDays.add(createCell(day, today, base));
        }

        pnlDays.revalidate();
        pnlDays.repaint();
    }

    private JLabel createCell(Day day, LocalDate today, double base) {
        LocalDate date = day.getDate();
        boolean isPast = date.isBefore(today);

        JLabel cell = new JLabel(String.format(
                "<html><center><b>%d</b><br><small>%.2f</small></center></html>",
                day.getDayOfMonth(), day.getPrice(base)), SwingConstants.CENTER);
        cell.setOpaque(true);
        cell.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cell.setForeground(date.equals(startDate) || date.equals(endDate) ? WHITE_SURFACE : INK_BLACK);

        if (isPast) {
            cell.setBackground(PAST_BG);
            cell.setForeground(PAST_FG);
            cell.setToolTipText("Unavailable");
            return cell;
        }

        if (day.isHoliday()) {
            cell.setBackground(HOLIDAY_BG);
            cell.setForeground(new Color(130, 35, 35));
            cell.setToolTipText(day.getHolidayName() + " - " + date + " - not selectable");
            cell.setCursor(Cursor.getDefaultCursor());
            return cell;
        }

        final Color normalBg = backgroundFor(day);
        cell.setBackground(normalBg);
        cell.setToolTipText(day.toString());
        cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isInSelection(date)) {
                    cell.setBackground(HOVER_BG);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                cell.setBackground(normalBg);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(date);
            }
        });

        return cell;
    }

    // The first click selects one day; a later click extends the stay.
    private void handleClick(LocalDate date) {
        if (startDate == null || date.isBefore(startDate) || (endDate != null && !startDate.equals(endDate))) {
            startDate = date;
            endDate = date;
            numberOfDays = 1;
        } else {
            endDate = date;
            numberOfDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }

        showMonth(currentMonth);
        if (onRangeSelected != null) {
            onRangeSelected.accept(startDate, endDate);
        }
        fireChanged();
    }

    private boolean isInSelection(LocalDate date) {
        if (startDate == null) return false;
        if (endDate == null) return date.equals(startDate);
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    private Color backgroundFor(Day day) {
        LocalDate date = day.getDate();
        if (date.equals(startDate) || date.equals(endDate)) {
            return ENDPOINT_BG;
        }
        if (isInSelection(date)) {
            return RANGE_BG;
        }
        if (day.isHoliday()) {
            return HOLIDAY_BG;
        }
        return day.isWeekend() ? WEEKEND_BG : WEEKDAY_BG;
    }
}