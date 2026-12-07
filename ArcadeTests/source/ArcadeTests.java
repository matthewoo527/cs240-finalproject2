import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import javax.swing.*;

public class ArcadeTests {
    static String read(Path p) throws IOException {
        return new String(Files.readAllBytes(p), "UTF-8").trim().replace("\r\n", "\n");
    }

    static int suite(File mars, Consumer<String> log) throws Exception {
        File jar = new File(ArcadeTests.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        int passed = 0, total = 0;
        try (Scanner cases = new Scanner(ArcadeTests.class.getResourceAsStream("/cases/list.tsv"), "UTF-8")) {
            while (cases.hasNextLine()) {
                String[] c = cases.nextLine().split("\t", -1);
                total++;
                Path src = Files.createTempFile("ArcadeTest", ".asm");
                Path out = Files.createTempFile("ArcadeOut", ".txt");
                Path err = Files.createTempFile("ArcadeErr", ".txt");
                try (InputStream asm = ArcadeTests.class.getResourceAsStream("/cases/" + c[0] + ".asm")) {
                    Files.copy(asm, src, StandardCopyOption.REPLACE_EXISTING);
                    String javaPath = new File(System.getProperty("java.home"), "bin/java").getPath();
                    Process proc = new ProcessBuilder(javaPath, "-Djava.awt.headless=true", "-cp",
                        jar + File.pathSeparator + mars, "ArcadeRunner", src.toString())
                        .directory(mars).redirectOutput(out.toFile()).redirectError(err.toFile()).start();
                    try (Writer input = new OutputStreamWriter(proc.getOutputStream(), "UTF-8")) {
                        if (!c[2].isEmpty()) input.write(c[2] + "\n");
                    }
                    if (!proc.waitFor(20, java.util.concurrent.TimeUnit.SECONDS)) {
                        proc.destroyForcibly(); throw new IOException("Timed out: " + c[1]);
                    }
                    String expected = c[4].replace("|", "\n");
                    boolean ok = c[3].equals("error")
                        ? proc.exitValue() == 1 && read(err).contains(expected)
                        : proc.exitValue() == 0 && read(out).equals(expected);
                    if (ok) passed++;
                    log.accept((ok ? "PASS  " : "FAIL  ") + c[1]);
                    if (!ok) log.accept("Expected: " + c[4] + "   Received: " + read(out) + " " + read(err));
                } finally {
                    Files.deleteIfExists(src); Files.deleteIfExists(out); Files.deleteIfExists(err);
                }
            }
        }
        log.accept("\n" + passed + " of " + total + " tests passed");
        return total - passed;
    }
    public static void main(String[] args) throws Exception {
        if (args.length == 1) {
            System.exit(suite(new File(args[0]).getCanonicalFile(), System.out::println));
        }
        SwingUtilities.invokeLater(() -> {
            JFileChooser picker = new JFileChooser();
            picker.setDialogTitle("Choose the MARS-LE folder containing Mars.class");
            picker.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (picker.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
            File mars = picker.getSelectedFile();
            if (!new File(mars, "Mars.class").isFile()) {
                JOptionPane.showMessageDialog(null, "Select the extracted MARS-LE folder containing Mars.class."); return;
            }
            JTextArea output = new JTextArea("Arcade ASM automated tests\n\n", 23, 55);
            output.setEditable(false);
            output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
            JFrame frame = new JFrame("Arcade ASM — Test results");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new JScrollPane(output)); frame.pack(); frame.setLocationRelativeTo(null); frame.setVisible(true);
            Consumer<String> log = line -> SwingUtilities.invokeLater(() -> output.append(line + "\n"));
            new Thread(() -> {
                try { suite(mars, log); } catch (Exception e) { log.accept("Cannot complete tests: " + e); }
            }).start();
        });
    }
}
