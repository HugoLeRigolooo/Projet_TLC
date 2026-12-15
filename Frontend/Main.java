import java.nio.file.Files;

import java.io.File;
import java.util.Arrays;
import org.antlr.runtime.ANTLRFileStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.tree.CommonTree;

public class Main {
    private static boolean analyserFichier(File fichier) {
        System.out.println("\n=== Fichier : " + fichier.getPath() + " ===");
        try {
            String contenuSource = new String(Files.readAllBytes(fichier.toPath()), "UTF-8");
            System.out.println("Fichier de test : ");
            System.out.println(contenuSource);
            
            // lecture du fichier .while
            ANTLRFileStream input = new ANTLRFileStream(fichier.getPath(), "UTF-8");

            // decoupage en tokens
            WhileLexer lexer = new WhileLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            // analyse syntaxique et construction de l'AST
            WhileParser parser = new WhileParser(tokens);
            WhileParser.program_return result = parser.program();

            if (parser.getNumberOfSyntaxErrors() > 0) {
                System.err.println("Compilation interrompue : erreurs syntaxiques detectees.");
                return false;
            }
            
            // génération de l'AST
            CommonTree ast = (CommonTree) result.getTree();
            System.out.println("AST genere avec succes :");
            System.out.println(ast.toStringTree());

            // Analyse sémantique: table des symboles:

            TableSymboles t1 = new TableSymboles(ast,lexer,parser);
            t1.parcourtProfondeurArbre(t1.ast);
            t1.remplissageTableSymboles();
            System.out.println(t1.getTable());
            CodeGenerator3A gen3A = new CodeGenerator3A();
            java.util.List<Instruction3A> code3A = gen3A.generer(ast);

            System.out.println("\nCode 3 adresses genere :");
            for (Instruction3A inst : code3A) {
                System.out.println(inst);
            }
            
                String nomSource = fichier.getName();
                String nomJava = nomSource.endsWith(".while")
                    ? nomSource.substring(0, nomSource.length() - ".while".length()) + ".java"
                    : nomSource + ".java";
                String cheminJava = fichier.toPath().resolveSibling(nomJava).toString();
                JavaGenerator.genererFichier(code3A, t1, cheminJava);
                System.out.println(cheminJava + " genere");

            return true;

       
            

        } catch (Exception e) {
            System.err.println("Erreur lors de l'analyse du fichier : " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage : java Main <fichier.while | dossier>");
            System.exit(1);
        }

        File cible = new File(args[0]);
        if (!cible.exists()) {
            System.err.println("Chemin introuvable : " + args[0]);
            System.exit(1);
        }

        boolean toutOk = true;

        if (cible.isDirectory()) {
            File[] fichiersWhile = cible.listFiles((dir, name) -> name.endsWith(".while"));
            if (fichiersWhile == null || fichiersWhile.length == 0) {
                System.err.println("Aucun fichier .while trouve dans : " + args[0]);
                System.exit(1);
            }
            Arrays.sort(fichiersWhile);
            for (File f : fichiersWhile) {
                if (!analyserFichier(f)) {
                    toutOk = false;
                }
            }
        } else {
            if (!analyserFichier(cible)) {
                toutOk = false;
            }
        }

        if (!toutOk) {
            System.exit(1);
        }
    }
}

