package reservation.payment_details;

import reservation.Receipt.Receipt_UI;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.net.URL;
import java.time.LocalDate;

public class Payment_Details extends JPanel {
    private JPanel pnlMAIN;
    private JPanel centeredRootPanel;
    private JLabel jlPaymentDetails;
    private JPanel cdetailsPanel;
    private JTextField tfCnumber;
    private JPanel cnumPanel;
    private JTextField tfHolderName;
    private JTextField textField3;
    private JTextField textField4;
    private JPanel CdHolderNamePnl;
    private JPanel expdatePanel;
    private JPanel cvvpanel;
    private JPanel pymentmethodpnl;
    private JButton VISAButton;
    private JButton mastercardButton;
    private JButton processPaymentButton;
    private JPanel prcspaymentpnl;
    private JLabel HolderNameError1;
    private JLabel CdNumError1;
    private JLabel ExpiryDateError1;
    private JLabel CVVHolderError1;
    private JLabel jlPrice;

    private Payment selectedPaymentMethod = null;
    private double totalPrice = 0.0;
    private final Runnable onPaymentSuccess;

    private String guestName = "";
    private String guestPhone = "";
    private String guestEmail = "";
    private String selectedRoomType = "";
    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    private String actualCvvDigits = "";
    private boolean updatingCvvDisplay = false;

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
    private static final Dimension PAYMENT_PANEL_SIZE = new Dimension(560, 500);

    // Default constructor for standalone testing
    public Payment_Details() {
        this(null);
        JFrame frame = new JFrame("CHECKOUT");
        frame.setContentPane(getRootPanel());
        frame.setSize(620, 560);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    // Constructor used by hotel.Main
    public Payment_Details(Runnable onPaymentSuccess) {
        this.onPaymentSuccess = onPaymentSuccess;
        applyDarkTheme();
        centeredRootPanel = createCenteredRootPanel(pnlMAIN);

        jlPaymentDetails.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_BLUE),
                        BorderFactory.createEmptyBorder(0, 0, 8, 0)
                )
        );
        jlPaymentDetails.setForeground(TEXT_PRIMARY);
        jlPaymentDetails.setFont(new Font("Segoe UI", Font.BOLD, 24));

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

        setPaymentMethodButtonState(null);
        setupPaymentIcons();

        clearAllErrors();
        setupPlaceholder(tfHolderName, NAME_HINT);
        setupPlaceholder(tfCnumber, CARD_HINT);
        setupPlaceholder(textField3, EXPIRY_HINT);
        setupExpiryInputFilter(textField3);
        setupMaskedCvvField();

        VISAButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedPaymentMethod = new Visa();
                setPaymentMethodButtonState(VISAButton);
                JOptionPane.showMessageDialog(getParentComponent(), "VISA selected.");
            }
        });

        mastercardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedPaymentMethod = new Mastercard();
                setPaymentMethodButtonState(mastercardButton);
                JOptionPane.showMessageDialog(getParentComponent(), "Mastercard selected.");
            }
        });

        processPaymentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAllErrors();

                try {
                    if (selectedPaymentMethod == null) {
                        JOptionPane.showMessageDialog(
                                getParentComponent(),
                                "Please select a payment method (VISA or Mastercard).",
                                "Payment Method Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    String holderName = getFieldInput(tfHolderName, NAME_HINT);
                    String cardNumber = getFieldInput(tfCnumber, CARD_HINT);
                    String expiryDate = getFieldInput(textField3, EXPIRY_HINT);
                    String cvvStr = getCvvInput();

                    boolean hasError = false;

                    if (holderName.isEmpty()) {
                        setHolderNameError1("Please enter the cardholder name.");
                        if (!hasError) tfHolderName.requestFocus();
                        hasError = true;
                    } else if (holderName.matches("\\d+")) {
                        setHolderNameError1("invalid name");
                        if (!hasError) {
                            tfHolderName.requestFocus();
                            tfHolderName.selectAll();
                        }
                        hasError = true;
                    }

                    if (cardNumber.isEmpty()) {
                        setCardNumberError("Card Number can't be empty.");
                        if (!hasError) tfCnumber.requestFocus();
                        hasError = true;
                    } else if (!cardNumber.matches("\\d+")) {
                        setCardNumberError("Card Number must contain numbers only.");
                        if (!hasError) {
                            tfCnumber.requestFocus();
                            tfCnumber.selectAll();
                        }
                        hasError = true;
                    }

                    if (expiryDate.isEmpty()) {
                        setExpiryDateError("Expiry Date can't be empty");
                        if (!hasError) textField3.requestFocus();
                        hasError = true;
                    } else if (!isValidExpiry(expiryDate)) {
                        setExpiryDateError("Use MM/YY (month 01-12).");
                        if (!hasError) {
                            textField3.requestFocus();
                            textField3.selectAll();
                        }
                        hasError = true;
                    }

                    if (cvvStr.isEmpty()) {
                        setCvvError("CVV/CVC can't be empty");
                        if (!hasError) textField4.requestFocus();
                        hasError = true;
                    } else if (!cvvStr.matches("\\d{3}")) {
                        setCvvError("Must be 3 numbers only.");
                        if (!hasError) {
                            textField4.requestFocus();
                            textField4.selectAll();
                        }
                        hasError = true;
                    }

                    if (hasError) {
                        return;
                    }

                    int cvv = Integer.parseInt(cvvStr);
                    CardDetails card = new CardDetails(cardNumber, holderName, expiryDate, cvv);
                    boolean success = selectedPaymentMethod.processPayment(totalPrice, card);

                    if (success) {
                        JOptionPane.showMessageDialog(
                                getParentComponent(),
                                "Payment successfully processed!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        String receiptName = (guestName != null && !guestName.isBlank()) ? guestName : holderName;
                        Receipt_UI receiptFrame = new Receipt_UI();
                        receiptFrame.setReceiptDetails(
                                receiptName,
                                guestPhone,
                                guestEmail,
                                LocalDate.now(),
                                checkInDate,
                                checkOutDate
                        );
                        receiptFrame.setPricingSummary(
                                selectedRoomType,
                                totalPrice,
                                checkInDate,
                                checkOutDate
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
            }
        });
    }

    private void setupPaymentIcons() {
        ImageIcon visaIcon = loadPackageIcon("visa.png", 48, 28);
        if (visaIcon != null && VISAButton != null) {
            VISAButton.setIcon(visaIcon);
        }

        ImageIcon mastercardIcon = loadPackageIcon("mastercard.jpg", 48, 28);
        if (mastercardIcon != null && mastercardButton != null) {
            mastercardButton.setIcon(mastercardIcon);
        }

    }

    private void applyDarkTheme() {
        applyComponentTheme(pnlMAIN);
        pnlMAIN.setBackground(BACKGROUND);

        processPaymentButton.setBackground(ACCENT_BLUE);
        processPaymentButton.setForeground(Color.WHITE);
        processPaymentButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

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

    private void setPaymentMethodButtonState(JButton selectedButton) {
        setPaymentMethodButtonState(VISAButton, selectedButton == VISAButton);
        setPaymentMethodButtonState(mastercardButton, selectedButton == mastercardButton);
    }

    private void setPaymentMethodButtonState(JButton button, boolean selected) {
        button.setBackground(selected ? ACCENT_BLUE : BUTTON_BACKGROUND);
        button.setForeground(selected ? Color.WHITE : TEXT_PRIMARY);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? ACCENT_BLUE : NORMAL_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
    }

    private ImageIcon loadPackageIcon(String fileName, int width, int height) {
        URL resourceUrl = getClass().getResource(fileName);
        if (resourceUrl == null) {
            System.err.println("Could not find image in Payment_Details package: " + fileName);
            return null;
        }
        ImageIcon icon = new ImageIcon(resourceUrl);
        Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    public JPanel getRootPanel() {
        return centeredRootPanel;
    }

    private static JPanel createCenteredRootPanel(JPanel form) {
        form.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE));
        form.setMinimumSize(new Dimension(PAYMENT_PANEL_SIZE));
        form.setMaximumSize(new Dimension(PAYMENT_PANEL_SIZE));

        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(BACKGROUND);
        container.add(form, new GridBagConstraints());
        return container;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
        if (jlPrice != null) {
            jlPrice.setText(String.format("%.2f", totalPrice));
        }
    }

    public void setGuestInfo(String fullName, String phoneNum, String emailAdd) {
        this.guestName = fullName != null ? fullName : "";
        this.guestPhone = phoneNum != null ? phoneNum : "";
        this.guestEmail = emailAdd != null ? emailAdd : "";
    }

    public void setStayDates(LocalDate checkInDate, LocalDate checkOutDate) {
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public void setSelectedRoomType(String selectedRoomType) {
        this.selectedRoomType = selectedRoomType != null ? selectedRoomType : "";
    }

    private Component getParentComponent() {
        return SwingUtilities.getWindowAncestor(pnlMAIN);
    }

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


    public static void main(String[] args) {
        SwingUtilities.invokeLater(Payment_Details::new);
    }
}