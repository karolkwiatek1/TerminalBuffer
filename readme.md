# Terminal Text Buffer Implementation

## Overview
This project implements the core data structure of a terminal emulator text buffer in Java. It manages a two-dimensional grid of Cells (where each cell has its own state, colors, etc.) and a history buffer (scrollback)

## Key decisions

### 1. Circular buffer for the Screen
Instead of physically moving arrays in memory every time the screen scrolls down, I implemented a circular buffer using a `topRow` pointer. The math becomes slightly more complex and requires careful handling, especially during insertion when the screen rolls, but the scrolling performance is greatly improved.

### 2. Scrollback implementation
Scrollback uses `java.util.LinkedList<Cell[]>` for the history. While an array-based ring buffer may offer better cache locality, a `LinkedList` is an intuitive approach for addition at the tail, and removal at the head (FIFO). Negative indexes are used to access history rows (`-1` being the most recent)

### 3. Character by character processing
Both `writeText` and `insertText` iterate over the input string character by character rather than processing whole string blocks. `inserText` uses a "carry" mechanism to push characters. Block copying would be much faster for large inserts on a single line, however using the character by character approach simplifies the logic for line wrapping. In a standard 80x24 terminal the performance difference *should* be negligible.

### 4. Eager wrap
Cursor implements Eager Wrap, it immediately jumps to the next line as soon as character is written in the last column of the current line, this is much simpler to implement and reason about, however not very intuitive to work with.

## Future Improvements
Given more time, I would focus on following issues:

1. **Pending Wrap Mechanism**
2. **Wide Characters**
3. **Dynamic Resizing**
4. **Performance Optimisation for bulk writes**