# Arcade ASM — Custom Language Design

Matthew Woo | CS 240 | Final Project Part 1

## 1. Goal and programming model

Arcade ASM runs a small arcade counter. A program can add credits, charge for a game, count prize tickets and display a balance.

Each instruction is one 32-bit word. Values are unsigned 16-bit numbers (0 to 65535). Use MARS registers such as $t0, $t1 and $t2 to hold values. These temporary registers start at zero. $zero always reads zero. The program decides which register holds credits or tickets. There are no condition flags.

Memory has 256 numbered arcade slots (0 to 255). Each slot starts at zero in a fresh session. Slot A uses the MARS word at 0x10010000 + 4*A with default memory settings.

Start at the first instruction. The program counter normally advances four bytes. A taken branch or jump changes the next instruction. Use default memory settings with delayed branching off. End a session with quit.

## 2. Syntax and instructions

Write one instruction per line. Separate operands with commas. A # begins a comment. A label such as again: names an instruction address. D and S stand for registers, K for a literal from 0 to 255, and A for a slot from 0 to 255.

| Syntax | Opcode | Format | Meaning |
|---|---|---|---|
| `quit` | `101000` | `NONE` | End the arcade session. |
| `set D, K` | `101001` | `IMM` | Put K in D. |
| `coin D, K` | `101010` | `IMM` | Add K credits to D, wrapping at 65536. |
| `play D, K` | `101011` | `IMM` | Charge K credits. If D is too low, stop with an error before charging. |
| `ticket D, S` | `101100` | `RR` | Add the tickets in S to D, wrapping at 65536. S is unchanged unless it is D. |
| `mask D, S` | `101101` | `RR` | Put the bitwise AND of D and S in D. |
| `load D, A` | `101110` | `IMM` | Copy slot A into D. |
| `save D, A` | `101111` | `IMM` | Copy D into slot A. |
| `jump label` | `110000` | `J` | Continue at label. |
| `empty D, label` | `110001` | `BR` | If D is zero, continue at label. Otherwise continue in order. |
| `scan D` | `110010` | `ONE` | Read one decimal integer from the console into D (0 through 65535). |
| `show D` | `110011` | `ONE` | Print D in decimal followed by a newline. |

## 3. How to read the binary encoding

Start with the six opcode bits from the table. Append the fields below in order. D and S are five-bit MARS register numbers. Zeros are fixed bits.

```text
NONE: opcode | 26 zero bits
IMM:  opcode | D | 00000 | 16-bit K or A
RR:   opcode | D | S     | 16 zero bits
J:    opcode | 26-bit target word index
BR:   opcode | D | 00000 | signed 16-bit offset
ONE:  opcode | D | 21 zero bits
```

For jump, the index is bits 27 to 2 of the target byte address. The processor keeps the top four bits of PC+4 and appends two zero bits to the index. For empty, the offset is (target - (PC+4))/4. All twelve opcodes are different.

Example: `play $t0, 3`

```text
Opcode = 101011. Register $t0 = 01000. Price = 3.
Binary: 101011 01000 00000 0000000000000011
Hex: 0xAD000003
```

## 4. Three example programs


### Charge for one game

**Input:** none  
**Expected output:** 7

```asm
set $t0, 0
coin $t0, 10
play $t0, 3
show $t0
quit
```

### Save and reload the ticket total

**Input:** 8  
**Expected output:** 13

```asm
scan $t0
set $t1, 5
ticket $t0, $t1
save $t0, 20
load $t2, 20
show $t2
quit
```

### Display the balance before each one-credit game

**Input:** none  
**Expected output:** 3, 2, 1 (on separate lines)

```asm
set $t0, 3
again: empty $t0, done
show $t0
play $t0, 1
jump again
done: quit
```

## 5. Invalid programs and expected messages

- Assembler: show $t0, $t1 has one extra operand. The message includes "incorrectly formatted operands".
- Simulator: set $t0, 256 stops with "expected value 0..255".
- Simulator: play $t0, 3 with only 2 credits stops with "not enough credits".
- Simulator: scan $t0 given 65536 stops with "invalid arcade input".

## 6. Initial automated test cases

These shell assertions run from the implementation folder after MARS_LE is set. Each command starts a fresh machine. A failed assertion stops the checks.

```sh
set -eu
test "$(sh run.sh examples/balance.asm)" = 7
test "$(printf '8\n' | sh run.sh examples/tickets.asm)" = 13
test "$(printf '65535\n' | sh run.sh examples/tickets.asm)" = 4
if msg=$(printf '65536\n' | sh run.sh examples/tickets.asm 2>&1); then exit 1; fi
printf '%s\n' "$msg" | grep -Fq 'invalid arcade input'
```

## Sources and collaboration

- Course materials: Module 14 assignment and the provided MARS-LE custom-language examples, including ExampleCustomLanguage.java and MarioKart.java.
- MARS-LE: https://github.com/johnaedelman/MARS-LE
- Matthew chose the arcade theme. ChatGPT helped draft the specification, source code, examples and tests.
