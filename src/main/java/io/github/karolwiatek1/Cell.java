package io.github.karolwiatek1;

import java.util.EnumSet;

public class Cell {
    char character;
    boolean isEmpty;
    AvailableColors foregroundColor;
    AvailableColors backgroundColor;
    EnumSet<TextStyle> styles;

    public Cell() {
        this.reset();
    }

    public Cell(char character, boolean isEmpty, AvailableColors foregroundColor, AvailableColors backgroundColor, EnumSet<TextStyle> styles) {
        this.character = character;
        this.isEmpty = isEmpty;
        this.foregroundColor = foregroundColor;
        this.backgroundColor = backgroundColor;
        this.styles = EnumSet.copyOf(styles);
    }

    public Cell(Cell cell) {
        this.character = cell.character;
        this.isEmpty = cell.isEmpty;
        this.foregroundColor = cell.foregroundColor;
        this.backgroundColor = cell.backgroundColor;
        this.styles = EnumSet.copyOf(cell.styles);
    }

    public void reset() {
        this.character = ' ';
        this.isEmpty = true;
        this.foregroundColor = AvailableColors.DEFAULT;
        this.backgroundColor = AvailableColors.DEFAULT;
        this.styles = EnumSet.noneOf(TextStyle.class);
    }

    public char getCharacter() {
        return character;
    }

    public void setCharacter(char character, AvailableColors foregroundColor, AvailableColors backgroundColor, EnumSet<TextStyle> styles) {
        this.character = character;
        this.isEmpty = false;
        this.foregroundColor = foregroundColor;
        this.backgroundColor = backgroundColor;
        this.styles = EnumSet.copyOf(styles);
    }

    public boolean isEmpty() {
        return isEmpty;
    }

    public void setEmpty(boolean empty) {
        this.isEmpty = empty;
    }

    public void setCell(Cell cell) {
        this.character = cell.character;
        this.isEmpty = cell.isEmpty;
        this.foregroundColor = cell.foregroundColor;
        this.backgroundColor = cell.backgroundColor;
        this.styles = EnumSet.copyOf(cell.styles);

    }
}
