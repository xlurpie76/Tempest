package reservation.shared_designcomponents;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.net.URL;

public final class TopNavigationBar extends JPanel {
    public enum ActivePage {
        HOME,
        ABOUT,
        NONE
    }

    private static final Color BAR_BLUE = new Color(20, 86, 155);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color FOCUS_BLUE = new Color(188, 222, 255);

    private final JButton homeButton;
    private final JButton aboutButton;
    private final JPanel brandArea;
    private final JLabel brandLabel;
    private final JPanel navigationArea;
    private final JPanel rightSpacer;
    private final Runnable onHome;
    private final Runnable onAbout;
    private final Image logoImage;
    private JButton backButton;
    private JLabel brandLogo;
    private ActivePage activePage;
    private int logoSize = -1;
    private int brandFontSize = -1;
    private int backFontSize = -1;
    private int backButtonWidth = -1;
    private int backButtonHeight = -1;
    private int navigationFontSize = -1;
    private int navigationPadding = -1;
    private int navigationGap = -1;

    public TopNavigationBar(Runnable onHome, Runnable onAbout, ActivePage activePage) {
        this(onHome, onAbout, activePage, null, null);
    }

    public TopNavigationBar(
            Runnable onHome,
            Runnable onAbout,
            ActivePage activePage,
            Runnable onBack
    ) {
        this(onHome, onAbout, activePage, onBack, null);
    }

    public TopNavigationBar(
            Runnable onHome,
            Runnable onAbout,
            ActivePage activePage,
            Runnable onBack,
            JPanel existingBrandArea
    ) {
        super(null);
        this.onHome = onHome;
        this.onAbout = onAbout;
        this.activePage = activePage != null ? activePage : ActivePage.NONE;
        setOpaque(true);
        setBackground(BAR_BLUE);
        setPreferredSize(new Dimension(1, 44));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, FOCUS_BLUE));

        URL logoUrl = TopNavigationBar.class.getResource("/reservation/Receipt/Logo.png");
        logoImage = logoUrl != null ? new ImageIcon(logoUrl).getImage() : null;
        brandLabel = createBrandLabel();
        if (existingBrandArea != null) {
            brandArea = existingBrandArea;
            backButton = findBackButton(brandArea);
            brandLogo = findBrandLogo(brandArea);
            if (brandLogo == null) {
                throw new IllegalStateException("The shared header brand area is missing its logo label.");
            }
        } else {
            brandArea = createBrandArea(onBack);
        }
        brandArea.setOpaque(false);
        brandArea.setLayout(new VerticallyCenteredFlowLayout(FlowLayout.LEFT, 3, 0));
        brandArea.setBorder(new EmptyBorder(0, 2, 0, 0));
        if (existingBrandArea != null) {
            brandArea.add(brandLabel);
        }

        homeButton = createButton("Home", "Return to room selection", onHome);
        aboutButton = createButton("About Us", "Learn about Tempest Hotel", onAbout);
        addFocusStyling(homeButton, ActivePage.HOME);
        addFocusStyling(aboutButton, ActivePage.ABOUT);

        navigationArea = new JPanel();
        navigationArea.setOpaque(false);
        navigationArea.add(homeButton);
        navigationArea.add(aboutButton);
        navigationArea.setBackground(BAR_BLUE);

        rightSpacer = new JPanel();
        rightSpacer.setOpaque(false);
        rightSpacer.setBackground(BAR_BLUE);

        add(brandArea);
        add(navigationArea);
        add(rightSpacer);
        updateResponsiveMetrics(1100, 44);
        updateButtonStyles();
    }

    public void setActivePage(ActivePage activePage) {
        this.activePage = activePage != null ? activePage : ActivePage.NONE;
        updateButtonStyles();
    }

    @Override
    public void doLayout() {
        Insets insets = getInsets();
        int width = getWidth() - insets.left - insets.right;
        int height = getHeight() - insets.top - insets.bottom;
        updateResponsiveMetrics(width, height);
        int sideWidth = width / 8;
        int brandWidth = Math.min(Math.max(sideWidth, brandArea.getPreferredSize().width), width / 3);
        int centerWidth = width - 2 * sideWidth;
        brandArea.setBounds(insets.left, insets.top, brandWidth, height);
        navigationArea.setBounds(insets.left + sideWidth, insets.top, centerWidth, height);
        rightSpacer.setBounds(insets.left + sideWidth + centerWidth, insets.top, sideWidth, height);
    }

    private JPanel createBrandArea(Runnable onBack) {
        JPanel panel = new JPanel();
        backButton = createButton("\u2190", "Go back", onBack);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 19));
        backButton.setEnabled(onBack != null);
        if (onBack == null) {
            panel.add(Box.createHorizontalStrut(22));
        } else {
            backButton.setBorder(new EmptyBorder(3, 3, 3, 3));
            backButton.setPreferredSize(new Dimension(24, 28));
            addBackFocusStyling(backButton);
            panel.add(backButton);
        }

        brandLogo = new JLabel();
        brandLogo.getAccessibleContext().setAccessibleName("Tempest Hotel");
        panel.add(brandLogo);
        panel.add(brandLabel);
        return panel;
    }

    private JLabel createBrandLabel() {
        JLabel label = new JLabel("Tempest Hotel");
        label.setForeground(TEXT_WHITE);
        label.setFont(new Font("Georgia", Font.BOLD, 13));
        label.getAccessibleContext().setAccessibleName("Tempest Hotel");
        return label;
    }

    private static JButton findBackButton(Container parent) {
        for (Component component : parent.getComponents()) {
            if (component instanceof JButton) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton found = findBackButton((Container) component);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JLabel findBrandLogo(Container parent) {
        for (Component component : parent.getComponents()) {
            if (component instanceof JLabel) {
                return (JLabel) component;
            }
            if (component instanceof Container) {
                JLabel found = findBrandLogo((Container) component);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void updateResponsiveMetrics(int width, int height) {
        boolean compact = width < 800;
        int nextLogoSize = Math.max(1, Math.round(height * (compact ? 0.55f : 0.75f)));
        int nextBrandFontSize = Math.max(1, Math.round(height * (compact ? 0.36f : 0.66f)));
        int nextNavigationFontSize = compact ? 15 : 18;
        int nextNavigationPadding = compact ? 8 : 12;
        int nextNavigationGap = compact ? 16 : 32;

        Icon currentLogo = brandLogo.getIcon();
        Dimension currentLogoSize = brandLogo.getPreferredSize();
        if (logoSize != nextLogoSize || (logoImage != null
                && (currentLogo == null || currentLogo.getIconWidth() != nextLogoSize
                || currentLogo.getIconHeight() != nextLogoSize))
                || currentLogoSize.width != nextLogoSize || currentLogoSize.height != nextLogoSize) {
            logoSize = nextLogoSize;
            if (logoImage != null) {
                brandLogo.setIcon(new ImageIcon(logoImage.getScaledInstance(
                        logoSize, logoSize, Image.SCALE_SMOOTH
                )));
            }
            brandLogo.setPreferredSize(new Dimension(logoSize, logoSize));
        }
        if (brandFontSize != nextBrandFontSize) {
            brandFontSize = nextBrandFontSize;
            brandLabel.setFont(new Font("Georgia", Font.BOLD, brandFontSize));
        }
        if (navigationFontSize != nextNavigationFontSize) {
            navigationFontSize = nextNavigationFontSize;
            homeButton.setFont(new Font("Segoe UI", Font.BOLD, navigationFontSize));
            aboutButton.setFont(new Font("Segoe UI", Font.BOLD, navigationFontSize));
        }
        if (navigationPadding != nextNavigationPadding || navigationGap != nextNavigationGap) {
            navigationPadding = nextNavigationPadding;
            navigationGap = nextNavigationGap;
            navigationArea.setLayout(new FlowLayout(FlowLayout.CENTER, navigationGap, 0));
            updateButtonStyles();
        }

        int nextBackFontSize = compact ? 18 : 22;
        int nextBackWidth = compact ? 24 : 28;
        int nextBackHeight = Math.max(28, logoSize);
        if (backFontSize != nextBackFontSize) {
            backFontSize = nextBackFontSize;
            backButton.setFont(new Font("Segoe UI", Font.BOLD, backFontSize));
        }
        if (backButtonWidth != nextBackWidth || backButtonHeight != nextBackHeight) {
            backButtonWidth = nextBackWidth;
            backButtonHeight = nextBackHeight;
            backButton.setPreferredSize(new Dimension(backButtonWidth, backButtonHeight));
        }
        if (brandLabel.isVisible() != (width >= 520)) {
            brandLabel.setVisible(width >= 520);
        }

        FontMetrics labelMetrics = brandLabel.getFontMetrics(brandLabel.getFont());
        int backWidth = backButton.getParent() == brandArea ? backButton.getPreferredSize().width : 22;
        int brandWidth = backWidth + logoSize + labelMetrics.stringWidth(brandLabel.getText()) + 14;
        Dimension nextBrandSize = new Dimension(brandWidth, height);
        if (!brandArea.getPreferredSize().equals(nextBrandSize)) {
            brandArea.setPreferredSize(nextBrandSize);
        }
    }

    private JButton createButton(String text, String tooltip, Runnable action) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setForeground(TEXT_WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setBorder(new EmptyBorder(6, 12, 6, 12));
        button.setEnabled(action != null);
        button.getAccessibleContext().setAccessibleName(text);
        button.getAccessibleContext().setAccessibleDescription(tooltip);
        button.setMnemonic("Home".equals(text) ? KeyEvent.VK_H : KeyEvent.VK_A);
        button.addActionListener(event -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
    }

    private void addFocusStyling(JButton button, ActivePage buttonPage) {
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                updateButtonStyle(button, buttonPage, true);
            }

            @Override
            public void focusLost(FocusEvent event) {
                updateButtonStyle(button, buttonPage, false);
            }
        });
    }

    private void addBackFocusStyling(JButton button) {
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                button.setBorder(new CompoundBorder(new LineBorder(FOCUS_BLUE, 1),
                        new EmptyBorder(2, 2, 2, 2)));
            }

            @Override
            public void focusLost(FocusEvent event) {
                button.setBorder(new EmptyBorder(3, 3, 3, 3));
            }
        });
    }

    private void updateButtonStyles() {
        updateButtonStyle(homeButton, ActivePage.HOME, homeButton.isFocusOwner());
        updateButtonStyle(aboutButton, ActivePage.ABOUT, aboutButton.isFocusOwner());
    }

    private void updateButtonStyle(JButton button, ActivePage buttonPage, boolean focused) {
        boolean selected = activePage == buttonPage;
        Border selection = selected
                ? new CompoundBorder(new MatteBorder(0, 0, 2, 0, TEXT_WHITE),
                new EmptyBorder(4, navigationPadding, 4, navigationPadding))
                : new EmptyBorder(6, navigationPadding, 6, navigationPadding);
        Border focus = focused
                ? new CompoundBorder(new LineBorder(FOCUS_BLUE, 1), selection)
                : selection;
        button.setBorder(focus);
        button.setForeground(TEXT_WHITE);
    }

    private static final class VerticallyCenteredFlowLayout extends FlowLayout {
        private VerticallyCenteredFlowLayout(int alignment, int horizontalGap, int verticalGap) {
            super(alignment, horizontalGap, verticalGap);
        }

        @Override
        public void layoutContainer(Container target) {
            super.layoutContainer(target);
            Insets insets = target.getInsets();
            int contentHeight = target.getHeight() - insets.top - insets.bottom;
            for (Component component : target.getComponents()) {
                if (!component.isVisible()) {
                    continue;
                }
                int y = insets.top + (contentHeight - component.getHeight()) / 2;
                component.setLocation(component.getX(), y);
            }
        }
    }
}
