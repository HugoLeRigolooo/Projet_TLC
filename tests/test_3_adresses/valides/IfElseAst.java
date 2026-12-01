import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class IfElseAst {
    private IfElseAst() {
    }

    static CommonTree create() {
        CommonTree condition = new CommonTree(new CommonToken(WhileParser.EQUAL, "EQUAL"));
        condition.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        condition.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "oui")));

        CommonTree thenNil = new CommonTree(new CommonToken(WhileParser.NIL, "NIL"));
        CommonTree thenExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        thenExprs.addChild(thenNil);
        CommonTree thenVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        thenVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree thenAssign = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        thenAssign.addChild(thenVars);
        thenAssign.addChild(thenExprs);
        CommonTree thenCommands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        thenCommands.addChild(thenAssign);

        CommonTree elseSymbol = new CommonTree(new CommonToken(WhileParser.SYMBOL, "non"));
        CommonTree elseExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        elseExprs.addChild(elseSymbol);
        CommonTree elseVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        elseVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree elseAssign = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        elseAssign.addChild(elseVars);
        elseAssign.addChild(elseExprs);
        CommonTree elseCommands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        elseCommands.addChild(elseAssign);

        CommonTree branch = new CommonTree(new CommonToken(WhileParser.IF, "IF"));
        branch.addChild(condition);
        branch.addChild(thenCommands);
        branch.addChild(elseCommands);
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(branch);
        return commands;
    }
}
