import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class AssignmentNilSymbolAst {
    private AssignmentNilSymbolAst() {
    }

    static CommonTree create() {
        CommonTree vars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));

        CommonTree expressions = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        expressions.addChild(new CommonTree(new CommonToken(WhileParser.NIL, "NIL")));
        expressions.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "bonjour")));

        CommonTree assignment = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignment.addChild(vars);
        assignment.addChild(expressions);

        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(assignment);
        return commands;
    }
}