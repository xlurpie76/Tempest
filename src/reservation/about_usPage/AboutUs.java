package reservation.about_usPage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import reservation.shared_designcomponents.TopNavigationBar;
import java.awt.*;
import java.net.URL;

public final class AboutUs {
    private static final Color BACKGROUND = new Color(11, 18, 32);
    private static final Color CARD_BACKGROUND = new Color(17, 28, 46);
    private static final Color ACCENT_BLUE = new Color(56, 139, 253);
    private static final Color TEXT_PRIMARY = new Color(230, 237, 243);
    private static final Color TEXT_MUTED = new Color(174, 186, 203);
    private static final Color BORDER = new Color(48, 63, 82);

    private JPanel pnlMAIN;
    private JPanel brandStripPanel;
    private JPanel brandIdentityPanel;
    private JLabel brandLogo;
    private JButton backButton;
    private JPanel contentPanel;
    private JLabel titleLabel;
    private JLabel introLabel;
    private JPanel stepsPanel;
    private JLabel receiptLabel;

    private final Runnable onHome;
    private final Runnable onBack;
    private final Runnable onAbout;

    public AboutUs(Runnable onHome, Runnable onBack) {
        this(onHome, onBack, null);
    }

    public AboutUs(Runnable onHome, Runnable onBack, Runnable onAbout) {
        this.onHome = onHome;
        this.onBack = onBack;
        this.onAbout = onAbout;
        if (pnlMAIN == null) {
            initializeFormComponents();
        }
        rebuildPageLayout();
        configureHeader();
        configureContent();
    }

    public JPanel getRootPanel() {
        return pnlMAIN;
    }

    private void rebuildPageLayout() {
        pnlMAIN.setLayout(new BorderLayout());
        pnlMAIN.setBackground(BACKGROUND);
        pnlMAIN.setPreferredSize(new Dimension(1100, 600));
        pnlMAIN.removeAll();

        brandStripPanel.setLayout(new BorderLayout());
        brandStripPanel.setBackground(new Color(20, 86, 155));
        brandStripPanel.setBorder(BorderFactory.createEmptyBorder());
        brandStripPanel.setPreferredSize(new Dimension(1, 44));
        brandStripPanel.removeAll();

        brandIdentityPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
        brandIdentityPanel.setOpaque(false);
        brandIdentityPanel.removeAll();
        brandIdentityPanel.add(backButton);
        brandIdentityPanel.add(brandLogo);

        brandStripPanel.add(
                new TopNavigationBar(
                        onHome, onAbout, TopNavigationBar.ActivePage.ABOUT, onBack, brandIdentityPanel
                ),
                BorderLayout.CENTER
        );
        pnlMAIN.add(brandStripPanel, BorderLayout.NORTH);

        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBackground(BACKGROUND);
        contentPanel.removeAll();
        pnlMAIN.add(contentPanel, BorderLayout.CENTER);

        stepsPanel.setLayout(new GridLayout(1, 3, 14, 0));
        stepsPanel.removeAll();
    }

    private void initializeFormComponents() {
        pnlMAIN = new JPanel(new BorderLayout());
        pnlMAIN.setBackground(BACKGROUND);
        pnlMAIN.setPreferredSize(new Dimension(1100, 600));

        brandStripPanel = new JPanel();
        brandIdentityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        brandIdentityPanel.setOpaque(false);
        backButton = new JButton("\u2190");
        brandLogo = new JLabel();

        contentPanel = new JPanel();
        titleLabel = new JLabel();
        introLabel = new JLabel();
        stepsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        receiptLabel = new JLabel();
    }

    private void configureHeader() {
        URL logoUrl = getClass().getResource("/reservation/Receipt/Logo.png");
        if (logoUrl != null) {
            Image image = new ImageIcon(logoUrl).getImage()
                    .getScaledInstance(22, 22, Image.SCALE_SMOOTH);
            brandLogo.setIcon(new ImageIcon(image));
        }
        brandLogo.setText("");
        brandLogo.setForeground(Color.WHITE);
        brandLogo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        brandLogo.setPreferredSize(new Dimension(22, 22));
        brandLogo.getAccessibleContext().setAccessibleName("Tempest Hotel");

        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 19));
        backButton.setFocusPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setOpaque(false);
        backButton.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        backButton.setPreferredSize(new Dimension(24, 28));
        backButton.setToolTipText("Return to checkout");
        backButton.setEnabled(onBack != null);
        backButton.addActionListener(event -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        brandIdentityPanel.setOpaque(false);
    }

    private void configureContent() {
        JPanel pageContent = new JPanel();
        pageContent.setOpaque(false);
        pageContent.setLayout(new BoxLayout(pageContent, BoxLayout.Y_AXIS));
        pageContent.setBorder(new EmptyBorder(35, 44, 35, 44));

        titleLabel.setText("A simpler way to stay");
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageContent.add(titleLabel);
        pageContent.add(Box.createVerticalStrut(10));

        introLabel.setText("<html><div style='width:820px'>Tempest Hotel brings the entire reservation "
                + "process into one clear experience. Browse available rooms, choose your dates, share "
                + "your contact details, and complete payment - all step by step.</div></html>");
        introLabel.setForeground(TEXT_MUTED);
        introLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        introLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageContent.add(introLabel);
        pageContent.add(Box.createVerticalStrut(28));

        JLabel stepsHeading = new JLabel("YOUR STAY, MADE SIMPLE");
        stepsHeading.setForeground(ACCENT_BLUE);
        stepsHeading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        stepsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageContent.add(stepsHeading);
        pageContent.add(Box.createVerticalStrut(12));

        stepsPanel.setOpaque(false);
        stepsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepsPanel.add(createStepCard("01", "Browse rooms",
                "Explore available rooms and find the stay that suits you."));
        stepsPanel.add(createStepCard("02", "Choose your dates",
                "Select your preferred arrival and departure dates."));
        stepsPanel.add(createStepCard("03", "Book with confidence",
                "Add your contact and payment details to complete your booking."));
        stepsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        pageContent.add(stepsPanel);
        pageContent.add(Box.createVerticalStrut(20));

        receiptLabel.setText("<html><div style='width:820px'><b>Everything in one place.</b> "
                + "After checkout, you receive a receipt with your reservation details as confirmation. "
                + "The organized, step-by-step process makes booking more convenient and accessible "
                + "for guests and reservation personnel alike.</div></html>");
        receiptLabel.setForeground(TEXT_PRIMARY);
        receiptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        receiptLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(14, 16, 14, 16)
        ));
        receiptLabel.setOpaque(true);
        receiptLabel.setBackground(CARD_BACKGROUND);
        receiptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageContent.add(receiptLabel);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.NORTH;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        contentPanel.removeAll();
        contentPanel.add(pageContent, constraints);
    }

    private static JPanel createStepCard(String number, String title, String description) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel numberLabel = new JLabel(number);
        numberLabel.setForeground(ACCENT_BLUE);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        card.add(numberLabel);
        card.add(Box.createVerticalStrut(6));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));

        JLabel descriptionLabel = new JLabel("<html><div style='width:200px'>"
                + description + "</div></html>");
        descriptionLabel.setForeground(TEXT_MUTED);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        card.add(descriptionLabel);
        return card;
    }

}
