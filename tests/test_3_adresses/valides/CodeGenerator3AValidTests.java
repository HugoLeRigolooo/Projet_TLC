import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.antlr.runtime.tree.CommonTree;

public class CodeGenerator3AValidTests {
    private static int testsRun;

    public static void main(String[] args) {
        List<Runnable> tests = Arrays.asList(
        () -> test("nop", NopAst.create()),
        () -> test("affectations nil et symbole", AssignmentNilSymbolAst.create(),
                instruction("NIL", null, null, "t0"),
                instruction("SYMB", "bonjour", null, "t1"),
                instruction("COPY", "t0", null, "X"),
                instruction("COPY", "t1", null, "Y")),
        () -> test("liste", ListAst.create(),
                instruction("NIL", null, null, "t0"),
                instruction("SYMB", "b", null, "t1"),
                instruction("CONS", "t1", "t0", "t2"),
                instruction("SYMB", "a", null, "t3"),
                instruction("CONS", "t3", "t2", "t4"),
                instruction("COPY", "t4", null, "X")),
        () -> test("cons de plusieurs elements", ConsMultipleAst.create(),
                instruction("SYMB", "c", null, "t0"),
                instruction("SYMB", "b", null, "t1"),
                instruction("CONS", "t1", "t0", "t2"),
                instruction("SYMB", "a", null, "t3"),
                instruction("CONS", "t3", "t2", "t4"),
                instruction("COPY", "t4", null, "X")),
        () -> test("cons vide et unaire", ConsVideEtUnaireAst.create(),
                instruction("NIL", null, null, "t0"),
                instruction("COPY", "t0", null, "X"),
                instruction("COPY", "X", null, "Y")),
        () -> test("hd et tl", HdTlAst.create(),
                instruction("HD", "X", null, "t0"),
                instruction("TL", "Y", null, "t1"),
                instruction("COPY", "t0", null, "A"),
                instruction("COPY", "t1", null, "B")),
        () -> test("if/else", IfElseAst.create(),
                instruction("SYMB", "oui", null, "t0"),
                instruction("EQUAL", "X", "t0", "t1"),
                instruction("IF_FALSE", "t1", null, "L0"),
                instruction("NIL", null, null, "t2"),
                instruction("COPY", "t2", null, "Y"),
                instruction("GOTO", null, null, "L1"),
                instruction("LABEL", null, null, "L0"),
                instruction("SYMB", "non", null, "t3"),
                instruction("COPY", "t3", null, "Y"),
                instruction("LABEL", null, null, "L1")),
        () -> test("while", WhileAst.create(),
                instruction("LABEL", null, null, "L0"),
                instruction("IF_FALSE", "X", null, "L1"),
                instruction("NIL", null, null, "t0"),
                instruction("COPY", "t0", null, "X"),
                instruction("GOTO", null, null, "L0"),
                instruction("LABEL", null, null, "L1")),
        () -> test("for et foreach", ForForeachAst.create(),
                instruction("INT_VAL", "N", null, "t0"),
                instruction("LABEL", null, null, "L0"),
                instruction("IF_FALSE", "t0", null, "L1"),
                instruction("DEC", "t0", null, "t0"),
                instruction("GOTO", null, null, "L0"),
                instruction("LABEL", null, null, "L1"),
                instruction("NIL", null, null, "t1"),
                instruction("SYMB", "a", null, "t2"),
                instruction("CONS", "t2", "t1", "t3"),
                instruction("COPY", "t3", null, "t4"),
                instruction("LABEL", null, null, "L2"),
                instruction("IF_FALSE", "t4", null, "L3"),
                instruction("HD", "t4", null, "ITEM"),
                instruction("TL", "t4", null, "t4"),
                instruction("GOTO", null, null, "L2"),
                instruction("LABEL", null, null, "L3")),
        () -> test("appel de fonction comme expression", FunctionCallExpressionAst.create(),
                instruction("SYMB", "valeur", null, "t0"),
                instruction("PARAM", "t0", null, null),
                instruction("CALL", "identite", "1", "t1"),
                instruction("COPY", "t1", null, "Result")),
        () -> test("appel avec plusieurs valeurs de retour", MultiReturnCallAst.create(),
                instruction("FUNC_BEGIN", null, null, "duo"),
                instruction("COPY", "A", null, "X"),
                instruction("COPY", "B", null, "Y"),
                instruction("RETURN", "X", null, null),
                instruction("RETURN", "Y", null, null),
                instruction("FUNC_END", null, null, "duo"),
                instruction("FUNC_BEGIN", null, null, "main"),
                instruction("PARAM", "A", null, null),
                instruction("PARAM", "A", null, null),
                instruction("CALL", "duo", "2", null),
                instruction("POP_RET", null, null, "X"),
                instruction("POP_RET", null, null, "Y"),
                instruction("RETURN", "X", null, null),
                instruction("RETURN", "Y", null, null),
                instruction("FUNC_END", null, null, "main")));

        for (Runnable test : tests) {
            test.run();
        }

        System.out.println("Tests 3A valides reussis : " + testsRun + "/" + tests.size());
    }

    private static void test(String name, CommonTree ast, Instruction3A... expected) {
        List<Instruction3A> actual = new CodeGenerator3A().generer(ast);
        assertInstructions(name, expected, actual);
        testsRun++;
    }

    static void assertInstructions(String name, Instruction3A[] expected, List<Instruction3A> actual) {
        if (expected.length != actual.size()) {
            throw new AssertionError(name + ": nombre d'instructions attendu "
                    + expected.length + ", obtenu " + actual.size()
                    + "\nAttendu : " + format(expected)
                    + "\nObtenu :  " + format(actual));
        }

        for (int i = 0; i < expected.length; i++) {
            Instruction3A expectedInstruction = expected[i];
            Instruction3A actualInstruction = actual.get(i);
            if (!sameInstruction(expectedInstruction, actualInstruction)) {
                throw new AssertionError(name + ": instruction " + i
                        + "\nAttendu : " + expectedInstruction
                        + "\nObtenu :  " + actualInstruction);
            }
        }
    }

    private static boolean sameInstruction(Instruction3A expected, Instruction3A actual) {
        return Objects.equals(expected.op, actual.op)
                && Objects.equals(expected.arg1, actual.arg1)
                && Objects.equals(expected.arg2, actual.arg2)
                && Objects.equals(expected.result, actual.result);
    }

    private static String format(Instruction3A[] instructions) {
        List<String> lines = new ArrayList<>();
        for (Instruction3A instruction : instructions) {
            lines.add(instruction.toString());
        }
        return lines.toString();
    }

    private static String format(List<Instruction3A> instructions) {
        List<String> lines = new ArrayList<>();
        for (Instruction3A instruction : instructions) {
            lines.add(instruction.toString());
        }
        return lines.toString();
    }

    private static Instruction3A instruction(String op, String arg1, String arg2, String result) {
        return new Instruction3A(op, arg1, arg2, result);
    }
}
