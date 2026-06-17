package dev.kairo.kairoauctions.util;

import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DurationParser {
    private static final Pattern PART = Pattern.compile("(\\d+)([smhdw])");

    private DurationParser() {
    }

    public static Duration parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Duration is empty");
        }
        String normalized = input.trim().toLowerCase(Locale.ROOT).replace(" ", "");
        Matcher matcher = PART.matcher(normalized);
        Duration duration = Duration.ZERO;
        int consumed = 0;
        while (matcher.find()) {
            if (matcher.start() != consumed) {
                throw new IllegalArgumentException("Invalid duration: " + input);
            }
            long amount = Long.parseLong(matcher.group(1));
            duration = duration.plus(switch (matcher.group(2)) {
                case "s" -> Duration.ofSeconds(amount);
                case "m" -> Duration.ofMinutes(amount);
                case "h" -> Duration.ofHours(amount);
                case "d" -> Duration.ofDays(amount);
                case "w" -> Duration.ofDays(amount * 7);
                default -> throw new IllegalArgumentException("Invalid duration unit");
            });
            consumed = matcher.end();
        }
        if (consumed != normalized.length() || duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Invalid duration: " + input);
        }
        return duration;
    }
}
