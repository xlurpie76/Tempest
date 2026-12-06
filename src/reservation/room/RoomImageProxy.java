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

public final class RoomImageProxy {
    private static final Color BORDER = new Color(205, 213, 215);
    private static final Color BACKGROUND = new Color(17, 28, 46);
    private static final String RESOURCE_ROOT = "/reservation/room/images/";
    private static final Dimension MAIN_SIZE = new Dimension(140, 106);
    private static final Dimension THUMB_SIZE = new Dimension(68, 48);
    private static final int VIEWER_WIDTH = 900;
    private static final int VIEWER_HEIGHT = 650;

    private final String roomName;
    private final List<Photo> photos = new ArrayList<>();

    private RoomImageProxy(String roomName, String... filenames) {
        this.roomName = roomName;
        for (String filename : filenames) {
            photos.add(new Photo(filename));
        }
    }

    public static RoomImageProxy forRoom(String roomName) {
        switch (roomName) {
            case "Veldorra King":
                return new RoomImageProxy(roomName, "VeldoraKing.png", "Veldoraking2.png");
            case "KNF Presidential":
                return new RoomImageProxy(
                        roomName,
                        "KNFpresidentialoneroomview.png",
                        "KNFpresidentialanotherperspective.png",
                        "KNFPresidentialwideview (1).png"
                );
            case "Rimuru Suite":
                return new RoomImageProxy(roomName, "RimuiruSuit.png");
            case "Diablo Twin":
                return new RoomImageProxy(roomName, "Diablotwin.png");
            case "Rigurd Deluxe":
                return new RoomImageProxy(roomName, "RigurdDelux.png");
            default:
                return new RoomImageProxy(roomName);
        }
    }

    public JButton createMainImageButton() {
        if (photos.isEmpty()) {
            JButton button = new JButton("No room image available");
            button.setEnabled(false);
            return button;
        }

        JButton button = createThumbnailButton(0, true);
        button.addActionListener(event -> openViewer(button, 0));
        return button;
    }

    private JButton createThumbnailButton(int index, boolean mainImage) {
        Photo photo = photos.get(index);
        Dimension size = mainImage ? MAIN_SIZE : THUMB_SIZE;

        JButton button = new JButton();
        button.setIcon(scaleThumbnail(photo.loadThumbnail(), size));
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        button.setBorder(new LineBorder(BORDER, 1));
        button.setContentAreaFilled(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setToolTipText("View " + roomName + " photo " + (index + 1));
        button.getAccessibleContext().setAccessibleName(
                "View " + roomName + " photo " + (index + 1)
        );
        return button;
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
        JDialog viewer = new JDialog(
                owner,
                roomName + " photos",
                Dialog.ModalityType.APPLICATION_MODAL
        );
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
            thumbnail.addActionListener(event ->
                    showFullImage(imageView, photos.get(index))
            );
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
                Math.min(maxWidth / (double) image.getWidth(),
                        maxHeight / (double) image.getHeight())
        );
        int width = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(image.getHeight() * scale));
        target.setIcon(new ImageIcon(
                image.getScaledInstance(width, height, Image.SCALE_SMOOTH)
        ));
    }

    private static String thumbnailFilename(String filename) {
        int extension = filename.lastIndexOf('.');
        String baseName = extension >= 0
                ? filename.substring(0, extension)
                : filename;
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
                URL resource = RoomImageProxy.class.getResource(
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
                URL resource = RoomImageProxy.class.getResource(
                        RESOURCE_ROOT + "full/" + filename
                );
                if (resource == null) {
                    throw new IllegalStateException("Missing full-size room image: " + filename);
                }
                try {
                    fullImage = ImageIO.read(resource);
                } catch (IOException exception) {
                    throw new IllegalStateException(
                            "Could not load full-size room image: " + filename,
                            exception
                    );
                }
                if (fullImage == null) {
                    throw new IllegalStateException(
                            "Unsupported room image format: " + filename
                    );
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