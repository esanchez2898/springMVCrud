package org.example.utils;

import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class TimeConversionUtils {

    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ZoneId zoneId = ZoneId.of("America/Mexico_City");

    public String timestamToString(Timestamp timestamp) {
        ZonedDateTime mexicoTime = timestamp.toLocalDateTime().atZone(zoneId);
        return mexicoTime.format(timeFormatter);
    }

    public Timestamp stringToTimestamp(String string) {
        try {
            ZonedDateTime mexicoTime = LocalDateTime.parse(string, timeFormatter).atZone(zoneId);
            LocalDateTime mexicoLocaltime = mexicoTime.toLocalDateTime();
            return Timestamp.valueOf(mexicoLocaltime);

        } catch (DateTimeParseException e){
            System.out.println("error parsing to timestamp " + e.getMessage());
            return null;
        }
    }

    public Timestamp getCurrentMexicoTimestamp() {
        ZonedDateTime mexicoTime = Instant.now().atZone(zoneId);
        return Timestamp.valueOf(mexicoTime.toLocalDateTime());
    }

}
