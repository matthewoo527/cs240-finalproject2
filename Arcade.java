package mars.mips.instructions.customlangs;

import mars.*;
import mars.mips.hardware.*;
import mars.mips.instructions.*;
import mars.util.SystemIO;
import static mars.mips.instructions.BasicInstructionFormat.*;

// MARS-LE extension following the course ExampleCustomLanguage structure.
public class Arcade extends CustomAssembly {
    @Override
    public String getName() { return "Arcade"; }

    @Override
    public String getDescription() { return "Credits, games and prize tickets"; }

    private int read(int register) {
        return RegisterFile.getValue(register) & 0xffff;
    }

    private void write(int register, int value) {
        RegisterFile.updateRegister(register, value & 0xffff);
    }

    private int small(ProgramStatement p) throws ProcessingException {
        int value = p.getOperands()[1];
        if (value < 0 || value > 255) {
            throw new ProcessingException(p, "expected value 0..255");
        }
        return value;
    }

    private int slotAddress(ProgramStatement p) throws ProcessingException {
        return Memory.dataBaseAddress + 4 * small(p);
    }

    @Override
    protected void populate() {
        instructionList.add(new BasicInstruction("quit",
            "End the arcade session.", R_FORMAT, "101000 00000 00000 0000000000000000",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    throw new ProcessingException();
                }
            }));

        instructionList.add(new BasicInstruction("set $t0, 100",
            "Put K in D.", I_FORMAT, "101001 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    write(r[0], small(p));
                }
            }));

        instructionList.add(new BasicInstruction("coin $t0, 100",
            "Add K credits to D, wrapping at 65536.", I_FORMAT, "101010 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    write(r[0], read(r[0]) + small(p));
                }
            }));

        instructionList.add(new BasicInstruction("play $t0, 100",
            "Charge K credits. If D is too low, stop with an error before charging.", I_FORMAT, "101011 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    int price = small(p);
                    if (read(r[0]) < price) {
                        throw new ProcessingException(p, "not enough credits");
                    }
                    write(r[0], read(r[0]) - price);
                }
            }));

        instructionList.add(new BasicInstruction("ticket $t0, $t1",
            "Add the tickets in S to D, wrapping at 65536. S is unchanged unless it is D.", R_FORMAT, "101100 fffff sssss 0000000000000000",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    write(r[0], read(r[0]) + read(r[1]));
                }
            }));

        instructionList.add(new BasicInstruction("mask $t0, $t1",
            "Put the bitwise AND of D and S in D.", R_FORMAT, "101101 fffff sssss 0000000000000000",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    write(r[0], read(r[0]) & read(r[1]));
                }
            }));

        instructionList.add(new BasicInstruction("load $t0, 100",
            "Copy slot A into D.", I_FORMAT, "101110 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    try {
                        write(r[0], Globals.memory.getWord(slotAddress(p)));
                    } catch (AddressErrorException e) {
                        throw new ProcessingException(p, e);
                    }
                }
            }));

        instructionList.add(new BasicInstruction("save $t0, 100",
            "Copy D into slot A.", I_FORMAT, "101111 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    try {
                        Globals.memory.setWord(slotAddress(p), read(r[0]));
                    } catch (AddressErrorException e) {
                        throw new ProcessingException(p, e);
                    }
                }
            }));

        instructionList.add(new BasicInstruction("jump label",
            "Continue at label.", J_FORMAT, "110000 ffffffffffffffffffffffffff",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    int next = RegisterFile.getProgramCounter();
                    Globals.instructionSet.processJump((next & 0xf0000000) | (r[0] << 2));
                }
            }));

        instructionList.add(new BasicInstruction("empty $t0, label",
            "If D is zero, continue at label. Otherwise continue in order.", I_BRANCH_FORMAT, "110001 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    if (read(r[0]) == 0) {
                        Globals.instructionSet.processBranch(r[1]);
                    }
                }
            }));

        instructionList.add(new BasicInstruction("scan $t0",
            "Read one decimal integer from the console into D (0 through 65535).", R_FORMAT, "110010 fffff 00000 0000000000000000",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    int value;
                    try {
                        value = SystemIO.readInteger(5);
                    } catch (RuntimeException e) {
                        throw new ProcessingException(p, "invalid arcade input");
                    }
                    if (value < 0 || value > 65535) {
                        throw new ProcessingException(p, "invalid arcade input");
                    }
                    write(r[0], value);
                }
            }));

        instructionList.add(new BasicInstruction("show $t0",
            "Print D in decimal followed by a newline.", R_FORMAT, "110011 fffff 00000 0000000000000000",
            new SimulationCode() {
                @Override
                public void simulate(ProgramStatement p) throws ProcessingException {
                    int[] r = p.getOperands();
                    SystemIO.printString(read(r[0]) + "\n");
                }
            }));

    }
}
