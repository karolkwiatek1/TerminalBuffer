package io.github.karolwiatek1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TerminalBufferTest {

    private TerminalBuffer buffer;

    @BeforeEach
    void setUp() {
        buffer = new TerminalBuffer(5, 3, 2);
    }

    @Test
    void shouldSnapCursorToBounds() {
        buffer.setCursorPosition(100, 100);
        assertEquals(4, buffer.getCursorCol(), "Cursor should stop at the last column");
        assertEquals(2, buffer.getCursorRow(), "Cursor should stop at the last row");

        buffer.moveCursor(-200, -200);
        assertEquals(0, buffer.getCursorCol(), "Cursor should stop at the first column");
        assertEquals(0, buffer.getCursorRow(), "Cursor should stop at the first row");
    }

    @Test
    void shouldWriteTextAndWrapToNextLine() {
        buffer.writeText("123456");

        String expectedScreen =
                "12345\n" +
                        "6    \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
        assertEquals(1, buffer.getCursorCol());
        assertEquals(1, buffer.getCursorRow());
    }

    @Test
    void shouldScrollScreenWhenWritingAtBottom() {
        buffer.setCursorPosition(0, 2);
        buffer.writeText("abcdeX");

        String expectedScreen =
                "     \n" +
                        "abcde\n" +
                        "X    ";

        String expectedScrollbackAndScreen =
                "     \n" +
                        expectedScreen;

        assertEquals(expectedScreen, buffer.getScreenAsString());
        assertEquals(expectedScrollbackAndScreen, buffer.getScreenAndScrollbackAsString());
    }

    @Test
    void shouldInsertTextAndPushExistingCharactersRight() {
        buffer.writeText("123");
        buffer.setCursorPosition(1, 0);
        buffer.insertText("A");

        String expectedScreen =
                "1A23 \n" +
                        "     \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
    }

    @Test
    void shouldCascadeInsertedTextToNextLine() {
        buffer.writeText("12345");
        buffer.setCursorPosition(0, 0);
        buffer.insertText("X");

        String expectedScreen =
                "X1234\n" +
                        "5    \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
    }

    @Test
    void shouldClearScreenAndResetCursor() {
        buffer.writeText("dirty screen");
        buffer.clearScreen();

        String expectedScreen =
                "     \n" +
                        "     \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
        assertEquals(0, buffer.getCursorCol());
        assertEquals(0, buffer.getCursorRow());
    }

    @Test
    void shouldApplyColorsAndStylesToNewCharacters() {
        buffer.setCursorAttributes(
                AvailableColors.RED,
                AvailableColors.BLUE,
                EnumSet.of(TextStyle.BOLD),
                WritingType.REGULAR
        );
        buffer.writeText("A");

        buffer.setCursorAttributes(
                AvailableColors.GREEN,
                AvailableColors.DEFAULT,
                EnumSet.noneOf(TextStyle.class),
                WritingType.REGULAR
        );
        buffer.writeText("B");

        buffer.setCursorPosition(0, 0);
        Cell cellA = buffer.getCellAtCursorPosition();

        buffer.setCursorPosition(1, 0);
        Cell cellB = buffer.getCellAtCursorPosition();

        assertEquals(AvailableColors.RED, cellA.foregroundColor);
        assertEquals(AvailableColors.BLUE, cellA.backgroundColor);
        assertEquals(true, cellA.styles.contains(TextStyle.BOLD));

        assertEquals(AvailableColors.GREEN, cellB.foregroundColor);
        assertEquals(AvailableColors.DEFAULT, cellB.backgroundColor);
        assertEquals(false, cellB.styles.contains(TextStyle.BOLD));
    }

    @Test
    void shouldDropOldestLineWhenScrollbackExceedsMax() {
        buffer.writeText("0\n1\n2\n3\n4\n5");

        assertEquals('1', buffer.getCharAt(0, -2));
        assertEquals('2', buffer.getCharAt(0, -1));

        // Attempting to read line -3 (which was dropped) should return an empty string
        assertEquals("", buffer.getLine(-3));
    }

    @Test
    void shouldFillLineWithCharacterAndPreserveCursor() {
        buffer.writeText("123");
        buffer.fillLine('-');

        assertEquals("-----\n     \n     ", buffer.getScreenAsString());
        assertEquals(3, buffer.getCursorCol());
        assertEquals(0, buffer.getCursorRow());
    }

    @Test
    void shouldClearAllIncludingScrollback() {
        buffer.setCursorPosition(0, 2);
        buffer.insertEmptyLineAtBottom();
        buffer.writeText("XYZ");

        buffer.clearAll();

        assertEquals("     \n     \n     ", buffer.getScreenAsString());
        assertEquals(buffer.getScreenAsString(), buffer.getScreenAndScrollbackAsString());
    }

    @Test
    void shouldHandleCarriageReturnInWriteText() {
        buffer.writeText("A\rB");

        assertEquals("B    \n     \n     ", buffer.getScreenAsString());
        assertEquals(1, buffer.getCursorCol());
        assertEquals(0, buffer.getCursorRow());
    }

    @Test
    void shouldHandleCRLFInWriteText() {
        buffer.writeText("A\r\nB");

        String expectedScreen =
                "A    \n" +
                        "B    \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
    }

    @Test
    void shouldAdjustCursorRowWhenInsertTextForcesScroll() {
        buffer.writeText("11111222223333");
        buffer.setCursorPosition(3, 2);
        buffer.insertText("X");

        String expectedScreen =
                "22222\n" +
                        "333X3\n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
        assertEquals(4, buffer.getCursorCol(), "Cursor column should advance by 1 after insertion");
        assertEquals(1, buffer.getCursorRow(), "Cursor row should shift up because the screen scrolled");
    }

    @Test
    void shouldClearCurrentLineUsingFillLineWithoutArgs() {
        buffer.writeText("1234567890");
        buffer.setCursorPosition(2, 1);
        buffer.fillLine();

        String expectedScreen =
                "12345\n" +
                        "     \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
    }

    @Test
    void shouldMoveCursorRelatively() {
        buffer.setCursorPosition(4, 2);
        buffer.moveCursor(-2, -1);

        assertEquals(2, buffer.getCursorCol());
        assertEquals(1, buffer.getCursorRow());
    }

    @Test
    void shouldIgnoreNewlinesInInsertTextButMoveCursor() {
        buffer.writeText("ABC");
        buffer.setCursorPosition(1, 0);
        buffer.insertText("\n");

        String expectedScreen =
                "ABC  \n" +
                        "     \n" +
                        "     ";

        assertEquals(expectedScreen, buffer.getScreenAsString());
        assertEquals(0, buffer.getCursorCol());
        assertEquals(1, buffer.getCursorRow());
    }
}