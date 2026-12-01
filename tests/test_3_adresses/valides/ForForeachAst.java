import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class ForForeachAst {
    private ForForeachAst() {
    }

    static CommonTree create() {
        CommonTree forBody = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        forBody.addChild(new CommonTree(new CommonToken(WhileParser.NOP, "NOP")));
        CommonTree forLoop = new CommonTree(new CommonToken(WhileParser.FOR, "FOR"));
        forLoop.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "N")));
        forLoop.addChild(forBody);

        CommonTree list = new CommonTree(new CommonToken(WhileParser.LIST, "LIST"));
        list.addChild(new CommonTree(new CommonToken(WhileParser.SYMBOL, "a")));
        CommonTree foreachBody = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        foreachBody.addChild(new CommonTree(new CommonToken(WhileParser.NOP, "NOP")));
        CommonTree foreachLoop = new CommonTree(new CommonToken(WhileParser.FOREACH, "FOREACH"));
        foreachLoop.addChild(new CommonTree(new CommonToken(WhileParser.VARIABLE, "ITEM")));
        foreachLoop.addChild(list);
        foreachLoop.addChild(foreachBody);

        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(forLoop);
        commands.addChild(foreachLoop);
        return commands;
    }
}
