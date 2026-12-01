import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class ConsVideEtUnaireAst {
    private ConsVideEtUnaireAst() {
    }

    static CommonTree create() {
        CommonTree emptyCons = new CommonTree(new CommonToken(WhileParser.CONS, "CONS"));
        CommonTree emptyExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        emptyExprs.addChild(emptyCons);
        CommonTree xVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        xVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree assignX = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignX.addChild(xVars);
        assignX.addChild(emptyExprs);

        CommonTree unaryCons = new CommonTree(new CommonToken(WhileParser.CONS, "CONS"));
        unaryCons.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree unaryExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        unaryExprs.addChild(unaryCons);
        CommonTree yVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        yVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree assignY = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignY.addChild(yVars);
        assignY.addChild(unaryExprs);

        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(assignX);
        commands.addChild(assignY);
        return commands;
    }
}
