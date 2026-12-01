import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class ListAst {
    private ListAst() {
    }

    static CommonTree create() {
        CommonTree list = new CommonTree(new CommonToken(WhileParser.LIST, "LIST"));
        list.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "a")));
        list.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "b")));

        CommonTree vars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree expressions = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        expressions.addChild(list);

        CommonTree assignment = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignment.addChild(vars);
        assignment.addChild(expressions);
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(assignment);
        return commands;
    }
}
