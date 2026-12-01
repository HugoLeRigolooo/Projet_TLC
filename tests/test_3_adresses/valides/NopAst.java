import org.antlr.runtime.CommonToken;
import org.antlr.runtime.tree.CommonTree;

final class NopAst {
    private NopAst() {
    }

    static CommonTree create() {
        CommonTree nop = new CommonTree(new CommonToken(WhileParser.NOP, "NOP"));
        CommonTree commands = new CommonTree(new CommonToken(WhileParser.COMMANDS, "COMMANDS"));
        commands.addChild(nop);
        return commands;
    }
}
