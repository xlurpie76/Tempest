package reservation.contact;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContactInfoForm {
    private static final Color BG_CHARCOAL = Color.decode("#343739");
    private static final Color NAVY_ACCENT = Color.decode("#003d7f");
    private static final Color MIST_FILL = Color.decode("#cdd5d7");
    private static final Color BORDER_GREY = Color.decode("#7a8085");
    private static final Color SKY_ACCENT = Color.decode("#96c6fa");
    private static final Color WHITE_SURFACE = Color.decode("#ffffff");
    private static final Color INK_BLACK = Color.decode("#000000");

    private JPanel panel1;
    private JTextField tfLastName;
    private JTextField tfFirstName;
    private JTextField tfPhoneNum;
    private JTextField tfEmailAdd;
    private JTextField tfAddress;
    private JComboBox<String> cbAddress; // Province or region
    private JComboBox<String> cbCity;    // City options depend on the selected province or region
    private JButton btnSubmit;
    private JButton btnBack;
    private JLabel tlPhoneNum;
    private JLabel tlEmailAdd;
    private JLabel tlAddress;
    private JLabel tlCity;
    private JLabel tlFirstName;
    private JLabel tlLastName;
    private JLabel tlContactInfo;

    private Map<String, String[]> locationMap;
    private Runnable onBackAction;
    private Runnable onSubmitSuccessAction;

    public ContactInfoForm() {
        this(null, null);
    }

    public ContactInfoForm(Runnable onBackAction, Runnable onSubmitSuccessAction) {
        this.onBackAction = onBackAction;
        this.onSubmitSuccessAction = onSubmitSuccessAction;

        initializeComponents();
        initLocationData();
        setupLocationComboBoxes();
        initHeaderLogo();
        initListeners();
    }

    private void initializeComponents() {
        panel1 = new JPanel(new BorderLayout(0, 20));
        panel1.setOpaque(true);
        panel1.setBackground(BG_CHARCOAL);
        panel1.setBorder(BorderFactory.createEmptyBorder(18, 28, 22, 28));

        tlContactInfo = new JLabel("CONTACT INFO");
        tlContactInfo.setOpaque(true);
        tlContactInfo.setBackground(NAVY_ACCENT);
        tlContactInfo.setForeground(WHITE_SURFACE);
        tlContactInfo.setFont(new Font("Segoe UI Black", Font.BOLD, 16));
        tlContactInfo.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        panel1.add(tlContactInfo, BorderLayout.NORTH);

        tlLastName = new JLabel("Last Name*");
        tlFirstName = new JLabel("First Name*");
        tfLastName = new JTextField();
        tfFirstName = new JTextField();
        tlPhoneNum = new JLabel("Phone Number*");
        tlEmailAdd = new JLabel("Email Address*");
        tfPhoneNum = new JTextField();
        tfEmailAdd = new JTextField();
        tlAddress = new JLabel("Address*");
        tlCity = new JLabel("City*");
        cbAddress = new JComboBox<>();
        cbCity = new JComboBox<>();

        JPanel fieldsPanel = new JPanel(new GridLayout(3, 1, 0, 12));
        fieldsPanel.setOpaque(false);
        fieldsPanel.add(createFieldRow(
                tlLastName, tfLastName, tlFirstName, tfFirstName
        ));
        fieldsPanel.add(createFieldRow(
                tlPhoneNum, tfPhoneNum, tlEmailAdd, tfEmailAdd
        ));
        fieldsPanel.add(createFieldRow(
                tlAddress, cbAddress, tlCity, cbCity
        ));
        for (JLabel label : new JLabel[]{
                tlLastName, tlFirstName, tlPhoneNum, tlEmailAdd, tlAddress, tlCity
        }) {
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(WHITE_SURFACE);
        }
        for (JTextField field : new JTextField[]{
                tfLastName, tfFirstName, tfPhoneNum, tfEmailAdd
        }) {
            field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            field.setBackground(MIST_FILL);
            field.setForeground(INK_BLACK);
            field.setCaretColor(INK_BLACK);
            field.setPreferredSize(new Dimension(210, 30));
            field.setBorder(createTextFieldBorder());
        }
        styleLocationComboBox(cbAddress);
        styleLocationComboBox(cbCity);
        panel1.add(fieldsPanel, BorderLayout.CENTER);

        btnBack = new JButton("Back");
        btnSubmit = new JButton("Submit");
        styleActionButtons();
        JPanel actionsPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.add(btnBack);
        actionsPanel.add(btnSubmit);
        panel1.add(actionsPanel, BorderLayout.SOUTH);
    }

    private JPanel createFieldRow(
            JLabel leftLabel,
            JComponent leftField,
            JLabel rightLabel,
            JComponent rightField
    ) {
        JPanel row = new JPanel(new GridLayout(2, 2, 12, 6));
        row.setOpaque(false);
        row.add(leftLabel);
        row.add(rightLabel);
        row.add(leftField);
        row.add(rightField);
        return row;
    }

    private void initHeaderLogo() {
        if (tlContactInfo == null) {
            return;
        }

        tlContactInfo.setIconTextGap(12);

        java.net.URL logoUrl = getClass().getResource("/reservation/room/tlogo.png");
        if (logoUrl != null) {
            ImageIcon rawIcon = new ImageIcon(logoUrl);
            Image scaledImg = rawIcon.getImage().getScaledInstance(42, 34, Image.SCALE_SMOOTH);
            tlContactInfo.setIcon(new ImageIcon(scaledImg));
        }
    }

    private void styleActionButtons() {
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBack.setBackground(BG_CHARCOAL);
        btnBack.setForeground(WHITE_SURFACE);
        btnBack.setFocusPainted(false);
        btnBack.setContentAreaFilled(false);
        btnBack.setOpaque(true);
        btnBack.setPreferredSize(new Dimension(210, 32));
        btnBack.setBorder(new LineBorder(BORDER_GREY, 1));

        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSubmit.setBackground(NAVY_ACCENT);
        btnSubmit.setForeground(WHITE_SURFACE);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setContentAreaFilled(true);
        btnSubmit.setOpaque(true);
        btnSubmit.setPreferredSize(new Dimension(210, 32));
        btnSubmit.setBorder(new LineBorder(SKY_ACCENT, 1));
    }

    private static void styleLocationComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setBackground(MIST_FILL);
        comboBox.setForeground(INK_BLACK);
        comboBox.setPreferredSize(new Dimension(210, 30));
        comboBox.setBorder(new LineBorder(BORDER_GREY, 1));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, cellHasFocus
                );
                label.setOpaque(true);
                label.setBackground(selected ? NAVY_ACCENT : MIST_FILL);
                label.setForeground(selected ? WHITE_SURFACE : INK_BLACK);
                return label;
            }
        });
    }

    private static javax.swing.border.Border createTextFieldBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GREY, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        );
    }

    public JPanel getRootPanel() {
        return panel1;
    }

    public void setOnBackAction(Runnable onBackAction) {
        this.onBackAction = onBackAction;
    }

    public void setOnSubmitSuccessAction(Runnable onSubmitSuccessAction) {
        this.onSubmitSuccessAction = onSubmitSuccessAction;
    }

    public String getFullName() {
        String first = tfFirstName != null ? tfFirstName.getText().trim() : "";
        String last = tfLastName != null ? tfLastName.getText().trim() : "";
        return (first + " " + last).trim();
    }

    public String getPhoneNum() {
        return tfPhoneNum != null ? tfPhoneNum.getText().trim() : "";
    }

    public String getEmailAdd() {
        return tfEmailAdd != null ? tfEmailAdd.getText().trim() : "";
    }

    public String getLocationAddress() {
        return formatLocationAddress(
                cbCity != null ? (String) cbCity.getSelectedItem() : null,
                cbAddress != null ? (String) cbAddress.getSelectedItem() : null
        );
    }

    static String formatLocationAddress(String city, String province) {
        List<String> addressParts = new ArrayList<>();
        addAddressPart(addressParts, city);
        addAddressPart(addressParts, province);
        return String.join(", ", addressParts);
    }

    private static void addAddressPart(List<String> addressParts, String value) {
        if (value == null) {
            return;
        }
        String part = value.trim();
        if (!part.isEmpty()
                && !part.equals("Select Province")
                && !part.equals("Select City")
                && !part.equals("Select City First")) {
            addressParts.add(part);
        }
    }

    private void initLocationData() {
        locationMap = new HashMap<>();

        String[] cebuLocations = {
                "Select City",
                "Cebu City",
                "Mandaue City",
                "Lapu-Lapu City",
                "Talisay City",
                "Danao City",
                "Toledo City",
                "Consolation",
                "Liloan",
                "Compostela"
        };

        locationMap.put("Cebu", cebuLocations);
    }

    private void setupLocationComboBoxes() {
        String[] provinces = {"Select Province", "Cebu"};
        cbAddress.setModel(new DefaultComboBoxModel<>(provinces));
        cbCity.setModel(new DefaultComboBoxModel<>(new String[]{"Select City First"}));
        cbCity.setEnabled(false);

        cbAddress.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selectedProvince = (String) cbAddress.getSelectedItem();
                if (locationMap.containsKey(selectedProvince)) {
                    String[] cities = locationMap.get(selectedProvince);
                    cbCity.setModel(new DefaultComboBoxModel<>(cities));
                    cbCity.setEnabled(true);
                } else {
                    cbCity.setModel(new DefaultComboBoxModel<>(new String[]{"Select City First"}));
                    cbCity.setEnabled(false);
                }
            }
        });
    }

    private void initListeners() {
        btnSubmit.addActionListener(e -> {
            resetFieldBorders();

            String lastName = tfLastName.getText().trim();
            String firstName = tfFirstName.getText().trim();
            String phone = tfPhoneNum.getText().trim();
            String email = tfEmailAdd.getText().trim().toLowerCase();
            String province = (String) cbAddress.getSelectedItem();
            String city = (String) cbCity.getSelectedItem();

            StringBuilder errorMessages = new StringBuilder();
            boolean hasErrors = false;

            if (lastName.isEmpty()) {
                showFieldErrorHighlight(tfLastName);
                errorMessages.append("- Last Name is required.\n");
                hasErrors = true;
            } else if (!lastName.matches("^[a-zA-Z\\s-]+$")) {
                showFieldErrorHighlight(tfLastName);
                errorMessages.append("- Last Name must contain only letters.\n");
                hasErrors = true;
            }

            if (firstName.isEmpty()) {
                showFieldErrorHighlight(tfFirstName);
                errorMessages.append("- First Name is required.\n");
                hasErrors = true;
            } else if (!firstName.matches("^[a-zA-Z\\s-]+$")) {
                showFieldErrorHighlight(tfFirstName);
                errorMessages.append("- First Name must contain only letters.\n");
                hasErrors = true;
            }

            if (phone.isEmpty()) {
                showFieldErrorHighlight(tfPhoneNum);
                errorMessages.append("- Phone Number is required.\n");
                hasErrors = true;
            } else if (!phone.matches("^\\+?[0-9]{8,11}$")) {
                showFieldErrorHighlight(tfPhoneNum);
                errorMessages.append("- Enter a valid Phone Number (8-11 digits).\n");
                hasErrors = true;
            }

            String emailRegex = "^[\\w.-]+@(" +
                    "gmail\\.com|googlemail\\.com|" +
                    "outlook\\.com|hotmail\\.com|live\\.com|" +
                    "yahoo\\.com(?:\\.ph)?|" +
                    "icloud\\.com|me\\.com|mac\\.com|" +
                    "aol\\.com" +
                    ")$";

            if (email.isEmpty()) {
                showFieldErrorHighlight(tfEmailAdd);
                errorMessages.append("- Email Address is required.\n");
                hasErrors = true;
            } else if (!email.matches(emailRegex)) {
                showFieldErrorHighlight(tfEmailAdd);
                errorMessages.append("- Please enter a valid email from a trusted provider\n  (e.g., Gmail, Outlook, Yahoo, iCloud, AOL).\n");
                hasErrors = true;
            }

            if (province == null || province.equals("Select Province")) {
                cbAddress.setBorder(new LineBorder(Color.RED, 2));
                errorMessages.append("- Please select a Province.\n");
                hasErrors = true;
            }

            if (city == null || city.equals("Select City") || city.equals("Select City First")) {
                cbCity.setBorder(new LineBorder(Color.RED, 2));
                errorMessages.append("- Please select a valid City.\n");
                hasErrors = true;
            }

            if (hasErrors) {
                JOptionPane.showMessageDialog(
                        panel1,
                        "Please fix the following errors:\n\n" + errorMessages,
                        "Multiple Input Errors",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            String summary = "Reservation Confirmed!\n\n" +
                    "Name: " + firstName + " " + lastName + "\n" +
                    "Phone: " + phone + "\n" +
                    "Email: " + email + "\n" +
                    "Location: " + city + ", " + province;

            JOptionPane.showMessageDialog(
                    panel1,
                    summary,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (onSubmitSuccessAction != null) {
                onSubmitSuccessAction.run();
            }
        });

        btnBack.addActionListener(e -> {
            resetFormFields();
            if (onBackAction != null) {
                onBackAction.run();
            }
        });
    }

    public void resetFormFields() {
        resetFieldBorders();
        tfLastName.setText("");
        tfFirstName.setText("");
        tfPhoneNum.setText("");
        tfEmailAdd.setText("");
        if (tfAddress != null) {
            tfAddress.setText("");
        }
        cbAddress.setSelectedIndex(0);
        cbCity.setSelectedIndex(0);
        cbCity.setEnabled(false);
    }

    private void showFieldErrorHighlight(JTextField field) {
        field.setBorder(new LineBorder(Color.RED, 2));
    }

    private void resetFieldBorders() {
        tfLastName.setBorder(createTextFieldBorder());
        tfFirstName.setBorder(createTextFieldBorder());
        tfPhoneNum.setBorder(createTextFieldBorder());
        tfEmailAdd.setBorder(createTextFieldBorder());
        cbAddress.setBorder(new LineBorder(BORDER_GREY, 1));
        cbCity.setBorder(new LineBorder(BORDER_GREY, 1));
    }
}