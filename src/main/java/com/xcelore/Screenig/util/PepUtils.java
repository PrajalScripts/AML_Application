package com.xcelore.Screenig.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PepUtils {
    public static String normalizeDate(String input) {
        String[] dates = {
                // Numeric formats
                "dd/MM/yyyy", "MM/dd/yyyy", "yyyy/MM/dd",
                "dd-MM-yyyy", "MM-dd-yyyy", "yyyy-MM-dd",
                "dd.MM.yyyy", "MM.dd.yyyy", "yyyy.MM.dd",
                "dd/MM/yy", "MM/dd/yy", "yy/MM/dd",
                "dd-MM-yy", "MM-dd-yy", "yy-MM-dd",
                "dd.MM.yy", "MM.dd.yy", "yy.MM.dd",

                // Textual months
                "dd/MMM/yyyy", "MMM/dd/yyyy", "yyyy/MMM/dd",
                "dd-MMM-yyyy", "MMM-dd-yyyy", "yyyy-MMM-dd",
                "dd/MMMM/yyyy", "MMMM-dd-yyyy", "yyyy-MMMM-dd",
                "dd MMM yyyy", "MMM dd yyyy", "MMMM dd yyyy",
                "dd-MMM-yy", "MMM-dd-yy", "dd MMM yy", "MMM dd yy",
                "dd-MMMM-yy", "MMMM-dd-yy", "dd MMMM yy", "MMMM dd yy",

                // Year only
                "yyyy", "yy"
        };

        for (String format : dates) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.ENGLISH);
                sdf.setLenient(false);
                Date date = sdf.parse(input);
                return new SimpleDateFormat("yyyy-MM-dd").format(date);

            } catch (ParseException ignored) {
            }
        }
        return new IllegalArgumentException("Unknown date format: " + input).getMessage();
    }
}
