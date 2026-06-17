package dev.kairo.kairoauctions.gui;

public final class GuiActionParser {
    private GuiActionParser() {
    }

    public static ParsedGuiAction parse(String input) {
        String[] parts = input.split(":", 2);
        return new ParsedGuiAction(GuiAction.valueOf(parts[0]), parts.length == 2 ? parts[1] : "");
    }

    public record ParsedGuiAction(GuiAction action, String argument) {
    }
}
