package com.example.multitools;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class DateTimeTools {

    @Tool(description = "Get the current date and time for an IANA time zone such as Asia/Kolkata or UTC. "
            + "Use this instead of guessing the current time.")
    public String getCurrentDateTime(
            @ToolParam(description = "IANA time zone, for example Asia/Kolkata, Europe/London, or UTC") String timeZone) {
        try {
            if (timeZone == null || timeZone.isBlank() || timeZone.length() > 64) {
                throw new IllegalArgumentException("Provide a valid IANA time zone, for example Asia/Kolkata or UTC.");
            }
            timeZone = timeZone.trim();
            ZonedDateTime now = Instant.now().atZone(ZoneId.of(timeZone));
            return now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu HH:mm:ss z"));
        } catch (java.time.DateTimeException exception) {
            throw new IllegalArgumentException("Unknown time zone: " + timeZone + ". Use an IANA zone such as UTC.");
        }
    }
}
