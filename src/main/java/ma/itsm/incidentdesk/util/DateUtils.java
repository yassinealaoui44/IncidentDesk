package ma.itsm.incidentdesk.util;
import java.time.Instant;
import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class DateUtils {
    private DateUtils(){}
    public static String formatInstant(Instant instant){
        if(instant == null)
            return "-";
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a").withZone(ZoneId.systemDefault());
        return fmt.format(instant);
    }
    public static String formatDuration(Duration duration) {
        String sign = duration.isNegative() ? "-" : "";
        Duration absolute = duration.abs();

        return String.format("%s%dh %dmin",
                sign,
                absolute.toHours(),
                absolute.toMinutesPart());
    }
}
