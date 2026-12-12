package reservation.Receipt;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import reservation.shared_designcomponents.CurrencyFormatter;

import java.awt.Color;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ReceiptExporter {
    private static final float PAGE_WIDTH = PDRectangle.LETTER.getWidth();
    private static final float CONTENT_LEFT = 40;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - CONTENT_LEFT * 2;
    private static final float FIRST_PAGE_ROW_TOP = 434;
    private static final float FOLLOWING_PAGE_ROW_TOP = 692;
    private static final float ROW_BOTTOM_LIMIT = 115;
    private static final float ROOM_COLUMN_X = 50;
    private static final float ROOM_COLUMN_WIDTH = 194;
    private static final float PRICE_COLUMN_LEFT = 256;
    private static final float PRICE_COLUMN_RIGHT = 330;
    private static final float NIGHTS_COLUMN_LEFT = 354;
    private static final float NIGHTS_COLUMN_RIGHT = 444;
    private static final float TOTAL_COLUMN_LEFT = 468;
    private static final float TOTAL_COLUMN_RIGHT = 562;
    private static final float[] COLUMN_DIVIDERS = {250, 342, 456};

    private static final Color NAVY = new Color(17, 28, 46);
    private static final Color BLUE = new Color(56, 139, 253);
    private static final Color PALE_BLUE = new Color(232, 241, 252);
    private static final Color LIGHT_ROW = new Color(248, 250, 252);
    private static final Color DARK_TEXT = new Color(32, 45, 61);
    private static final Color MUTED_TEXT = new Color(91, 105, 121);
    private static final Color GRID = new Color(205, 214, 224);

    public record PricingRow(String roomType, String price, String nightsStayed, String total) {
    }

    public record ReceiptData(
            String guestName,
            String contactNumber,
            String email,
            String receiptDate,
            String checkInDate,
            String checkOutDate,
            String address,
            List<PricingRow> pricingRows
    ) {
        public ReceiptData {
            pricingRows = List.copyOf(pricingRows);
        }
    }

    private record RowLayout(List<String> room, List<String> price,
                             List<String> nights, List<String> total, float height) {
    }

    private ReceiptExporter() {
    }

    public static void export(Path destination, ReceiptData receipt) throws IOException {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(receipt, "receipt");

        PDFont regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDFont bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        List<List<RowLayout>> pageRows = paginateRows(receipt.pricingRows(), regular);

        try (PDDocument document = new PDDocument()) {
            document.getDocumentInformation().setTitle("Tempest Hotel Receipt");
            document.getDocumentInformation().setAuthor("Tempest Hotel");

            for (int pageIndex = 0; pageIndex < pageRows.size(); pageIndex++) {
                PDPage page = new PDPage(PDRectangle.LETTER);
                document.addPage(page);
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    boolean firstPage = pageIndex == 0;
                    float rowTop;
                    if (firstPage) {
                        drawFirstPageHeader(content, bold, regular, receipt);
                        rowTop = drawTableHeader(content, bold, 460);
                    } else {
                        drawContinuationHeader(content, bold);
                        rowTop = drawTableHeader(content, bold, 718);
                    }

                    List<RowLayout> rows = pageRows.get(pageIndex);
                    for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
                        RowLayout row = rows.get(rowIndex);
                        drawPricingRow(content, regular, row, rowTop, rowIndex);
                        rowTop -= row.height();
                    }

                    if (pageIndex == pageRows.size() - 1) {
                        drawTotal(content, bold, receiptTotal(receipt), rowTop - 48);
                        drawFooter(content, regular);
                    }
                }
            }

            document.save(destination.toFile());
        }
    }

    public static void exportText(Path destination, ReceiptData receipt) throws IOException {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(receipt, "receipt");

        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writeLine(writer, "TEMPEST HOTEL");
            writeLine(writer, "HOTEL RECEIPT");
            writer.newLine();
            writeLine(writer, "GUEST AND STAY DETAILS");
            writeLine(writer, "Guest name: " + textValue(receipt.guestName()));
            writeLine(writer, "Contact: " + textValue(receipt.contactNumber()));
            writeLine(writer, "Email: " + textValue(receipt.email()));
            writeLine(writer, "Receipt date: " + textValue(receipt.receiptDate()));
            writeLine(writer, "Check-in: " + textValue(receipt.checkInDate()));
            writeLine(writer, "Check-out: " + textValue(receipt.checkOutDate()));
            writeLine(writer, "Address: " + textValue(receipt.address()));
            writer.newLine();
            writeLine(writer, "ITEMIZED CHARGES");
            writeLine(writer, "Room Type | Price | Nights Stayed | Total");
            writeLine(writer, "----------------------------------------");
            for (PricingRow row : receipt.pricingRows()) {
                writeLine(
                        writer,
                        textValue(row.roomType()) + " | "
                                + textValue(row.price()) + " | "
                                + textValue(row.nightsStayed()) + " | "
                                + textValue(row.total())
                );
            }
            writer.newLine();
            writeLine(writer, "TOTAL: " + receiptTotal(receipt));
        }
    }

    private static String receiptTotal(ReceiptData receipt) {
        if (receipt.pricingRows().isEmpty()) {
            return "Unavailable";
        }
        BigDecimal total = BigDecimal.ZERO;
        for (PricingRow row : receipt.pricingRows()) {
            String amount = textValue(row.total()).replace(",", "");
            if (amount.startsWith("P")) {
                amount = amount.substring(1).trim();
            }
            total = total.add(new BigDecimal(amount));
        }
        return CurrencyFormatter.formatPeso(total.setScale(2, RoundingMode.HALF_UP));
    }

    private static String textValue(String value) {
        if (value == null || value.isBlank()) {
            return "Unavailable";
        }
        return value.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ').trim();
    }

    private static void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    private static List<List<RowLayout>> paginateRows(List<PricingRow> rows, PDFont font) throws IOException {
        List<List<RowLayout>> pages = new ArrayList<>();
        List<RowLayout> currentPage = new ArrayList<>();
        pages.add(currentPage);
        float rowTop = FIRST_PAGE_ROW_TOP;

        for (PricingRow row : rows) {
            RowLayout layout = layoutRow(row, font);
            if (rowTop - layout.height() < ROW_BOTTOM_LIMIT) {
                currentPage = new ArrayList<>();
                pages.add(currentPage);
                rowTop = FOLLOWING_PAGE_ROW_TOP;
            }
            currentPage.add(layout);
            rowTop -= layout.height();
        }

        return pages;
    }

    private static RowLayout layoutRow(PricingRow row, PDFont font) throws IOException {
        List<String> room = wrapText(font, row.roomType(), 10, ROOM_COLUMN_WIDTH);
        List<String> price = wrapText(font, row.price(), 10, PRICE_COLUMN_RIGHT - PRICE_COLUMN_LEFT);
        List<String> nights = wrapText(font, row.nightsStayed(), 10, NIGHTS_COLUMN_RIGHT - NIGHTS_COLUMN_LEFT);
        List<String> total = wrapText(font, row.total(), 10, TOTAL_COLUMN_RIGHT - TOTAL_COLUMN_LEFT);
        int lineCount = Math.max(Math.max(room.size(), price.size()), Math.max(nights.size(), total.size()));
        return new RowLayout(room, price, nights, total, Math.max(28, lineCount * 12 + 10));
    }

    private static void drawFirstPageHeader(
            PDPageContentStream content,
            PDFont bold,
            PDFont regular,
            ReceiptData receipt
    ) throws IOException {
        fillRect(content, NAVY, CONTENT_LEFT, 710, CONTENT_WIDTH, 50);
        drawText(content, bold, 17, 56, 739, "TEMPEST HOTEL", Color.WHITE);
        drawTextRight(content, bold, 12, 560, 738, "HOTEL RECEIPT", Color.WHITE);
        drawText(content, regular, 9, 56, 722, "Reservation receipt", new Color(208, 221, 239));
        fillRect(content, BLUE, CONTENT_LEFT, 703, CONTENT_WIDTH, 3);

        fillRect(content, LIGHT_ROW, CONTENT_LEFT, 500, CONTENT_WIDTH, 190);
        strokeRect(content, GRID, CONTENT_LEFT, 500, CONTENT_WIDTH, 190);
        drawText(content, bold, 11, 54, 670, "GUEST AND STAY DETAILS", NAVY);

        drawDetail(content, bold, regular, 54, 650, 636, 238, "Guest name", receipt.guestName());
        drawDetail(content, bold, regular, 316, 650, 636, 238, "Receipt date", receipt.receiptDate());
        drawDetail(content, bold, regular, 54, 613, 599, 238, "Contact", receipt.contactNumber());
        drawDetail(content, bold, regular, 316, 613, 599, 238, "Check-in", receipt.checkInDate());
        drawDetail(content, bold, regular, 54, 576, 562, 238, "Email", receipt.email());
        drawDetail(content, bold, regular, 316, 576, 562, 238, "Check-out", receipt.checkOutDate());
        drawDetail(content, bold, regular, 54, 539, 525, CONTENT_WIDTH - 28, "Address", receipt.address());

        drawText(content, bold, 11, CONTENT_LEFT, 480, "ITEMIZED CHARGES", NAVY);
    }

    private static void drawContinuationHeader(PDPageContentStream content, PDFont bold) throws IOException {
        fillRect(content, NAVY, CONTENT_LEFT, 740, CONTENT_WIDTH, 34);
        drawText(content, bold, 13, 54, 752, "TEMPEST HOTEL - RECEIPT CONTINUED", Color.WHITE);
    }

    private static float drawTableHeader(PDPageContentStream content, PDFont bold, float top) throws IOException {
        float height = 26;
        float bottom = top - height;
        fillRect(content, NAVY, CONTENT_LEFT, bottom, CONTENT_WIDTH, height);
        drawText(content, bold, 9, ROOM_COLUMN_X, bottom + 9, "Room Type", Color.WHITE);
        drawTextCentered(content, bold, 9, columnCenter(PRICE_COLUMN_LEFT, PRICE_COLUMN_RIGHT),
                bottom + 9, "Price", Color.WHITE);
        drawTextCentered(content, bold, 9, columnCenter(NIGHTS_COLUMN_LEFT, NIGHTS_COLUMN_RIGHT),
                bottom + 9, "Nights Stayed", Color.WHITE);
        drawTextRight(content, bold, 9, TOTAL_COLUMN_RIGHT, bottom + 9, "Total", Color.WHITE);
        for (float divider : COLUMN_DIVIDERS) {
            strokeVerticalLine(content, new Color(91, 108, 132), divider, top, bottom);
        }
        return bottom;
    }

    private static void drawPricingRow(
            PDPageContentStream content,
            PDFont regular,
            RowLayout row,
            float top,
            int rowIndex
    ) throws IOException {
        float bottom = top - row.height();
        fillRect(content, rowIndex % 2 == 0 ? LIGHT_ROW : PALE_BLUE, CONTENT_LEFT, bottom, CONTENT_WIDTH, row.height());
        strokeRect(content, GRID, CONTENT_LEFT, bottom, CONTENT_WIDTH, row.height());
        for (float divider : COLUMN_DIVIDERS) {
            strokeVerticalLine(content, GRID, divider, top, bottom);
        }

        float textTop = top - 13;
        drawLines(content, regular, 10, ROOM_COLUMN_X, textTop, row.room(), Color.DARK_GRAY, 12);
        drawLinesRight(content, regular, 10, PRICE_COLUMN_RIGHT, textTop, row.price(), DARK_TEXT, 12);
        drawLinesCentered(content, regular, 10, columnCenter(NIGHTS_COLUMN_LEFT, NIGHTS_COLUMN_RIGHT),
                textTop, row.nights(), DARK_TEXT, 12);
        drawLinesRight(content, regular, 10, TOTAL_COLUMN_RIGHT, textTop, row.total(), DARK_TEXT, 12);
    }

    private static void drawTotal(
            PDPageContentStream content,
            PDFont bold,
            String total,
            float bottom
    ) throws IOException {
        fillRect(content, PALE_BLUE, 320, bottom, 252, 38);
        strokeRect(content, BLUE, 320, bottom, 252, 38);
        drawText(content, bold, 11, 334, bottom + 14, "TOTAL", NAVY);
        drawTextRight(content, bold, 12, 558, bottom + 13, safePdfText(total), NAVY);
    }

    private static void drawFooter(PDPageContentStream content, PDFont regular) throws IOException {
        drawText(content, regular, 8, CONTENT_LEFT, 38, "Thank you for staying with Tempest Hotel.", MUTED_TEXT);
    }

    private static void drawDetail(
            PDPageContentStream content,
            PDFont bold,
            PDFont regular,
            float x,
            float labelY,
            float valueY,
            float width,
            String label,
            String value
    ) throws IOException {
        drawText(content, bold, 8, x, labelY, label.toUpperCase(), MUTED_TEXT);
        List<String> lines = wrapText(regular, value, 9, width);
        drawLines(content, regular, 9, x, valueY, lines, DARK_TEXT, 11);
    }

    private static void drawLines(
            PDPageContentStream content,
            PDFont font,
            float fontSize,
            float x,
            float firstBaseline,
            List<String> lines,
            Color color,
            float lineHeight
    ) throws IOException {
        for (int i = 0; i < lines.size(); i++) {
            drawText(content, font, fontSize, x, firstBaseline - i * lineHeight, lines.get(i), color);
        }
    }

    private static void drawLinesRight(
            PDPageContentStream content,
            PDFont font,
            float fontSize,
            float rightEdge,
            float firstBaseline,
            List<String> lines,
            Color color,
            float lineHeight
    ) throws IOException {
        for (int i = 0; i < lines.size(); i++) {
            drawTextRight(content, font, fontSize, rightEdge, firstBaseline - i * lineHeight, lines.get(i), color);
        }
    }

    private static void drawLinesCentered(
            PDPageContentStream content,
            PDFont font,
            float fontSize,
            float centerX,
            float firstBaseline,
            List<String> lines,
            Color color,
            float lineHeight
    ) throws IOException {
        for (int i = 0; i < lines.size(); i++) {
            drawTextCentered(
                    content, font, fontSize, centerX, firstBaseline - i * lineHeight, lines.get(i), color
            );
        }
    }

    private static void drawTextCentered(
            PDPageContentStream content,
            PDFont font,
            float fontSize,
            float centerX,
            float y,
            String text,
            Color color
    ) throws IOException {
        String safeText = safePdfText(text);
        float x = centerX - textWidth(font, safeText, fontSize) / 2;
        drawText(content, font, fontSize, x, y, safeText, color);
    }

    private static List<String> wrapText(PDFont font, String value, float fontSize, float maxWidth) throws IOException {
        String text = safePdfText(value);
        if (text.isEmpty()) {
            return List.of("Unavailable");
        }

        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && textWidth(font, candidate, fontSize) > maxWidth) {
                lines.add(line.toString());
                line.setLength(0);
            }

            if (textWidth(font, word, fontSize) <= maxWidth) {
                if (!line.isEmpty()) {
                    line.append(' ');
                }
                line.append(word);
            } else {
                for (int i = 0; i < word.length(); i++) {
                    String next = line.toString() + word.charAt(i);
                    if (!line.isEmpty() && textWidth(font, next, fontSize) > maxWidth) {
                        lines.add(line.toString());
                        line.setLength(0);
                    }
                    line.append(word.charAt(i));
                }
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    private static float textWidth(PDFont font, String text, float fontSize) throws IOException {
        return font.getStringWidth(text) / 1000f * fontSize;
    }

    private static float columnCenter(float left, float right) {
        return (left + right) / 2;
    }

    private static void drawText(
            PDPageContentStream content,
            PDFont font,
            float fontSize,
            float x,
            float y,
            String text,
            Color color
    ) throws IOException {
        content.beginText();
        content.setFont(font, fontSize);
        content.setNonStrokingColor(color);
        content.newLineAtOffset(x, y);
        content.showText(safePdfText(text));
        content.endText();
    }

    private static void drawTextRight(
            PDPageContentStream content,
            PDFont font,
            float fontSize,
            float rightEdge,
            float y,
            String text,
            Color color
    ) throws IOException {
        String safeText = safePdfText(text);
        drawText(content, font, fontSize, rightEdge - textWidth(font, safeText, fontSize), y, safeText, color);
    }

    private static void fillRect(
            PDPageContentStream content,
            Color color,
            float x,
            float y,
            float width,
            float height
    ) throws IOException {
        content.setNonStrokingColor(color);
        content.addRect(x, y, width, height);
        content.fill();
    }

    private static void strokeRect(
            PDPageContentStream content,
            Color color,
            float x,
            float y,
            float width,
            float height
    ) throws IOException {
        content.setStrokingColor(color);
        content.setLineWidth(0.7f);
        content.addRect(x, y, width, height);
        content.stroke();
    }

    private static void strokeVerticalLine(
            PDPageContentStream content,
            Color color,
            float x,
            float top,
            float bottom
    ) throws IOException {
        content.setStrokingColor(color);
        content.setLineWidth(0.7f);
        content.moveTo(x, top);
        content.lineTo(x, bottom);
        content.stroke();
    }

    private static String safePdfText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFKD);
        return normalized
                .replaceAll("\\p{M}+", "")
                .replaceAll("\\s+", " ")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }
}
