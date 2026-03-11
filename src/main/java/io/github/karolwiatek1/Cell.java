package io.github.karolwiatek1;

import java.util.EnumSet;

public class Cell {
    char character;
    AvailableColors foregroundColor;
    AvailableColors backgroundColor;
    EnumSet<TextStyle> styles;

    public Cell() {
        this.character = ' ';
        this.foregroundColor = AvailableColors.DEFAULT;
        this.backgroundColor = AvailableColors.DEFAULT;
        this.styles = EnumSet.noneOf(TextStyle.class);
    }

    public Cell(char character, AvailableColors foregroundColor, AvailableColors backgroundColor, EnumSet<TextStyle> styles) {
        this.character = character;
        this.foregroundColor = foregroundColor;
        this.backgroundColor = backgroundColor;
        this.styles = EnumSet.copyOf(styles);
    }
}
