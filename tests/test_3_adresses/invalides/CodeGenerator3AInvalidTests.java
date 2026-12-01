import java.util.Arrays;
import java.util.List;

import org.antlr.runtime.tree.CommonTree;

public class CodeGenerator3AInvalidTests {
    private static int testsRun;

    public static void main(String[] args) {
        List<Runnable> tests = Arrays.asList(
                () -> testFalseExpected("nop avec une instruction attendue",
                        NopAst.create(),
                        new Instruction3A("NIL", null, null, "t0")),
                () -> testFalseExpected("mauvais ordre des affectations",
                        AssignmentNilSymbolAst.create(),
                        new Instruction3A("NIL", null, null, "t0"),
                        new Instruction3A("COPY", "t0", null, "X"),
                        new Instruction3A("SYMB", "bonjour", null, "t1"),
                        new Instruction3A("COPY", "t1", null, "Y")),
                () -> testFalseExpected("mauvaise cible du if",
                        IfElseAst.create(),
                        new Instruction3A("SYMB", "oui", null, "t0"),
                        new Instruction3A("EQUAL", "X", "t0", "t1"),
                        new Instruction3A("IF_FALSE", "t1", null, "L1"),
                        new Instruction3A("NIL", null, null, "t2"),
                        new Instruction3A("COPY", "t2", null, "Y"),
                        new Instruction3A("GOTO", null, null, "L1"),
                        new Instruction3A("LABEL", null, null, "L0"),
                        new Instruction3A("SYMB", "non", null, "t3"),
                        new Instruction3A("COPY", "t3", null, "Y"),
                        new Instruction3A("LABEL", null, null, "L1")),
                () -> testFalseExpected("mauvais resultat d'appel multiple",
                        MultiReturnCallAst.create(),
                        new Instruction3A("FUNC_BEGIN", null, null, "duo"),
                        new Instruction3A("COPY", "A", null, "X"),
                        new Instruction3A("COPY", "B", null, "Y"),
                        new Instruction3A("RETURN", "X", null, null),
                        new Instruction3A("RETURN", "Y", null, null),
                        new Instruction3A("FUNC_END", null, null, "duo"),
                        new Instruction3A("FUNC_BEGIN", null, null, "main"),
                        new Instruction3A("PARAM", "A", null, null),
                        new Instruction3A("PARAM", "A", null, null),
                        new Instruction3A("CALL", "duo", "2", "t0"),
                        new Instruction3A("POP_RET", null, null, "X"),
                        new Instruction3A("POP_RET", null, null, "Y"),
                        new Instruction3A("RETURN", "X", null, null),
                        new Instruction3A("RETURN", "Y", null, null),
                        new Instruction3A("FUNC_END", null, null, "main")));

        for (Runnable test : tests) {
            test.run();
        }

        System.out.println("Tests 3A invalides reussis : " + testsRun + "/" + tests.size()
                + " assertions fausses rejetees.");
    }

    private static void testFalseExpected(String name, CommonTree ast, Instruction3A... deliberatelyWrongExpected) {
        List<Instruction3A> actual = new CodeGenerator3A().generer(ast);
        try {
            CodeGenerator3AValidTests.assertInstructions(name, deliberatelyWrongExpected, actual);
        } catch (AssertionError expectedRejection) {
            testsRun++;
            return;
        }
        throw new AssertionError(name + ": une sortie attendue volontairement fausse "
                + "a ete acceptee.");
    }
}
