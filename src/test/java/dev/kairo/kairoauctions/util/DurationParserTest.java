package dev.kairo.kairoauctions.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class DurationParserTest {
    @Test
    void parsesCombinedDuration() {
        assertThat(DurationParser.parse("1d2h30m")).isEqualTo(Duration.ofDays(1).plusHours(2).plusMinutes(30));
    }

    @Test
    void rejectsEmptyAndInvalidDurations() {
        assertThatThrownBy(() -> DurationParser.parse("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> DurationParser.parse("1x")).isInstanceOf(IllegalArgumentException.class);
    }
}
