public class TestRunner {

    public static void main(String[] args) {
        System.out.println("=== Tests syntaxiques ===");
        TestSyntaxiqueRunner testsSyntaxiques = new TestSyntaxiqueRunner();
        testsSyntaxiques.lancerTests("./tests/test_syntaxique");

        System.out.println("\n=== Tests sémantiques ===");
        TestSemantiqueRunner testsSemantiques = new TestSemantiqueRunner();
        testsSemantiques.lancerTests("./tests/test_semantique");

        System.out.println("\n=== Tests 3 adresses valides ===");
        CodeGenerator3AValidTests.main(new String[0]);

        System.out.println("\n=== Tests 3 adresses invalides ===");
        CodeGenerator3AInvalidTests.main(new String[0]);

        System.out.println("\nTous les tests ont été exécutés.");
    }
}
