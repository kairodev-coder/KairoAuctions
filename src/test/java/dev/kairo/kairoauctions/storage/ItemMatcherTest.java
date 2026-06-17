package dev.kairo.kairoauctions.storage;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ItemMatcherTest {
    private final ItemMatcher matcher = new ItemMatcher();

    @Test
    void materialOnlyIgnoresModelAndName() {
        ItemDescriptor requested = new ItemDescriptor("DIAMOND", 1, "A", List.of(), Map.of(), false);
        ItemDescriptor offered = new ItemDescriptor("DIAMOND", 2, "B", List.of("x"), Map.of(), true);
        assertThat(matcher.matches(requested, offered, ItemMatchingProfile.MATERIAL_ONLY)).isTrue();
    }

    @Test
    void exactRequiresAllFields() {
        ItemDescriptor requested = new ItemDescriptor("DIAMOND", 1, "A", List.of(), Map.of(), false);
        ItemDescriptor offered = new ItemDescriptor("DIAMOND", 2, "A", List.of(), Map.of(), false);
        assertThat(matcher.matches(requested, offered, ItemMatchingProfile.EXACT)).isFalse();
    }
}
