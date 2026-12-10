package dk.aau.sw3.p32operate.presentation.helpers;

import org.springframework.stereotype.Component;

@Component
public class DoubleFormatter implements IDoubleFormatter {
    public String formatToTwoDecimals(Double d) {
        return String.format("%.2f", d);
    }

    public String formatToZeroDecimals(Double d) {
        return String.format("%.0f", d);
    }
}
