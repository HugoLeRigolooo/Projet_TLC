import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class ConsMultipleAst {
    private ConsMultipleAst() {
    }

    static CommonTree create() {
        CommonTree cons = new CommonTree(new CommonToken(WhileParser.CONS, "CONS"));
        cons.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "a")));
        cons.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "b")));
        cons.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "c")));

        CommonTree vars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree expressions = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        expressions.addChild(cons);

        CommonTree assignment = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignment.addChild(vars);
        assignment.addChild(expressions);
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(assignment);
        return commands;
    }
}
