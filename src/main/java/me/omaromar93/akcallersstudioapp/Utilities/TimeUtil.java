package me.omaromar93.akcallersstudioapp.Utilities;


import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
public final class TimeUtil {

    public static String convertToCurrentDate(final long milliTime) {
        final Instant instant = Instant.ofEpochMilli(milliTime);
        final LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneOffset.systemDefault());

        final DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MMM-dd h:mm a", Locale.ENGLISH);
        return localDateTime.format(outputFormatter);
    }

}
