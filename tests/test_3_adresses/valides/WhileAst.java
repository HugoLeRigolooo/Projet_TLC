import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class WhileAst {
    private WhileAst() {
    }

    static CommonTree create() {
        CommonTree nil = new CommonTree(new CommonToken(WhileParser.NIL, "NIL"));
        CommonTree expressions = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        expressions.addChild(nil);
        CommonTree vars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree assignment = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignment.addChild(vars);
        assignment.addChild(expressions);
        CommonTree body = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        body.addChild(assignment);

        CommonTree loop = new CommonTree(new CommonToken(WhileParser.WHILE, "WHILE"));
        loop.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        loop.addChild(body);
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(loop);
        return commands;
    }
}
