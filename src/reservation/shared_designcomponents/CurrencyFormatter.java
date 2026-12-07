package reservation.shared_designcomponents;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class CurrencyFormatter {
    private CurrencyFormatter() {
    }

    public static String formatPeso(Number amount) {
        DecimalFormat format = new DecimalFormat(
                "'P'#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.ROOT)
        );
        return format.format(amount);
    }
}
