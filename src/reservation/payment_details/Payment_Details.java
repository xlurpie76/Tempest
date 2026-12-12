package reservation.payment_details;

import reservation.Receipt.*;
import reservation.shared_designcomponents.CurrencyFormatter;
import reservation.shared_designcomponents.FooterDecorator;
import reservation.shared_designcomponents.TopNavigationBar;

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
import java.util.function.Consumer;

public class Payment_Details extends JPanel {
    private JPanel pnlMAIN;
    private final JPanel paymentContentPanel;
    private final JPanel rootPanel;
    private JPanel brandStripPanel;
    private JPanel brandIdentityPanel;
    private JButton backButton;
    private JLabel brandLogo;
    private TopNavigationBar topNavigationBar;
    private JPanel checkoutBannerPanel;
    private JLabel checkoutLabel;
    private JSeparator paymentSectionDivider;
    private JLabel paymentDetailsLabel;

    // These fields hold card input and validation messages.
    private JPanel cdetailsPanel;
    private JTextField tfCnumber;
    private JPanel cnumPanel;
    private JTextField tfHolderName;
    private JTextField textField3;
    private JTextField textField4;
    private JPanel CdHolderNamePnl;
    private JPanel expdatePanel;
    private JPanel cvvpanel;
    // for controls and submission please don't modify.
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

    // to track the selected method, total, and screen callbacks.
    private Payment selectedPaymentMethod = null;
    private double totalPrice = 0.0;
    private final Consumer<ReservationDetails> onPaymentSuccess;
    private final Runnable onBack;
    private final Runnable onHome;
    private final Runnable onAbout;

    private final ReservationDetails reservationDetails;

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
    private static final Dimension PAYMENT_PANEL_SIZE = new Dimension(560, 600);

    // The payment screen.
    public Payment_Details() {
        this(null, null, null);
        JFrame frame = new JFrame("CHECKOUT");
        frame.setContentPane(new FooterDecorator(getRootPanel()));
        Rectangle usableBounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        Dimension preferredSize = getRootPanel().getPreferredSize();
        int width = Math.min(preferredSize.width, usableBounds.width);
        int height = Math.min(preferredSize.height + 40, usableBounds.height);
        frame.setSize(width, height);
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
        this(reservationDetails, onPaymentSuccess, onBack, onHome, null);
    }

    public Payment_Details(
            ReservationDetails reservationDetails,
            Runnable onPaymentSuccess,
            Runnable onBack,
            Runnable onHome,
            Runnable onAbout
    ) {
        this(
                reservationDetails,
                onPaymentSuccess == null ? null : ignored -> onPaymentSuccess.run(),
                onBack,
                onHome,
                onAbout
        );
    }

    public static Payment_Details withPaymentSuccessHandler(
            ReservationDetails reservationDetails,
            Consumer<ReservationDetails> onPaymentSuccess,
            Runnable onBack,
            Runnable onHome,
            Runnable onAbout
    ) {
        return new Payment_Details(reservationDetails, onPaymentSuccess, onBack, onHome, onAbout);
    }

    private Payment_Details(
            ReservationDetails reservationDetails,
            Consumer<ReservationDetails> onPaymentSuccess,
            Runnable onBack,
            Runnable onHome,
            Runnable onAbout
    ) {
        this.reservationDetails = Objects.requireNonNull(reservationDetails, "reservationDetails");
        this.onPaymentSuccess = onPaymentSuccess;
        this.onBack = onBack;
        this.onHome = onHome;
        this.onAbout = onAbout;
        // Initialize the form components when the IDE-generated bindings are unavailable.
        if (pnlMAIN == null) {
            initializeFormComponents();
        }
        applyDarkTheme();
        setupCheckoutHeader();
        Container paymentHeader = brandStripPanel.getParent();
        if (paymentHeader == null) {
            throw new IllegalStateException("Payment header is not attached to its form.");
        }
        paymentHeader.remove(brandStripPanel);
        paymentHeader.revalidate();
        paymentHeader.repaint();

        paymentContentPanel = createCenteredRootPanel(pnlMAIN);
        rootPanel = new JPanel(new BorderLayout());
        rootPanel.add(topNavigationBar, BorderLayout.NORTH);
        rootPanel.add(paymentContentPanel, BorderLayout.CENTER);
        rootPanel.setPreferredSize(new Dimension(
                1100, PAYMENT_PANEL_SIZE.height + topNavigationBar.getPreferredSize().height
        ));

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

        // Connect each payment button to its payment method.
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

        // Validate the card details before processing payment.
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
                    setHolderNameError1("Invalid name");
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
                    setExpiryDateError("Enter a valid MM/YY expiry date that has not passed.");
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
                    // Create the receipt after payment succeeds.
                    String guestName = Objects.requireNonNull(
                            reservationDetails.getGuestName(),
                            "ReservationDetails guest name must not be null"
                    );
                    String receiptName = !guestName.isBlank() ? guestName : holderName;
                    // Use the payment window as owner, then show the receipt after the callback returns.
                    Window owner = SwingUtilities.getWindowAncestor(pnlMAIN);
                    Receipt_UI receiptFrame = new Receipt_UI(owner);
                    receiptFrame.setReservationDetails(
                            reservationDetails,
                            receiptName,
                            LocalDate.now(),
                            totalPrice
                    );

                    resetForm();
                    if (onPaymentSuccess != null) {
                        onPaymentSuccess.accept(reservationDetails);
                    }
                    receiptFrame.setVisible(true);
                    receiptFrame.toFront();
                    receiptFrame.requestFocus();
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

    private void initializeFormComponents() {
        pnlMAIN = new JPanel(new BorderLayout());
        pnlMAIN.setOpaque(true);
        pnlMAIN.setBackground(BACKGROUND);
        pnlMAIN.setBorder(BorderFactory.createEmptyBorder(6, 0, 2, 0));
        pnlMAIN.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE));
        pnlMAIN.setMinimumSize(new Dimension(PAYMENT_PANEL_SIZE));
        pnlMAIN.setMaximumSize(new Dimension(Integer.MAX_VALUE, PAYMENT_PANEL_SIZE.height));

        brandStripPanel = new JPanel(new BorderLayout());
        brandStripPanel.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE.width, 40));
        brandStripPanel.setMinimumSize(new Dimension(0, 40));
        brandStripPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        brandIdentityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        brandIdentityPanel.setOpaque(false);
        backButton = new JButton("\u2190");
        brandLogo = new JLabel();
        brandIdentityPanel.add(backButton);
        brandIdentityPanel.add(brandLogo);

        checkoutBannerPanel = new JPanel(new BorderLayout());
        checkoutBannerPanel.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE.width, 56));
        checkoutBannerPanel.setMinimumSize(new Dimension(0, 56));
        checkoutBannerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        checkoutLabel = new JLabel("CHECKOUT", SwingConstants.CENTER);
        checkoutBannerPanel.add(checkoutLabel, BorderLayout.CENTER);
        paymentSectionDivider = new JSeparator(SwingConstants.HORIZONTAL);
        paymentSectionDivider.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE.width, 2));
        paymentSectionDivider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.add(brandStripPanel);
        headerPanel.add(checkoutBannerPanel);
        headerPanel.add(paymentSectionDivider);
        pnlMAIN.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 2));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(2, 28, 0, 28));
        paymentDetailsLabel = new JLabel("PAYMENT DETAILS");
        paymentSecurityNotePanel = new JPanel();
        paymentSecurityNotePanel.setLayout(new BoxLayout(paymentSecurityNotePanel, BoxLayout.Y_AXIS));
        paymentSecurityNotePanel.setOpaque(false);
        paymentSecurityEncryptedText = new JLabel("All payment is encrypted and secure.");
        paymentSecurityStorageText = new JLabel("We use reliable encrypted storage to protect your personal data.");
        paymentSecurityNotePanel.add(paymentSecurityEncryptedText);
        paymentSecurityNotePanel.add(paymentSecurityStorageText);
        JPanel paymentIntroPanel = new JPanel(new BorderLayout(0, 2));
        paymentIntroPanel.setOpaque(false);
        paymentIntroPanel.add(paymentDetailsLabel, BorderLayout.NORTH);
        paymentIntroPanel.add(paymentSecurityNotePanel, BorderLayout.CENTER);
        contentPanel.add(paymentIntroPanel, BorderLayout.NORTH);

        cdetailsPanel = new JPanel(new BorderLayout());
        cdetailsPanel.setBackground(PANEL_BACKGROUND);
        cnumPanel = new JPanel(new GridBagLayout());
        cnumPanel.setBackground(PANEL_BACKGROUND);
        cnumPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        tfCnumber = new JTextField();
        tfHolderName = new JTextField();
        textField3 = new JTextField();
        textField4 = new JTextField();
        HolderNameError1 = createPaymentErrorLabel("Please enter the cardholder name.");
        CdNumError1 = createPaymentErrorLabel("Card Number can't be empty.");
        ExpiryDateError1 = createPaymentErrorLabel("Expiry Date can't be empty");
        CVVHolderError1 = createPaymentErrorLabel("CVV/CVC can't be empty");

        addPaymentFieldRow("CardNumber:", tfCnumber, CdNumError1, 0);
        addPaymentFieldRow("CardHolderName:", tfHolderName, HolderNameError1, 2);
        addPaymentFieldRow("ExpiryDate:", textField3, ExpiryDateError1, 4);
        addPaymentFieldRow("CVV:", textField4, CVVHolderError1, 6);

        pymentmethodpnl = new JPanel(new BorderLayout());
        JPanel paymentMethodList = new JPanel();
        paymentMethodList.setLayout(new BoxLayout(paymentMethodList, BoxLayout.Y_AXIS));
        paymentMethodList.setBackground(PANEL_BACKGROUND);
        VISAButton = createPaymentMethodButton("VISA", "/reservation/payment_details/visa-48x28.png");
        mastercardButton = createPaymentMethodButton("Mastercard", "/reservation/payment_details/mastercard-48x28.png");
        AmericanExpressButton = createPaymentMethodButton("American Express", "/reservation/payment_details/american-express.png");
        UnionPayButton = createPaymentMethodButton("Union Pay", "/reservation/payment_details/unionpay.png");
        JCBbutton = createPaymentMethodButton("JCB", "/reservation/payment_details/jcb.png");
        paymentMethodList.add(VISAButton);
        paymentMethodList.add(mastercardButton);
        paymentMethodList.add(AmericanExpressButton);
        paymentMethodList.add(UnionPayButton);
        paymentMethodList.add(JCBbutton);
        paymentMethodsScrollPane = new JScrollPane(
                paymentMethodList,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        paymentMethodsScrollPane.setPreferredSize(new Dimension(480, 132));
        pymentmethodpnl.add(paymentMethodsScrollPane, BorderLayout.CENTER);
        GridBagConstraints methodConstraints = new GridBagConstraints();
        methodConstraints.gridx = 0;
        methodConstraints.gridy = 8;
        methodConstraints.gridwidth = 2;
        methodConstraints.weightx = 1;
        methodConstraints.weighty = 1;
        methodConstraints.fill = GridBagConstraints.BOTH;
        methodConstraints.insets = new Insets(0, 0, 0, 0);
        cnumPanel.add(pymentmethodpnl, methodConstraints);

        prcspaymentpnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        prcspaymentpnl.setOpaque(false);
        processPaymentButton = new JButton("Process Payment");
        prcspaymentpnl.add(processPaymentButton);
        GridBagConstraints paymentButtonConstraints = new GridBagConstraints();
        paymentButtonConstraints.gridx = 0;
        paymentButtonConstraints.gridy = 10;
        paymentButtonConstraints.gridwidth = 2;
        paymentButtonConstraints.weightx = 1;
        paymentButtonConstraints.fill = GridBagConstraints.HORIZONTAL;
        paymentButtonConstraints.insets = new Insets(8, 0, 0, 0);
        cnumPanel.add(prcspaymentpnl, paymentButtonConstraints);

        JPanel priceSummaryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        priceSummaryPanel.setOpaque(false);
        priceSummaryPanel.add(new JLabel("Total Price to Pay:"));
        jlPrice = new JLabel(CurrencyFormatter.formatPeso(0));
        priceSummaryPanel.add(jlPrice);
        GridBagConstraints priceConstraints = new GridBagConstraints();
        priceConstraints.gridx = 0;
        priceConstraints.gridy = 11;
        priceConstraints.gridwidth = 2;
        priceConstraints.weightx = 1;
        priceConstraints.fill = GridBagConstraints.HORIZONTAL;
        cnumPanel.add(priceSummaryPanel, priceConstraints);
        cdetailsPanel.add(cnumPanel, BorderLayout.CENTER);
        contentPanel.add(cdetailsPanel, BorderLayout.CENTER);
        Dimension contentPreferredSize = contentPanel.getPreferredSize();
        contentPanel.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE.width, contentPreferredSize.height));
        contentPanel.setMaximumSize(new Dimension(PAYMENT_PANEL_SIZE.width, Integer.MAX_VALUE));
        JPanel centeredContentPanel = new JPanel(new GridBagLayout());
        centeredContentPanel.setOpaque(false);
        GridBagConstraints contentConstraints = new GridBagConstraints();
        contentConstraints.gridx = 0;
        contentConstraints.gridy = 0;
        contentConstraints.weightx = 1;
        contentConstraints.weighty = 1;
        contentConstraints.anchor = GridBagConstraints.NORTH;
        contentConstraints.fill = GridBagConstraints.VERTICAL;
        centeredContentPanel.add(contentPanel, contentConstraints);
        pnlMAIN.add(centeredContentPanel, BorderLayout.CENTER);
    }

    private void addPaymentFieldRow(String labelText, JTextField field, JLabel errorLabel, int row) {
        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(128, 30));
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_START;
        labelConstraints.insets = new Insets(1, 0, 1, 12);
        cnumPanel.add(label, labelConstraints);

        field.setPreferredSize(new Dimension(150, 30));
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 0));
        fieldPanel.setBackground(PANEL_BACKGROUND);
        fieldPanel.add(field, BorderLayout.CENTER);
        fieldPanel.add(errorLabel, BorderLayout.SOUTH);
        if (field == tfHolderName) {
            CdHolderNamePnl = fieldPanel;
        } else if (field == textField3) {
            expdatePanel = fieldPanel;
        } else if (field == textField4) {
            cvvpanel = fieldPanel;
        }
        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(1, 0, 1, 0);
        cnumPanel.add(fieldPanel, fieldConstraints);
    }

    private static JLabel createPaymentErrorLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        label.setForeground(ERROR_RED);
        label.setVisible(false);
        return label;
    }

    private static JButton createPaymentMethodButton(String text, String resourcePath) {
        URL iconUrl = Payment_Details.class.getResource(resourcePath);
        if (iconUrl == null) {
            throw new IllegalStateException("Could not find payment method icon: " + resourcePath);
        }
        JButton button = new JButton(text, new ImageIcon(iconUrl));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(450, 42));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return button;
    }

    //  Theme and payment method list scrollable.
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

    // To set up navigation and the checkout header.
    private void setupCheckoutHeader() {
        brandStripPanel.setBackground(new Color(20, 86, 155));
        brandStripPanel.setBorder(BorderFactory.createEmptyBorder());
        brandStripPanel.setLayout(new BorderLayout());
        brandStripPanel.removeAll();
        topNavigationBar = new TopNavigationBar(
                onHome, onAbout, TopNavigationBar.ActivePage.NONE, onBack, brandIdentityPanel
        );
        brandStripPanel.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE.width, 44));
        brandStripPanel.setMinimumSize(new Dimension(0, 44));
        brandStripPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        URL logoUrl = getClass().getResource("/reservation/Receipt/Logo.png");
        if (logoUrl == null) {
            throw new IllegalStateException("Could not find the Tempest logo resource.");
        }
        Image logoImage = new ImageIcon(logoUrl).getImage().getScaledInstance(22, 22, Image.SCALE_SMOOTH);
        brandLogo.setIcon(new ImageIcon(logoImage));
        brandLogo.setText("");
        brandLogo.setOpaque(false);
        brandLogo.setPreferredSize(new Dimension(22, 22));
        brandLogo.getAccessibleContext().setAccessibleName("Tempest Hotel");

        backButton.setText("\u2190");
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 19));
        backButton.setToolTipText("Back to Contact Information");
        backButton.setFocusPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setOpaque(false);
        backButton.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        backButton.setPreferredSize(new Dimension(24, 28));
        backButton.setEnabled(onBack != null);
        backButton.addActionListener(event -> {
            if (onBack != null) {
                onBack.run();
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

    // Share style for every comp.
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

    private void applyInputFieldBorder(JTextField field, Border border) {
        field.setBackground(INPUT_BACKGROUND);
        field.setCaretColor(ACCENT_BLUE);
        field.setSelectionColor(new Color(45, 93, 150));
        field.setSelectedTextColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                border,
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    private void styleInputField(JTextField field) {
        applyInputFieldBorder(field, BorderFactory.createLineBorder(NORMAL_BORDER_COLOR, 1));
        boolean showingHint = Boolean.TRUE.equals(field.getClientProperty("showingHint"));
        field.setForeground(showingHint ? HINT_GRAY : TEXT_PRIMARY);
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

    private void setPlaceholderText(JTextField field, String hint) {
        field.putClientProperty("showingHint", true);
        field.setText(hint);
        field.setForeground(HINT_GRAY);
    }

    // Keep the selected payment method highlighted.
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

    // Update displayed total.
    public JPanel getRootPanel() {
        return rootPanel;
    }

    private static JPanel createCenteredRootPanel(JPanel form) {
        form.setPreferredSize(new Dimension(PAYMENT_PANEL_SIZE));
        form.setMinimumSize(new Dimension(PAYMENT_PANEL_SIZE));
        form.setMaximumSize(new Dimension(PAYMENT_PANEL_SIZE.width, PAYMENT_PANEL_SIZE.height));

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(BACKGROUND);
        container.setPreferredSize(new Dimension(620, PAYMENT_PANEL_SIZE.height));
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BACKGROUND);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.anchor = GridBagConstraints.NORTH;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        content.add(form, constraints);
        JScrollPane scrollPane = new JScrollPane(
                content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BACKGROUND);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        container.add(scrollPane, BorderLayout.CENTER);
        return container;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
        if (jlPrice != null) {
            jlPrice.setText(CurrencyFormatter.formatPeso(totalPrice));
        }
    }

    private Component getParentComponent() {
        return SwingUtilities.getWindowAncestor(pnlMAIN);
    }

    // Handles card input, validation, and masking.
    private void resetForm() {
        selectedPaymentMethod = null;
        setPaymentMethodButtonState(null);
        clearAllErrors();
        setPlaceholderText(tfHolderName, NAME_HINT);
        setPlaceholderText(tfCnumber, CARD_HINT);
        setPlaceholderText(textField3, EXPIRY_HINT);
        showCvvHint();
    }

    private void setupMaskedCvvField() {
        showCvvHint();
        setupCvvInputFilter(textField4);

        textField4.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (actualCvvDigits.isEmpty() && Boolean.TRUE.equals(textField4.getClientProperty("showingHint"))) {
                    textField4.putClientProperty("showingHint", false);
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
        textField4.putClientProperty("showingHint", true);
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
                    showCvvHint();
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
                        // Ignore characters other than digits and mask symbols.
                        return;
                    }
                }

                if (nextDigits.length() > 3) {
                    return;
                }

                actualCvvDigits = nextDigits.toString();
                boolean hasDigits = !actualCvvDigits.isEmpty();
                textField4.putClientProperty("showingHint", !hasDigits && !textField4.isFocusOwner());
                setCvvDisplay(hasDigits ? maskDigits(actualCvvDigits) : (textField4.isFocusOwner() ? "" : CVV_HINT));
                textField4.setForeground(hasDigits || textField4.isFocusOwner() ? TEXT_PRIMARY : HINT_GRAY);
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

    static boolean isValidExpiry(String expiryDate) {
        if (expiryDate == null || !expiryDate.matches("\\d{2}/\\d{2}")) {
            return false;
        }
        String[] parts = expiryDate.split("/");
        int month = Integer.parseInt(parts[0]);
        if (month < 1 || month > 12) {
            return false;
        }

        YearMonth currentMonth = YearMonth.now();
        int currentCentury = currentMonth.getYear() / 100 * 100;
        // Interpret a two-digit expiry year in the current century.
        YearMonth expiryMonth = YearMonth.of(currentCentury + Integer.parseInt(parts[1]), month);
        return !expiryMonth.isBefore(currentMonth);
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
        setPlaceholderText(field, hint);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (Boolean.TRUE.equals(field.getClientProperty("showingHint"))) {
                    field.putClientProperty("showingHint", false);
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    setPlaceholderText(field, hint);
                }
            }
        });
    }


    private String getFieldInput(JTextField field, String hint) {
        String value = field.getText().trim();
        if (Boolean.TRUE.equals(field.getClientProperty("showingHint")) || value.equals(hint)) {
            return "";
        }
        return value;
    }

    // Show validation messages beside the relevant field.
    private void showErrorLabel(JLabel label, JTextField field, String message) {
        if (field != null) {
            applyInputFieldBorder(field, BorderFactory.createLineBorder(ERROR_RED, 2));
        }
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