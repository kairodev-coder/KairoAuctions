package dev.kairo.kairoauctions.storage;

import java.util.Objects;

public final class ItemMatcher {
    public boolean matches(ItemDescriptor requested, ItemDescriptor offered, ItemMatchingProfile profile) {
        return switch (profile) {
            case MATERIAL_ONLY -> Objects.equals(requested.material(), offered.material());
            case MATERIAL_AND_MODEL -> Objects.equals(requested.material(), offered.material()) && Objects.equals(requested.customModelData(), offered.customModelData());
            case STANDARD -> Objects.equals(requested.material(), offered.material())
                && Objects.equals(requested.customModelData(), offered.customModelData())
                && Objects.equals(requested.enchantments(), offered.enchantments());
            case EXACT -> Objects.equals(requested, offered);
            case CUSTOM_RULE -> Objects.equals(requested.material(), offered.material());
        };
    }
}
