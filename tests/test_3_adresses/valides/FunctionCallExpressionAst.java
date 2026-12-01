import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class FunctionCallExpressionAst {
    private FunctionCallExpressionAst() {
    }

    static CommonTree create() {
        CommonTree call = new CommonTree(new CommonToken(WhileParser.CALL, "CALL"));
        call.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "identite")));
        call.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "valeur")));

        CommonTree vars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Result")));
        CommonTree expressions = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        expressions.addChild(call);
        CommonTree assignment = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignment.addChild(vars);
        assignment.addChild(expressions);
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(assignment);
        return commands;
    }
}
