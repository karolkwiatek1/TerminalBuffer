package io.github.karolwiatek1;

import java.util.EnumSet;
import java.util.LinkedList;

public class TerminalBuffer {
    private final int width;
    private final int height;
    private final int maxScrollback;
    private int topRow = 0;

    private int cursorCol = 0;
    private int cursorRow = 0;
    private AvailableColors currentForeground = AvailableColors.DEFAULT;
    private AvailableColors currentBackground = AvailableColors.DEFAULT;
    private EnumSet<TextStyle> currentStyles = EnumSet.noneOf(TextStyle.class);
    private WritingType currentWritingMode = WritingType.REGULAR;

    //screen is a 2d arrays of cells
    private final Cell[][] screen;
    //scrollback is a linked list of cell arrays, for fast adding to the end and removing from the start (FIFO)
    private final LinkedList<Cell[]> scrollback;

    public TerminalBuffer(int width, int height, int maxScrollback) {
        this.width = width;
        this.height = height;
        this.maxScrollback = maxScrollback;
        this.screen = new Cell[height][width];
        this.scrollback = new LinkedList<>();

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                this.screen[row][col] = new Cell();
            }
        }
    }

    public void setCursorAttributes(AvailableColors foreground, AvailableColors background, EnumSet<TextStyle> styles, WritingType writingMode) {
        this.currentForeground = foreground;
        this.currentBackground = background;
        this.currentStyles = EnumSet.copyOf(styles);
        this.currentWritingMode = writingMode;
    }

    public int getCursorCol() { return cursorCol; }
    public int getCursorRow() { return cursorRow; }

    public Cell getCellAtCursorPosition() {
        return getRow(getCursorRow())[getCursorCol()];
    }

    public void setCursorPosition(int col, int row) {
        if (col < 0) col = 0;
        if (col >= width) col = width - 1;
        if (row < 0) row = 0;
        while (row >= height) {
            insertEmptyLineAtBottom();
            row--;
        }

        this.cursorCol = col;
        this.cursorRow = row;
    }

    //moves cursor by the distance, snaps to bounds
    public void moveCursor(int dCol, int dRow) {
        int calculatedCol = this.getCursorCol() + dCol;
        int calculatedRow = this.getCursorRow() + dRow;

        this.setCursorPosition(calculatedCol, calculatedRow);
    }

    //moves cursor by the distance, advances to the next/previous line, snaps to the vertical bounds
    public void advanceCursor(int dCol, int dRow) {
        int linearPosition = this.getCursorRow() * this.width + this.getCursorCol();
        linearPosition += dRow * this.width + dCol;

        int newRow = linearPosition / this.width;
        int newCol = linearPosition % this.width;

        if (newCol < 0 ) {
            newCol += width;
            newRow--;
        }
        setCursorPosition(newCol, newRow);
    }

    //circular buffer to avoid moving all the rows
    public void insertEmptyLineAtBottom() {
        Cell[] row = screen[topRow];
        scrollback.addLast(row);
        if (scrollback.size() > maxScrollback) {
            scrollback.removeFirst();
        }

        Cell[] newRow = new Cell[width];
        for (int i = 0; i < width; i++) {
            newRow[i] = new Cell();
        }

        screen[topRow] = newRow;

        topRow = (topRow + 1) % height;
    }

    private Cell[] getRow(int logicalRow) {
        return screen[(topRow + logicalRow) % height];
    }

    public void writeText(String text) {
        for (char c : text.toCharArray()) {
            //testing for special characters
            if (c == '\n') {
                setCursorPosition(0, getCursorRow() + 1);
            } else if (c == '\r') {
                setCursorPosition(0, getCursorRow());
            } else {
                getCellAtCursorPosition().setCharacter(c, currentForeground, currentBackground, currentStyles);
                advanceCursor(1, 0);
            }
        }
    }

    //insert text, moving existing characters right
    public void insertText(String text) {
        for (char c : text.toCharArray()) {
            //testing for special characters
            if (c == '\n') {
                setCursorPosition(0, getCursorRow() + 1);
                continue;
            }
            if (c == '\r') {
                setCursorPosition(0, getCursorRow());
                continue;
            }
            int originalCol = getCursorCol();
            int originalRow = getCursorRow();

            int initialTopRow = topRow;

            Cell carry = new Cell();
            carry.setCharacter(c, currentForeground, currentBackground, currentStyles);

            while(!carry.isEmpty()) {
                Cell targetCell = getCellAtCursorPosition();

                Cell temp = new Cell(targetCell);

                targetCell.setCell(carry);

                carry.setCell(temp);

                advanceCursor(1, 0);
            }

            int scrolls = (topRow - initialTopRow + height) % height;

            originalRow -= scrolls;
            if (originalRow < 0) { originalRow = 0; };


            setCursorPosition(originalCol, originalRow);
            advanceCursor(1, 0);
        }
    }

    public void fillLine(char character) {
        Cell[] row = getRow(getCursorRow());

        for (int col = 0; col < width; col++) {
            row[col].setCharacter(character, currentForeground, currentBackground, currentStyles);
        }
    }

    public void fillLine() {
        Cell[] row = getRow(getCursorRow());

        for (int col = 0; col < width; col++) {
            row[col].reset();
        }
    }

    public void clearScreen() {
        for (int r = 0; r < height; r++) {
            Cell[] row = getRow(r);
            for (int c = 0; c < width; c++) {
                row[c].reset();
            }
        }
        setCursorPosition(0, 0);
    }

    public void clearAll() {
        clearScreen();
        scrollback.clear();
    }

    public char getCharAt(int col, int row) {
        if (col < 0 || col >= width) {
            return ' ';
        }

        //screen
        if (row >= 0 && row < height) {
            return getRow(row)[col].getCharacter();
        }
        //history
        else if (row < 0 && row >= -scrollback.size()) {
            int scrollbackIndex = scrollback.size() + row;
            return scrollback.get(scrollbackIndex)[col].getCharacter();
        }

        return ' ';
    }

    public String getLine(int row) {
        Cell[] targetRow = null;

        //screen
        if (row >= 0 && row < height) {
            targetRow = getRow(row);
        }
        //history
        else if (row < 0 && row >= -scrollback.size()) {
            int scrollbackIndex = scrollback.size() + row;
            targetRow = scrollback.get(scrollbackIndex);
        }

        if (targetRow == null) {
            return "";
        }

        StringBuilder result = new StringBuilder(width);
        for (int col = 0; col < width; col++) {
            result.append(targetRow[col].getCharacter());
        }
        return result.toString();
    }

    public String getScreenAsString() {
        // +1 for \n
        StringBuilder result = new StringBuilder(height * (width + 1));

        for (int row = 0; row < height; row++) {
            result.append(getLine(row));

            //only adding the \n character on not-last lines
            if (row < height - 1) {
                result.append("\n");
            }
        }
        return result.toString();
    }

    public String getScreenAndScrollbackAsString() {
        int totalLines = scrollback.size() + height;
        // +1 for \n
        StringBuilder result = new StringBuilder(totalLines * (width + 1));

        for (int row = -scrollback.size(); row < 0; row++) {
            result.append(getLine(row)).append("\n");
        }

        result.append(getScreenAsString());
        return result.toString();
    }

}
