package com.irtimaled.bbor.client.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

class CommandHelper {
    static void feedback(CommandContext<CommandSourceStack> context, String format, Object... values) {
        context.getSource().sendSuccess(() -> Component.translatable(format, values), false);
    }

    static boolean lastNodeIsLiteral(CommandContext<CommandSourceStack> context, String literal) {
        CommandNode lastNode = getLastNode(context);
        if (lastNode instanceof LiteralCommandNode) {
            LiteralCommandNode literalCommandNode = (LiteralCommandNode) lastNode;
            return literalCommandNode.getLiteral().equals(literal);
        }
        return false;
    }

    private static CommandNode getLastNode(CommandContext<CommandSourceStack> context) {
        ParsedCommandNode[] nodes = context.getNodes().toArray(new ParsedCommandNode[0]);
        if (nodes.length == 0) return null;
        return nodes[nodes.length - 1].getNode();
    }
}
