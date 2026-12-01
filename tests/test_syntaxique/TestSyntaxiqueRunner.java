import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import tests.AbstractRunner;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.antlr.runtime.ANTLRFileStream;
import org.antlr.runtime.CommonTokenStream;


public class TestSyntaxiqueRunner extends AbstractRunner {

    @Override
    public void lancerTests(String pathDossier) {
        try (Stream<Path> fichiers = Files.walk(Path.of(pathDossier))) {
            fichiers
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".while"))
                .forEach(path -> analyserFichier(path.toFile()));
        } catch (Exception e) {
            System.err.println("Erreur lors du parcours : " + e.getMessage());
        }
    }

    @Override
    public void analyserFichier(File fichier) {
        try {
            ANTLRFileStream input = new ANTLRFileStream(fichier.getPath(), "UTF-8");

            WhileLexer lexer = new WhileLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            WhileParser parser = new WhileParser(tokens);

            ByteArrayOutputStream erreursAntrl = new ByteArrayOutputStream();
            PrintStream sortieErreurOriginale = System.err;

            try (PrintStream capture = new PrintStream(erreursAntrl, true, StandardCharsets.UTF_8.name())) {
                System.setErr(capture);
                parser.program();
            } finally {
                System.setErr(sortieErreurOriginale);
            }

            boolean syntaxeValide = parser.getNumberOfSyntaxErrors() == 0;

            System.out.print("Test '" + fichier.getName() + "': ");
            System.out.println(syntaxeValide ? "Succès" : "Échec");

            if (!syntaxeValide) {
                throw new RuntimeException("Erreur syntaxique: " + parser.getNumberOfSyntaxErrors()
                    + " erreurs détectées.\n" + erreursAntrl.toString(StandardCharsets.UTF_8).trim()
                );
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public static void main(String[] args) {
        TestSyntaxiqueRunner runner = new TestSyntaxiqueRunner();
        runner.lancerTests("./tests/test_syntaxique");
    }
}


