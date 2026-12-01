import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class MultiReturnCallAst {
    private MultiReturnCallAst() {
    }

    static CommonTree create() {
        CommonTree duoInputs = new CommonTree(new CommonToken(WhileParser.INPUTS, "INPUTS"));
        duoInputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "A")));
        duoInputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "B")));
        CommonTree duoBody = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));

        CommonTree assignXVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        assignXVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        CommonTree assignXExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        assignXExprs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "A")));
        CommonTree assignX = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignX.addChild(assignXVars);
        assignX.addChild(assignXExprs);

        CommonTree assignYVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        assignYVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree assignYExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        assignYExprs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "B")));
        CommonTree assignY = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        assignY.addChild(assignYVars);
        assignY.addChild(assignYExprs);
        duoBody.addChild(assignX);
        duoBody.addChild(assignY);

        CommonTree duoOutputs = new CommonTree(new CommonToken(WhileParser.OUTPUTS, "OUTPUTS"));
        duoOutputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        duoOutputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree duo = new CommonTree(new CommonToken(WhileParser.FUNCTION, "FUNCTION"));
        duo.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "duo")));
        duo.addChild(duoInputs);
        duo.addChild(duoBody);
        duo.addChild(duoOutputs);

        CommonTree call = new CommonTree(new CommonToken(WhileParser.CALL, "CALL"));
        call.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "duo")));
        call.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "A")));
        call.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "A")));
        CommonTree mainInputs = new CommonTree(new CommonToken(WhileParser.INPUTS, "INPUTS"));
        mainInputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "A")));
        CommonTree mainVars = new CommonTree(new CommonToken(WhileParser.VARS, "VARS"));
        mainVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        mainVars.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree mainExprs = new CommonTree(new CommonToken(WhileParser.EXPRS, "EXPRS"));
        mainExprs.addChild(call);
        CommonTree mainAssign = new CommonTree(new CommonToken(WhileParser.ASSIGN, "ASSIGN"));
        mainAssign.addChild(mainVars);
        mainAssign.addChild(mainExprs);
        CommonTree mainBody = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        mainBody.addChild(mainAssign);
        CommonTree mainOutputs = new CommonTree(new CommonToken(WhileParser.OUTPUTS, "OUTPUTS"));
        mainOutputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "X")));
        mainOutputs.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "Y")));
        CommonTree main = new CommonTree(new CommonToken(WhileParser.FUNCTION, "FUNCTION"));
        main.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "main")));
        main.addChild(mainInputs);
        main.addChild(mainBody);
        main.addChild(mainOutputs);

        CommonTree program = new CommonTree(new CommonToken(WhileParser.PROGRAM, "PROGRAM"));
        program.addChild(duo);
        program.addChild(main);
        return program;
    }
}
