package controlegastos.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class UtilFormatacao {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private UtilFormatacao() { }

    public static String moeda(BigDecimal valor) {
        NumberFormat nf = NumberFormat.getNumberInstance(PT_BR);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(valor);
    }

    public static String moeda(double valor) {
        return moeda(BigDecimal.valueOf(valor));
    }

    public static String comSinal(BigDecimal valor) {
        return (valor.signum() >= 0 ? "+" : "-") + moeda(valor.abs());
    }
}