package reservation.room;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public final class RoomImageComponent {
    private static final Color BORDER = new Color(205, 213, 215);
    private static final Color BACKGROUND = new Color(17, 28, 46);
    private static final String RESOURCE_ROOT = "/reservation/room/images/";
    private static final Dimension MAIN_THUMBNAIL_SIZE = new Dimension(140, 106);
    private static final Dimension EXTRA_THUMBNAIL_SIZE = new Dimension(68, 48);
    private static final int VIEWER_WIDTH = 900;
    private static final int VIEWER_HEIGHT = 650;

    private final String roomName;
    private final List<Photo> photos;

    public RoomImageComponent(String roomName) {
        this.roomName = roomName;
        this.photos = new ArrayList<>();
        for (String filename : photoFilenamesFor(roomName)) {
            photos.add(new Photo(filename));
        }
    }

    private static String[] photoFilenamesFor(String roomName) {
        switch (roomName) {
            case "Veldorra King":
                return new String[]{"VeldoraKing.png", "Veldoraking2.png"};
            case "KNF Presidential":
                return new String[]{
                        "KNFpresidentialoneroomview.png",
                        "KNFpresidentialanotherperspective.png",
                        "KNFPresidentialwideview (1).png"
                };
            case "Rimuru Suite":
                return new String[]{"RimuiruSuit.png"};
            case "Diablo Twin":
                return new String[]{"Diablotwin.png"};
            case "Rigurd Deluxe":
                return new String[]{"RigurdDelux.png"};
            default:
                return new String[0];
        }
    }

    public JButton createMainImageButton() {
        if (photos.isEmpty()) {
            JButton emptyImage = new JButton("No room image available");
            emptyImage.setEnabled(false);
            return emptyImage;
        }
        JButton mainImage = createThumbnailButton(0, true);
        mainImage.addActionListener(event -> openViewer(mainImage, 0));
        return mainImage;
    }

    private JButton createThumbnailButton(int index, boolean mainImage) {
        Photo photo = photos.get(index);
        Dimension size = mainImage ? MAIN_THUMBNAIL_SIZE : EXTRA_THUMBNAIL_SIZE;
        JButton thumbnail = new JButton();
        thumbnail.setIcon(scaleThumbnail(photo.loadThumbnail(), size));
        thumbnail.setPreferredSize(size);
        thumbnail.setMinimumSize(size);
        thumbnail.setMaximumSize(size);
        thumbnail.setBorder(new LineBorder(BORDER, 1));
        thumbnail.setContentAreaFilled(false);
        thumbnail.setFocusPainted(true);
        thumbnail.setMargin(new Insets(0, 0, 0, 0));
        thumbnail.setToolTipText("View " + roomName + " photo " + (index + 1));
        thumbnail.getAccessibleContext().setAccessibleName(
                "View " + roomName + " photo " + (index + 1)
        );
        return thumbnail;
    }

    private static ImageIcon scaleThumbnail(ImageIcon icon, Dimension buttonSize) {
        int width = buttonSize.width - 2;
        int height = buttonSize.height - 2;
        double scale = Math.max(
                width / (double) icon.getIconWidth(),
                height / (double) icon.getIconHeight()
        );
        int scaledWidth = (int) Math.ceil(icon.getIconWidth() * scale);
        int scaledHeight = (int) Math.ceil(icon.getIconHeight() * scale);
        BufferedImage cover = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = cover.createGraphics();
        try {
            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );
            graphics.drawImage(
                    icon.getImage(),
                    (width - scaledWidth) / 2,
                    (height - scaledHeight) / 2,
                    scaledWidth,
                    scaledHeight,
                    null
            );
        } finally {
            graphics.dispose();
        }
        return new ImageIcon(cover);
    }

    private void openViewer(Component anchor, int selectedIndex) {
        Window owner = SwingUtilities.getWindowAncestor(anchor);
        JDialog viewer = new JDialog(owner, roomName + " photos", Dialog.ModalityType.APPLICATION_MODAL);
        viewer.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        viewer.getContentPane().setBackground(BACKGROUND);
        viewer.setLayout(new BorderLayout(8, 8));

        JLabel imageView = new JLabel();
        imageView.setHorizontalAlignment(SwingConstants.CENTER);
        imageView.setVerticalAlignment(SwingConstants.CENTER);
        imageView.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        JScrollPane imageScrollPane = new JScrollPane(
                imageView,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        imageScrollPane.setBorder(BorderFactory.createEmptyBorder());
        imageScrollPane.getViewport().setBackground(BACKGROUND);
        viewer.add(imageScrollPane, BorderLayout.CENTER);

        JPanel thumbnails = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        thumbnails.setOpaque(false);
        for (int i = 0; i < photos.size(); i++) {
            final int index = i;
            JButton thumbnail = createThumbnailButton(i, i == selectedIndex);
            thumbnail.addActionListener(event -> showFullImage(imageView, photos.get(index)));
            thumbnails.add(thumbnail);
        }
        viewer.add(thumbnails, BorderLayout.SOUTH);
        viewer.setPreferredSize(new Dimension(VIEWER_WIDTH, VIEWER_HEIGHT));
        viewer.pack();
        viewer.setLocationRelativeTo(null);
        showFullImage(imageView, photos.get(selectedIndex));
        try {
            viewer.setVisible(true);
        } finally {
            viewer.dispose();
            imageView.setIcon(null);
            for (Photo photo : photos) {
                photo.releaseFullImage();
            }
        }
    }

    private static void showFullImage(JLabel target, Photo photo) {
        BufferedImage image = photo.loadFullImage();
        int maxWidth = VIEWER_WIDTH - 48;
        int maxHeight = VIEWER_HEIGHT - 112;
        double scale = Math.min(
                1.0,
                Math.min(maxWidth / (double) image.getWidth(), maxHeight / (double) image.getHeight())
        );
        int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(image.getHeight() * scale));
        target.setIcon(new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH)));
    }

    private static String thumbnailFilename(String fullImageFilename) {
        int extension = fullImageFilename.lastIndexOf('.');
        String baseName = extension >= 0
                ? fullImageFilename.substring(0, extension)
                : fullImageFilename;
        return baseName + ".jpg";
    }

    private static final class Photo {
        private final String filename;
        private ImageIcon thumbnail;
        private BufferedImage fullImage;

        private Photo(String filename) {
            this.filename = filename;
        }

        private ImageIcon loadThumbnail() {
            if (thumbnail == null) {
                URL resource = RoomImageComponent.class.getResource(
                        RESOURCE_ROOT + "thumbs/" + thumbnailFilename(filename)
                );
                if (resource == null) {
                    throw new IllegalStateException("Missing room thumbnail: " + filename);
                }
                thumbnail = new ImageIcon(resource);
                if (thumbnail.getIconWidth() <= 0 || thumbnail.getIconHeight() <= 0) {
                    throw new IllegalStateException("Could not decode room thumbnail: " + filename);
                }
            }
            return thumbnail;
        }

        private BufferedImage loadFullImage() {
            if (fullImage == null) {
                URL resource = RoomImageComponent.class.getResource(
                        RESOURCE_ROOT + "full/" + filename
                );
                if (resource == null) {
                    throw new IllegalStateException("Missing full-size room image: " + filename);
                }
                try {
                    fullImage = ImageIO.read(resource);
                } catch (IOException exception) {
                    throw new IllegalStateException("Could not load full-size room image: " + filename, exception);
                }
                if (fullImage == null) {
                    throw new IllegalStateException("Unsupported room image format: " + filename);
                }
            }
            return fullImage;
        }

        private void releaseFullImage() {
            if (fullImage != null) {
                fullImage.flush();
                fullImage = null;
            }
        }
    }
}