import java.io.File;
import java.util.ArrayList;
import mars.*;
import mars.mips.hardware.RegisterFile;
import mars.mips.instructions.*;
import mars.mips.instructions.customlangs.Arcade;

// Select the extension and run the real MARS assembler and simulator without a GUI.
public class ArcadeRunner {
    public static void main(String[] args) throws Exception {
        Globals.initialize(false);
        for (CustomAssembly lang : LanguageLoader.assemblyList) lang.enabled = false;
        Arcade lang = new Arcade();
        lang.enabled = true;
        LanguageLoader.assemblyList.add(lang);
        Globals.instructionSet.populate();
        MIPSprogram program = new MIPSprogram();
        String file = new File(args[0]).getAbsolutePath();
        ArrayList<String> files = new ArrayList<>();
        files.add(file);
        try {
            program.assemble(program.prepareFilesForAssembly(files, file, null), false, false);
            RegisterFile.initializeProgramCounter(false);
            if (!program.simulate(10000)) throw new IllegalStateException("ArcadeRunner exceeded demo step limit");
        } catch (ProcessingException e) {
            System.err.print(e.errors().generateErrorReport());
            System.exit(1);
        }
        System.exit(0);
    }
}
