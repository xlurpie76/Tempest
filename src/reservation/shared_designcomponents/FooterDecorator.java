package reservation.shared_designcomponents;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;
import java.time.Year;

public final class FooterDecorator extends JPanel {
    private static final Color FOOTER_BACKGROUND = new Color(13, 23, 38);
    private static final Color FOOTER_BORDER = new Color(48, 63, 82);
    private static final Color FOOTER_TEXT = new Color(198, 208, 221);

    private JPanel footerPanel;
    private JLabel brandLabel;
    private JLabel demoNoticeLabel;
    private JLabel visaLabel;
    private JLabel mastercardLabel;
    private JLabel americanExpressLabel;
    private JLabel unionPayLabel;
    private JLabel jcbLabel;

    public FooterDecorator(JComponent page) {
        super(new BorderLayout());
        if (footerPanel == null) {
            initializeFooterComponents();
        }
        configureFooter();
        setBackground(FOOTER_BACKGROUND);
        add(page, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    public JPanel getFooterPanel() {
        return footerPanel;
    }

    private void initializeFooterComponents() {
        footerPanel = new JPanel(new GridBagLayout());
        brandLabel = new JLabel();
        demoNoticeLabel = new JLabel();
        visaLabel = new JLabel();
        mastercardLabel = new JLabel();
        americanExpressLabel = new JLabel();
        unionPayLabel = new JLabel();
        jcbLabel = new JLabel();

        addFooterComponent(brandLabel, 0, 0, 0.0);
        addFooterComponent(demoNoticeLabel, 1, 0, 1.0);
        addFooterComponent(visaLabel, 2, 0, 0.0);
        addFooterComponent(mastercardLabel, 3, 0, 0.0);
        addFooterComponent(americanExpressLabel, 4, 0, 0.0);
        addFooterComponent(unionPayLabel, 5, 0, 0.0);
        addFooterComponent(jcbLabel, 6, 0, 0.0);
    }

    private void addFooterComponent(JComponent component, int column, int row, double weightX) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.weightx = weightX;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(0, column == 0 ? 0 : 3, 0, 0);
        footerPanel.add(component, constraints);
    }

    private void configureFooter() {
        footerPanel.setBackground(FOOTER_BACKGROUND);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, FOOTER_BORDER),
                new EmptyBorder(6, 12, 6, 12)
        ));
        footerPanel.setPreferredSize(new Dimension(1, 48));

        brandLabel.setText("\u00a9 " + Year.now().getValue() + " Tempest Hotel");
        brandLabel.setForeground(FOOTER_TEXT);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        URL logoUrl = FooterDecorator.class.getResource("/reservation/Receipt/Logo.png");
        if (logoUrl != null) {
            brandLabel.setIcon(new ImageIcon(new ImageIcon(logoUrl).getImage()
                    .getScaledInstance(22, 22, Image.SCALE_SMOOTH)));
            brandLabel.setIconTextGap(7);
        }

        demoNoticeLabel.setText("Demo checkout only - no real card charges");
        demoNoticeLabel.setForeground(FOOTER_TEXT);
        demoNoticeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        demoNoticeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        configurePaymentMark(visaLabel, "VISA", "/reservation/payment_details/visa-48x28.png");
        configurePaymentMark(
                mastercardLabel,
                "Mastercard",
                "/reservation/payment_details/mastercard-48x28.png"
        );
        configurePaymentMark(
                americanExpressLabel,
                "American Express",
                "/reservation/payment_details/american-express.png"
        );
        configurePaymentMark(
                unionPayLabel,
                "UnionPay",
                "/reservation/payment_details/unionpay.png"
        );
        configurePaymentMark(jcbLabel, "JCB", "/reservation/payment_details/jcb.png");
    }

    private static void configurePaymentMark(JLabel label, String name, String resourcePath) {
        URL imageUrl = FooterDecorator.class.getResource(resourcePath);
        if (imageUrl == null) {
            throw new IllegalStateException("Could not find payment brand image: " + resourcePath);
        }
        Image image = new ImageIcon(imageUrl).getImage()
                .getScaledInstance(34, 20, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(image));
        label.setPreferredSize(new Dimension(34, 22));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setToolTipText(name + " (demo only)");
        label.getAccessibleContext().setAccessibleName(name + " demo payment mark");
    }
}
