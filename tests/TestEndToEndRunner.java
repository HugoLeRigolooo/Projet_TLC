import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.antlr.runtime.ANTLRFileStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.tree.CommonTree;
import tests.AbstractRunner;

public class TestEndToEndRunner extends AbstractRunner {

    private final String classPath;
    private final Path runtimeSourcePath;

    public TestEndToEndRunner(String classPath, Path runtimeSourcePath) {
        this.classPath = classPath;
        this.runtimeSourcePath = runtimeSourcePath;
    }

    @Override
    public void lancerTests(String pathDossier) {
        try (Stream<Path> fichiers = Files.walk(Path.of(pathDossier))) {
            fichiers
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".while"))
                .sorted()
                .forEach(path -> analyserFichier(path.toFile()));
        } catch (Exception e) {
            System.err.println("Erreur lors du parcours : " + e.getMessage());
        }
    }

    @Override
    public void analyserFichier(File fichier) {
        Path tempDir = null;
        try {
            // 1. Lexer + Parser
            ANTLRFileStream input = new ANTLRFileStream(fichier.getPath(), "UTF-8");
            WhileLexer lexer = new WhileLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            WhileParser parser = new WhileParser(tokens);
            WhileParser.program_return result = parser.program();

            if (lexer.getNumberOfSyntaxErrors() > 0 || parser.getNumberOfSyntaxErrors() > 0) {
                afficherResultat(fichier, true);
                return;
            }

            // 2. Analyse semantique
            CommonTree ast = (CommonTree) result.getTree();
            TableSymboles table = new TableSymboles(ast, lexer, parser);
            table.parcourtProfondeurArbre(table.ast);
            table.remplissageTableSymboles();

            // 3. Code 3 adresses + Generation Java
            CodeGenerator3A gen3A = new CodeGenerator3A();
            List<Instruction3A> code3A = gen3A.generer(ast);
            String codeJava = JavaGenerator.genererCodeJava(code3A, table);

            tempDir = Files.createTempDirectory("e2e_while_");
            Path generatedJava = tempDir.resolve("ProgrammeGenere.java");
            Files.writeString(generatedJava, codeJava, StandardCharsets.UTF_8);

            // 4. Compilation du programme genere (avec le classpath du projet / runtime)
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new IllegalStateException("Aucun compilateur Java disponible (utiliser un JDK, pas un JRE).");
            }

            List<String> javacArgs = new ArrayList<>();
            javacArgs.add("-encoding");
            javacArgs.add("UTF-8");
            javacArgs.add("-cp");
            javacArgs.add(classPath);
            javacArgs.add("-d");
            javacArgs.add(tempDir.toString());
            javacArgs.add(generatedJava.toString());
            if (runtimeSourcePath != null && Files.exists(runtimeSourcePath)) {
                javacArgs.add(runtimeSourcePath.toString());
                Path runtimeDir = runtimeSourcePath.getParent();
                if (runtimeDir != null && Files.isDirectory(runtimeDir)) {
                    try (Stream<Path> extraSources = Files.list(runtimeDir)) {
                        extraSources
                            .filter(Files::isRegularFile)
                            .filter(p -> p.toString().endsWith(".java"))
                            .filter(p -> !p.toAbsolutePath().normalize().equals(runtimeSourcePath.toAbsolutePath().normalize()))
                            .forEach(p -> javacArgs.add(p.toString()));
                    }
                }
            }

            int compileCode = compiler.run(null, null, null, javacArgs.toArray(new String[0]));
            if (compileCode != 0) {
                afficherResultat(fichier, true);
                System.err.println("Echec compilation Java pour " + fichier.getName());
                return;
            }

            // 5. Execution du programme genere
            List<String> runCmd = new ArrayList<>();
            runCmd.add("java");
            runCmd.add("-cp");
            runCmd.add(tempDir.toString() + File.pathSeparator + classPath);
            runCmd.add("ProgrammeGenere");

            Path argsFile = remplacerExtension(fichier.toPath(), ".args");
            if (Files.exists(argsFile)) {
                String ligneArgs = Files.readString(argsFile, StandardCharsets.UTF_8).trim();
                if (!ligneArgs.isEmpty()) {
                    for (String arg : ligneArgs.split("\\s+")) {
                        runCmd.add(arg);
                    }
                }
            }

            ProcessBuilder pb = new ProcessBuilder(runCmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            StringBuilder sortieBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String ligne;
                while ((ligne = reader.readLine()) != null) {
                    sortieBuilder.append(ligne).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                afficherResultat(fichier, true);
                System.err.println("Erreur execution (code " + exitCode + ") :\n" + sortieBuilder);
                return;
            }

            // 6. Verification de la sortie attendue (.expected)
            Path expectedFile = remplacerExtension(fichier.toPath(), ".expected");
            if (Files.exists(expectedFile)) {
                String attendu = normaliser(Files.readString(expectedFile, StandardCharsets.UTF_8));
                String obtenu = normaliser(sortieBuilder.toString());
                boolean correspond = attendu.equals(obtenu);
                afficherResultat(fichier, !correspond);
                if (!correspond) {
                    System.err.println("Sortie attendue :\n" + attendu);
                    System.err.println("Sortie obtenue  :\n" + obtenu);
                }
            } else {
                afficherResultat(fichier, false);
            }

        } catch (Exception e) {
            boolean erreurAttendue = e instanceof IllegalArgumentException
                    || (e.getCause() != null && e.getCause() instanceof IllegalArgumentException);
            if (erreurAttendue) {
                afficherResultat(fichier, true);
            } else {
                afficherEchec(fichier);
            }
            System.err.println("Erreur sur " + fichier.getName() + " : " + e.getMessage());
        } finally {
            if (tempDir != null) {
                supprimerDossier(tempDir);
            }
        }
    }

    private Path remplacerExtension(Path chemin, String nouvelleExt) {
        String nom = chemin.toString();
        int indexPoint = nom.lastIndexOf('.');
        String base = (indexPoint > 0) ? nom.substring(0, indexPoint) : nom;
        return Path.of(base + nouvelleExt);
    }

    private String normaliser(String texte) {
        return texte.replace("\r\n", "\n").trim();
    }

    private void supprimerDossier(Path dossier) {
        try (Stream<Path> walk = Files.walk(dossier)) {
            walk.sorted((a, b) -> b.compareTo(a))
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (Exception ignored) {
                    }
                });
        } catch (Exception ignored) {
        }
    }

    public static void main(String[] args) {
        String dossierTests = (args.length > 0) ? args[0] : "./tests/test_end_to_end/valides";
        String cp = (args.length > 1) ? args[1] : ".";
        Path runtimeSrc = (args.length > 2) ? Path.of(args[2]) : Path.of("./Backend/Runtime/runtime.java");

        TestEndToEndRunner runner = new TestEndToEndRunner(cp, runtimeSrc);
        runner.lancerTests(dossierTests);
    }
}