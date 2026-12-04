package dk.aau.sw3.p32operate.presentation.helpers;

public class DoubleFormatter {
    public static String formatToTwoDecimals(Double d) {
        return String.format("%.2f", d);
    }

    public static String formatToZeroDecimals(Double d) {
        return String.format("%.0f", d);
    }
}
