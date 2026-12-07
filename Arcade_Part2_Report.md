# Arcade ASM, Final Project Part 2 demonstration and progress report

Matthew Woo

CS 240

AI Disclosure: I used ChatGPT to help me build the test cases and build the automatic tests ArcadeTests.jar.

## Proof of concept

Open `balance.asm` in MARS-LE with Arcade selected, then choose **Assemble → Go**. The program begins with 0 credits. The `coin` instruction adds 10, `play` charges 3, and `show` prints **7**. The submitted screenshot of this example shows the demonstration.

## Automated tests

Double-click `ArcadeTests.jar` and select the extracted MARS-LE folder containing `Mars.class`. The runner assembles and executes each program separately and compares its output or error message with the expected result. It supplies the test inputs automatically. The JAR includes the individual assembly cases and test source.

| Case | Expected result | Recorded result |
|---|---|---|
| Add 10 credits and spend 3 | 7 | Pass |
| Add 5 tickets to 8 and reload the total | 13 | Pass |
| Spend one credit per loop | 3, 2, 1 on separate lines | Pass |
| Spend exactly 3 of 3 credits | 0 | Pass |
| Play a free game with 2 credits | 2 | Pass |
| Apply a bit mask of 3 to 13 | 1 | Pass |
| Save and reload 42 in slot 255 | 42 | Pass |
| Add 1 ticket to 65535 | 0 | Pass |
| Enter −1 | invalid arcade input | Pass |
| Enter 65536 | invalid arcade input | Pass |
| Try to spend 3 of 2 credits | not enough credits | Pass |
| Give show an extra operand | incorrectly formatted operands | Pass |

## Progress

- **Completed:** Implemented 12 Arcade instructions, ran the three examples, and verified all 12 automated cases using the MARS-LE assembler and simulator.
- **Blocked:** No known blockers.
- **Remaining:** No remaining implementation work for the specified instruction set.
