import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class HdTlAst {
    private HdTlAst() {
    }

    static CommonTree create() {
        CommonTree hd = new CommonTree(new CommonToken(WhileParser.HD, "HD"));
        hd.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree tl = new CommonTree(new CommonToken(WhileParser.TL, "TL"));
        tl.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));

        CommonTree vars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "A")));
        vars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "B")));
        CommonTree expressions = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        expressions.addChild(hd);
        expressions.addChild(tl);

        CommonTree assignment = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignment.addChild(vars);
        assignment.addChild(expressions);
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(assignment);
        return commands;
    }
}
