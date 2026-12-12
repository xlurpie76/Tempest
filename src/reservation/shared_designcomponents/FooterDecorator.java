package reservation.shared_designcomponents;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.time.Year;

public final class FooterDecorator extends JPanel {
    private static final Color FOOTER_BACKGROUND = new Color(13, 23, 38);
    private static final Color FOOTER_BORDER = new Color(48, 63, 82);
    private static final Color FOOTER_TEXT = new Color(198, 208, 221);
    private static final int PAYMENT_MARK_MAX_WIDTH = 42;
    private static final int PAYMENT_MARK_MAX_HEIGHT = 22;
    private static final int PAYMENT_MARK_SLOT_HEIGHT = 28;
    private static final int PAYMENT_MARK_GAP = 8;

    private JPanel footerPanel;
    private JLabel brandLabel;
    private JPanel footerSpacer;
    private JPanel paymentMarksPanel;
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
        footerSpacer = new JPanel();
        footerSpacer.setOpaque(false);
        paymentMarksPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, PAYMENT_MARK_GAP, 0));
        paymentMarksPanel.setOpaque(false);
        visaLabel = new JLabel();
        mastercardLabel = new JLabel();
        americanExpressLabel = new JLabel();
        unionPayLabel = new JLabel();
        jcbLabel = new JLabel();

        paymentMarksPanel.add(visaLabel);
        paymentMarksPanel.add(mastercardLabel);
        paymentMarksPanel.add(americanExpressLabel);
        paymentMarksPanel.add(unionPayLabel);
        paymentMarksPanel.add(jcbLabel);

        addFooterComponent(brandLabel, 0, 0, 0.0);
        addFooterComponent(footerSpacer, 1, 0, 1.0);
        addFooterComponent(paymentMarksPanel, 2, 0, 0.0);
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
        paymentMarksPanel.setPreferredSize(new Dimension(
                paymentMarksPanel.getPreferredSize().width,
                PAYMENT_MARK_SLOT_HEIGHT
        ));
    }

    private static void configurePaymentMark(JLabel label, String name, String resourcePath) {
        URL imageUrl = FooterDecorator.class.getResource(resourcePath);
        if (imageUrl == null) {
            throw new IllegalStateException("Could not find payment brand image: " + resourcePath);
        }
        BufferedImage icon = loadNormalizedPaymentMark(imageUrl, resourcePath);
        label.setIcon(new ImageIcon(icon));
        Dimension labelSize = new Dimension(icon.getWidth(), PAYMENT_MARK_SLOT_HEIGHT);
        label.setPreferredSize(labelSize);
        label.setMinimumSize(labelSize);
        label.setMaximumSize(labelSize);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setToolTipText(name + " (demo only)");
        label.getAccessibleContext().setAccessibleName(name + " demo payment mark");
    }

    private static BufferedImage loadNormalizedPaymentMark(URL imageUrl, String resourcePath) {
        BufferedImage source;
        try {
            source = ImageIO.read(imageUrl);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read payment brand image: " + resourcePath, exception);
        }
        if (source == null) {
            throw new IllegalStateException("Unsupported payment brand image: " + resourcePath);
        }

        int minX = source.getWidth();
        int minY = source.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                if ((source.getRGB(x, y) >>> 24) > 8) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            throw new IllegalStateException("Payment brand image is transparent: " + resourcePath);
        }

        BufferedImage cropped = source.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
        double scale = Math.min(
                PAYMENT_MARK_MAX_WIDTH / (double) cropped.getWidth(),
                PAYMENT_MARK_MAX_HEIGHT / (double) cropped.getHeight()
        );
        int width = Math.max(1, (int) Math.round(cropped.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(cropped.getHeight() * scale));
        BufferedImage normalized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = normalized.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(cropped, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return normalized;
    }
}
