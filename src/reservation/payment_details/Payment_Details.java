package reservation.payment_details;

import reservation.Receipt.*;

import javax.imageio.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.net.*;
import java.time.*;
import java.util.Objects;

public class Payment_Details extends JPanel {
    // ===== FORM AND NAVIGATION BINDINGS =====
    private JPanel pnlMAIN;
    private final JPanel centeredRootPanel;
    private JPanel brandStripPanel;
    private JPanel brandIdentityPanel;
    private JButton backButton;
    private JButton homeButton;
    private JLabel brandLogo;
    private JPanel checkoutBannerPanel;
    private JLabel checkoutLabel;
    private JSeparator paymentSectionDivider;
    private JLabel paymentDetailsLabel;

    // ===== FOR THE CARDS: INPUT AND ERROR FIELDS =====
    private JPanel cdetailsPanel;
    private JTextField tfCnumber;
    private JPanel cnumPanel;
    private JTextField tfHolderName;
    private JTextField textField3;
    private JTextField textField4;
    private JPanel CdHolderNamePnl;
    private JPanel expdatePanel;
    private JPanel cvvpanel;

    // ===== PAYMENT METHOD CONTROLS =====
    private JPanel pymentmethodpnl;
    private JScrollPane paymentMethodsScrollPane;
    private JButton VISAButton;
    private JButton mastercardButton;
    private JButton processPaymentButton;
    private JPanel prcspaymentpnl;
    private JLabel HolderNameError1;
    private JLabel CdNumError1;
    private JLabel ExpiryDateError1;
    private JLabel CVVHolderError1;
    private JLabel jlPrice;
    private JPanel paymentSecurityNotePanel;
    private JLabel paymentSecurityEncryptedText;
    private JLabel paymentSecurityStorageText;
    private JButton AmericanExpressButton;
    private JButton UnionPayButton;
    private JButton JCBbutton;

    // ===== PAYMENT STATE AND CALLBACKS =====
    private Payment selectedPaymentMethod = null;
    private double totalPrice = 0.0;
    private final Runnable onPaymentSuccess;
    private final Runnable onBack;
    private final Runnable onHome;

    private final ReservationDetails reservationDetails;

    private String actualCvvDigits = "";
    private boolean updatingCvvDisplay = false;

    // ===== CARD INPUT AND THEME CONSTANTS =====
    private static final String NAME_HINT = "Name on Card";
    private static final String CARD_HINT = "Card Number";
    private static final String EXPIRY_HINT = "MM/YY";
    private static final String CVV_HINT = "CVC/CVV";

    private static final Color BACKGROUND = new Color(11, 18, 32);
    private static final Color PANEL_BACKGROUND = new Color(17, 28, 46);
    private static final Color INPUT_BACKGROUND = new Color(13, 23, 38);
    private static final Color ACCENT_BLUE = new Color(56, 139, 253);
    private static final Color BUTTON_BACKGROUND = new Color(28, 42, 63);
    private static final Color TEXT_PRIMARY = new Color(230, 237, 243);
    private static final Color HINT_GRAY = new Color(139, 148, 158);
    private static final Color ERROR_RED = new Color(248, 81, 73);
    private static final Color NORMAL_BORDER_COLOR = new Color(48, 63, 82);
    private static final Dimension PAYMENT_PANEL_SIZE = new Dimension(560, 600);

    // ===== CONSTRUCTION AND INITIALIZATION =====
    // Default constructor for standalone testing
    public Payment_Details() {
        this(null, null, null);
        JFrame frame = new JFrame("CHECKOUT");
        frame.setContentPane(getRootPanel());
        frame.setSize(620, 660);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public Payment_Details(Runnable onPaymentSuccess, Runnable onBack, Runnable onHome) {
        this(ReservationDetails.empty(), onPaymentSuccess, onBack, onHome);
    }

    public Payment_Details(
            ReservationDetails reservationDetails,
            Runnable onPaymentSuccess,
            Runnable onBack,
            Runnable onHome
    ) {
        this.reservationDetails = Objects.requireNonNull(reservationDetails, "reservationDetails");
        this.onPaymentSuccess = onPaymentSuccess;
        this.onBack = onBack;
        this.onHome = onHome;
        applyDarkTheme();
        setupCheckoutHeader();
        centeredRootPanel = createCenteredRootPanel(pnlMAIN);

        TitledBorder cdetailsBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(NORMAL_BORDER_COLOR, 1),
                "Card details",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_PRIMARY
        );
        cdetailsBorder.setTitleColor(TEXT_PRIMARY);
        cdetailsPanel.setBorder(cdetailsBorder);

        TitledBorder pymentmethodBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(NORMAL_BORDER_COLOR, 1),
                "Payment Method",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                TEXT_PRIMARY
        );
        pymentmethodBorder.setTitleColor(TEXT_PRIMARY);
        pymentmethodpnl.setBorder(pymentmethodBorder);
        setupPaymentMethodScrolling(paymentMethodsScrollPane);

        setPaymentMethodButtonState(null);

        clearAllErrors();
        setupPlaceholder(tfHolderName, NAME_HINT);
        setupPlaceholder(tfCnumber, CARD_HINT);
        setupPlaceholder(textField3, EXPIRY_HINT);
        setupExpiryInputFilter(textField3);
        setupMaskedCvvField();

        // ===== FOR THE CARDS: PAYMENT METHOD SELECTION =====
        VISAButton.addActionListener(e -> {
            selectedPaymentMethod = PaymentMethodFactory.create(PaymentMethodFactory.Type.VISA);
            setPaymentMethodButtonState(VISAButton);
            JOptionPane.showMessageDialog(getParentComponent(), "VISA selected.");
        });

        mastercardButton.addActionListener(e -> {
            selectedPaymentMethod = PaymentMethodFactory.create(PaymentMethodFactory.Type.MASTERCARD);
            setPaymentMethodButtonState(mastercardButton);
            JOptionPane.showMessageDialog(getParentComponent(), "Mastercard selected.");
        });

        AmericanExpressButton.addActionListener(e -> {
            selectedPaymentMethod = PaymentMethodFactory.create(PaymentMethodFactory.Type.AMERICAN_EXPRESS);
            setPaymentMethodButtonState(AmericanExpressButton);
            JOptionPane.showMessageDialog(getParentComponent(), "American Express selected.");
        });

        UnionPayButton.addActionListener(e -> {
            selectedPaymentMethod = PaymentMethodFactory.create(PaymentMethodFactory.Type.UNIONPAY);
            setPaymentMethodButtonState(UnionPayButton);
            JOptionPane.showMessageDialog(getParentComponent(), "UnionPay selected.");
        });

        JCBbutton.addActionListener(e -> {
            selectedPaymentMethod = PaymentMethodFactory.create(PaymentMethodFactory.Type.JCB);
            setPaymentMethodButtonState(JCBbutton);
            JOptionPane.showMessageDialog(getParentComponent(), "JCB selected.");
        });

        // ===== PAYMENT VALIDATION AND PROCESSING =====
        processPaymentButton.addActionListener(e -> {
            clearAllErrors();

            try {
                if (selectedPaymentMethod == null) {
                    JOptionPane.showMessageDialog(
                            getParentComponent(),
                            "Please select a payment method.",
                            "Payment Method Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String holderName = getFieldInput(tfHolderName, NAME_HINT);
                String cardNumber = getFieldInput(tfCnumber, CARD_HINT);
                String expiryDate = getFieldInput(textField3, EXPIRY_HINT);
                String cvvStr = getCvvInput();

                JTextField firstInvalidField = null;
                boolean selectFirstInvalidField = false;

                if (holderName.isEmpty()) {
                    setHolderNameError1("Please enter the cardholder name.");
                    firstInvalidField = tfHolderName;
                } else if (holderName.matches("\\d+")) {
                    setHolderNameError1("invalid name");
                    firstInvalidField = tfHolderName;
                    selectFirstInvalidField = true;
                }

                if (cardNumber.isEmpty()) {
                    setCardNumberError("Card Number can't be empty.");
                    if (firstInvalidField == null) firstInvalidField = tfCnumber;
                } else if (!cardNumber.matches("\\d+")) {
                    setCardNumberError("Card Number must contain numbers only.");
                    if (firstInvalidField == null) {
                        firstInvalidField = tfCnumber;
                        selectFirstInvalidField = true;
                    }
                }

                if (expiryDate.isEmpty()) {
                    setExpiryDateError("Expiry Date can't be empty");
                    if (firstInvalidField == null) firstInvalidField = textField3;
                } else if (!isValidExpiry(expiryDate)) {
                    setExpiryDateError("Use MM/YY (month 01-12).");
                    if (firstInvalidField == null) {
                        firstInvalidField = textField3;
                        selectFirstInvalidField = true;
                    }
                }

                if (cvvStr.isEmpty()) {
                    setCvvError("CVV/CVC can't be empty");
                    if (firstInvalidField == null) firstInvalidField = textField4;
                } else if (!cvvStr.matches("\\d{3}")) {
                    setCvvError("Must be 3 numbers only.");
                    if (firstInvalidField == null) {
                        firstInvalidField = textField4;
                        selectFirstInvalidField = true;
                    }
                }

                if (firstInvalidField != null) {
                    firstInvalidField.requestFocus();
                    if (selectFirstInvalidField) firstInvalidField.selectAll();
                    return;
                }

                int cvv = Integer.parseInt(cvvStr);
                CardDetails card = new CardDetails(cardNumber, holderName, expiryDate, cvv);
                boolean success = selectedPaymentMethod.processPayment(totalPrice, card);

                if (success) {
                    JOptionPane.showMessageDialog(
                            getParentComponent(),
                            "Demo payment completed successfully (simulation only).",
                            "Demo Payment",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    // ===== RECEIPT HANDOFF =====
                    String guestName = Objects.requireNonNull(
                            reservationDetails.getGuestName(),
                            "ReservationDetails guest name must not be null"
                    );
                    String receiptName = !guestName.isBlank() ? guestName : holderName;
                    Receipt_UI receiptFrame = new Receipt_UI();
                    receiptFrame.setReservationDetails(
                            reservationDetails,
                            receiptName,
                            LocalDate.now(),
                            totalPrice
                    );
                    receiptFrame.setVisible(true);

                    resetForm();
                    if (onPaymentSuccess != null) {
                        onPaymentSuccess.run();
                    }
                }

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        getParentComponent(),
                        ex.getMessage(),
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    // ===== THEME AND PAYMENT-METHOD SCROLLING =====
    private void applyDarkTheme() {
        applyComponentTheme(pnlMAIN);
        pnlMAIN.setBackground(BACKGROUND);

        processPaymentButton.setBackground(ACCENT_BLUE);
        processPaymentButton.setForeground(Color.WHITE);
        processPaymentButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private static void setupPaymentMethodScrolling(JScrollPane scrollPane) {
        scrollPane.setWheelScrollingEnabled(true);
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setUnitIncrement(18);
        verticalScrollBar.setBlockIncrement(96);
    }

    // ===== NAVIGATION AND CHECKOUT HEADER =====
    private void setupCheckoutHeader() {
        brandStripPanel.setBackground(new Color(20, 86, 155));
        brandStripPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ACCENT_BLUE));

        URL logoUrl = getClass().getResource("/reservation/Receipt/Logo.png");
        if (logoUrl == null) {
            throw new IllegalStateException("Could not find the Tempest logo resource.");
        }
        Image logoImage = new ImageIcon(logoUrl).getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        brandLogo.setIcon(new ImageIcon(logoImage));
        brandLogo.setText("");
        brandLogo.setOpaque(false);

        backButton.setText("\u2190");
        backButton.setForeground(Color.BLACK);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 21));
        backButton.setToolTipText("Back to Contact Information");
        backButton.setFocusPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setOpaque(false);
        backButton.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        backButton.setEnabled(onBack != null);
        backButton.addActionListener(event -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        homeButton.setForeground(Color.BLACK);
        homeButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        homeButton.setToolTipText("Return to room selection");
        homeButton.setFocusPainted(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setOpaque(false);
        homeButton.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        homeButton.setEnabled(onHome != null);
        homeButton.addActionListener(event -> {
            if (onHome != null) {
                onHome.run();
            }
        });

        paymentSectionDivider.setOpaque(true);
        paymentSectionDivider.setForeground(ACCENT_BLUE);
        paymentSectionDivider.setBackground(ACCENT_BLUE);
        paymentSectionDivider.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, ACCENT_BLUE));

        paymentDetailsLabel.setText("PAYMENT DETAILS");
        paymentDetailsLabel.setForeground(ACCENT_BLUE);
        paymentDetailsLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));

        brandIdentityPanel.setOpaque(false);
        paymentSecurityNotePanel.setOpaque(false);
        paymentSecurityEncryptedText.setForeground(HINT_GRAY);
        paymentSecurityEncryptedText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        paymentSecurityStorageText.setForeground(HINT_GRAY);
        paymentSecurityStorageText.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        checkoutLabel.setForeground(Color.WHITE);
        checkoutLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        checkoutLabel.setHorizontalAlignment(SwingConstants.CENTER);
        checkoutLabel.setOpaque(false);
        applyCheckoutBannerBackground(checkoutBannerPanel);
    }

    // ===== CHECKOUT BANNER BACKGROUND =====
    private static void applyCheckoutBannerBackground(JPanel bannerPanel) {
        URL imageUrl = Payment_Details.class.getResource("checkout-banner.png");
        if (imageUrl == null) {
            throw new IllegalStateException("Could not find the checkout banner image.");
        }

        BufferedImage bannerImage;
        try {
            bannerImage = ImageIO.read(imageUrl);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load the checkout banner image.", ex);
        }
        if (bannerImage == null) {
            throw new IllegalStateException("Checkout banner is not a supported image.");
        }

        bannerPanel.setOpaque(true);
        bannerPanel.setUI(new PanelUI() {
            @Override
            public void paint(Graphics graphics, JComponent component) {
                int width = component.getWidth();
                int height = component.getHeight();
                if (width <= 0 || height <= 0) {
                    return;
                }

                double scale = Math.max(
                        width / (double) bannerImage.getWidth(),
                        height / (double) bannerImage.getHeight()
                );
                int imageWidth = (int) Math.ceil(bannerImage.getWidth() * scale);
                int imageHeight = (int) Math.ceil(bannerImage.getHeight() * scale);

                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setClip(0, 0, width, height);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.drawImage(
                        bannerImage,
                        (width - imageWidth) / 2,
                        (height - imageHeight) / 2,
                        imageWidth,
                        imageHeight,
                        null
                );
                g2.setComposite(AlphaComposite.SrcOver.derive(0.30f));
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, width, height);
                g2.dispose();
            }
        });
    }

    // ===== FORM COMPONENT STYLING =====
    private void applyComponentTheme(Component component) {
        if (component instanceof JPanel) {
            component.setBackground(PANEL_BACKGROUND);
            component.setForeground(TEXT_PRIMARY);
            ((JPanel) component).setOpaque(true);
        } else if (component instanceof JLabel) {
            component.setForeground(TEXT_PRIMARY);
            component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        } else if (component instanceof JTextField) {
            styleInputField((JTextField) component);
        } else if (component instanceof JButton) {
            styleButton((JButton) component);
        }

        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                applyComponentTheme(child);
            }
        }
    }

    private void styleInputField(JTextField field) {
        field.setBackground(INPUT_BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_BLUE);
        field.setSelectionColor(new Color(45, 93, 150));
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NORMAL_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    private void styleButton(JButton button) {
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBackground(BUTTON_BACKGROUND);
        button.setForeground(TEXT_PRIMARY);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NORMAL_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
    }

    // ===== PAYMENT-METHOD SELECTION STATE =====
    private void setPaymentMethodButtonState(JButton selectedButton) {
        setPaymentMethodButtonState(VISAButton, selectedButton == VISAButton);
        setPaymentMethodButtonState(mastercardButton, selectedButton == mastercardButton);
        setPaymentMethodButtonState(AmericanExpressButton, selectedButton == AmericanExpressButton);
        setPaymentMethodButtonState(UnionPayButton, selectedButton == UnionPayButton);
        setPaymentMethodButtonState(JCBbutton, selectedButton == JCBbutton);
    }

    private void setPaymentMethodButtonState(JButton button, boolean selected) {
        button.setBackground(selected ? ACCENT_BLUE : BUTTON_BACKGROUND);
        button.setForeground(selected ? Color.WHITE : TEXT_PRIMARY);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? ACCENT_BLUE : NORMAL_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
    }

    // ===== ROOT PANEL AND PRICE ACCESS =====
    public JPanel getRootPanel() {
        return centeredRootPanel;
    }

    private static JPanel createCenteredRootPanel(JPanel form) {
        form.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE));
        form.setMinimumSize(new Dimension(PAYMENT_PANEL_SIZE));
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, PAYMENT_PANEL_SIZE.height));

        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(BACKGROUND);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1.0;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        container.add(form, constraints);
        return container;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
        if (jlPrice != null) {
            jlPrice.setText(String.format("$%.2f", totalPrice));
        }
    }

    private Component getParentComponent() {
        return SwingUtilities.getWindowAncestor(pnlMAIN);
    }

    // ===== FOR THE CARDS: INPUT, VALIDATION, AND MASKING =====
    private void resetForm() {
        selectedPaymentMethod = null;
        setPaymentMethodButtonState(null);
        clearAllErrors();
        setupPlaceholder(tfHolderName, NAME_HINT);
        setupPlaceholder(tfCnumber, CARD_HINT);
        setupPlaceholder(textField3, EXPIRY_HINT);
        showCvvHint();
    }

    private void setupMaskedCvvField() {
        showCvvHint();
        setupCvvInputFilter(textField4);

        textField4.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (actualCvvDigits.isEmpty() && textField4.getForeground().equals(HINT_GRAY)) {
                    setCvvDisplay("");
                    textField4.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (actualCvvDigits.isEmpty()) {
                    showCvvHint();
                }
            }
        });
    }

    private void showCvvHint() {
        actualCvvDigits = "";
        setCvvDisplay(CVV_HINT);
        textField4.setForeground(HINT_GRAY);
    }

    private void setCvvDisplay(String text) {
        updatingCvvDisplay = true;
        try {
            textField4.setText(text);
        } finally {
            updatingCvvDisplay = false;
        }
    }

    private String maskDigits(String digits) {
        return "*".repeat(digits.length());
    }

    private String getCvvInput() {
        return actualCvvDigits.trim();
    }

    private void setupCvvInputFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            private void syncFromCandidate(FilterBypass fb, String candidate) throws BadLocationException {
                if (updatingCvvDisplay) {
                    fb.replace(0, fb.getDocument().getLength(), candidate, null);
                    return;
                }

                if (candidate.equals(CVV_HINT)) {
                    actualCvvDigits = "";
                    setCvvDisplay(CVV_HINT);
                    field.setForeground(HINT_GRAY);
                    return;
                }

                StringBuilder nextDigits = new StringBuilder();
                int digitIndex = 0;

                for (int i = 0; i < candidate.length(); i++) {
                    char ch = candidate.charAt(i);
                    if (Character.isDigit(ch)) {
                        nextDigits.append(ch);
                    } else if (ch == '*') {
                        if (digitIndex < actualCvvDigits.length()) {
                            nextDigits.append(actualCvvDigits.charAt(digitIndex));
                            digitIndex++;
                        }
                    } else {
                        return;
                    }
                }

                if (nextDigits.length() > 3) {
                    return;
                }

                actualCvvDigits = nextDigits.toString();
                String masked = maskDigits(actualCvvDigits);

                setCvvDisplay(masked);
                field.setForeground(TEXT_PRIMARY);
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String candidate = current.substring(0, offset) + string + current.substring(offset);
                syncFromCandidate(fb, candidate);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String replacement = (text == null) ? "" : text;
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String candidate = current.substring(0, offset) + replacement + current.substring(offset + length);
                syncFromCandidate(fb, candidate);
            }
        });
    }

    private boolean isValidExpiry(String expiryDate) {
        if (!expiryDate.matches("\\d{2}/\\d{2}")) return false;
        String[] parts = expiryDate.split("/");
        int month = Integer.parseInt(parts[0]);
        return month >= 1 && month <= 12;
    }

    private void setupExpiryInputFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            private String formatWithAutoSlash(String candidate) {
                if (candidate.equals(EXPIRY_HINT)) return EXPIRY_HINT;
                String digitsOnly = candidate.replace("/", "");
                if (!digitsOnly.matches("\\d*")) return null;
                if (digitsOnly.length() > 4) return null;

                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < digitsOnly.length(); i++) {
                    if (i == 2) formatted.append('/');
                    formatted.append(digitsOnly.charAt(i));
                }
                if (candidate.endsWith("/") && digitsOnly.length() == 2) {
                    formatted.append('/');
                }
                return formatted.toString();
            }

            private void applyFormattedText(FilterBypass fb, String formatted) throws BadLocationException {
                fb.replace(0, fb.getDocument().getLength(), formatted, null);
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String candidate = current.substring(0, offset) + string + current.substring(offset);
                String formatted = formatWithAutoSlash(candidate);
                if (formatted != null) applyFormattedText(fb, formatted);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                String replacement = (text == null) ? "" : text;
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String candidate = current.substring(0, offset) + replacement + current.substring(offset + length);
                String formatted = formatWithAutoSlash(candidate);
                if (formatted != null) applyFormattedText(fb, formatted);
            }
        });
    }

    private void setupPlaceholder(JTextField field, String hint) {
        field.setText(hint);
        field.setForeground(HINT_GRAY);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(hint) && field.getForeground().equals(HINT_GRAY)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(hint);
                    field.setForeground(HINT_GRAY);
                }
            }
        });
    }

    private String getFieldInput(JTextField field, String hint) {
        String value = field.getText().trim();
        if (value.equals(hint) && field.getForeground().equals(HINT_GRAY)) {
            return "";
        }
        return value;
    }

    // ===== VALIDATION FEEDBACK =====
    private void showErrorLabel(JLabel label, JTextField field, String message) {
        if (field != null) field.setBorder(BorderFactory.createLineBorder(ERROR_RED, 2));
        if (label != null) {
            label.setForeground(ERROR_RED);
            label.setText(message);
            label.setVisible(true);
        }
    }

    private void hideErrorLabel(JLabel label, JTextField field) {
        if (field != null) {
            styleInputField(field);
        }
        if (label != null) label.setVisible(false);
    }

    private void setHolderNameError1(String message) {
        showErrorLabel(HolderNameError1, tfHolderName, message);
    }

    private void setCardNumberError(String message) {
        showErrorLabel(CdNumError1, tfCnumber, message);
    }

    private void setExpiryDateError(String message) {
        showErrorLabel(ExpiryDateError1, textField3, message);
    }

    private void setCvvError(String message) {
        showErrorLabel(CVVHolderError1, textField4, message);
    }

    private void clearAllErrors() {
        hideErrorLabel(HolderNameError1, tfHolderName);
        hideErrorLabel(CdNumError1, tfCnumber);
        hideErrorLabel(ExpiryDateError1, textField3);
        hideErrorLabel(CVVHolderError1, textField4);
    }

    // ===== STANDALONE PREVIEW =====
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Payment_Details::new);
    }
}