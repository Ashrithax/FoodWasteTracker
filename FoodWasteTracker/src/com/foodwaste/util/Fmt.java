package com.foodwaste.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Fmt {
    private static final NumberFormat RP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private Fmt() { }

    public static String rupiah(double v) { return RP.format(v); }

    public static String qty(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.2f", v);
    }
}
