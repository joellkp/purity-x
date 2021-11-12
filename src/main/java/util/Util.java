package util;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class Util {

    public static String properDate(OffsetDateTime time) {
        return time.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }
}
