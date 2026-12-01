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
import org.antlr.runtime.tree.CommonTree;


public class TestSemantiqueRunner extends AbstractRunner {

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
            
            WhileParser.program_return result = parser.program();

            if (parser.getNumberOfSyntaxErrors() > 0) {
                System.out.print("Test '" + fichier.getName() + "': Échec");
                System.err.println("\nErreur syntaxique: " + parser.getNumberOfSyntaxErrors() + " erreurs détectées.");
                return;
            }
            
            CommonTree ast = (CommonTree) result.getTree();
            TableSymboles table = new TableSymboles(ast, lexer, parser);
            table.remplissageTableSymboles();

            System.out.print("Test '" + fichier.getName() + "': Succès\n");
            
        } catch (Exception e) {
            System.out.print("Test '" + fichier.getName() + "': Échec\n");
            
            if (e instanceof IllegalArgumentException || 
                (e.getCause() != null && e.getCause() instanceof IllegalArgumentException)) {
                System.err.println(e.getMessage());
            } else {
                System.err.println("\nErreur: " + e.getMessage());
            }
        }
        System.out.println();
    }

    public static void main(String[] args) {
        TestSemantiqueRunner runner = new TestSemantiqueRunner();
        if (args.length > 0) {
            runner.lancerTests(args[0]);
        } else {
            runner.lancerTests("./tests/test_semantique");
        }
    }
}