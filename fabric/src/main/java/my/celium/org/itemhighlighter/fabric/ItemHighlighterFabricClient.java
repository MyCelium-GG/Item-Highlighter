package my.celium.org.itemhighlighter.fabric;

import my.celium.org.command.Arguments;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import my.celium.org.itemhighlighter.HighlightStore;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import my.celium.org.itemhighlighter.client.HighlightActions;
import my.celium.org.itemhighlighter.client.HighlightClient;
import my.celium.org.itemhighlighter.client.TooltipLines;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.network.chat.Component;

public final class ItemHighlighterFabricClient implements ClientModInitializer {
    private static final String COMMAND_ROOT = "hl";
    private static final String ARGUMENT_COLOR = "color";
    private static final String LITERAL_CLEAR = "clear";
    private static final String LITERAL_LIST = "list";

    @Override
    public void onInitializeClient() {
        if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("mycel")) {
            net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
                    my.celium.org.itemhighlighter.MissingMycel::tick);
            return;
        }
        HighlightStore.load();
        KeyMappingHelper.registerKeyMapping(HighlightClient.OPEN_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(HighlightClient::tick);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (TooltipLines.applies(stack)) {
                Component line = TooltipLines.lineFor(stack);
                if (line != null) {
                    lines.add(line);
                }
            }
        });
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> dispatcher.register(buildCommand()));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildCommand() {
        // Literals first: the color argument is a greedy string (so #, & and
        // § colors parse unquoted) and would otherwise also match these words.
        // dispatchColorArgument routes them as a safety net either way.
        return LiteralArgumentBuilder.<FabricClientCommandSource>literal(COMMAND_ROOT)
                .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal(LITERAL_CLEAR)
                        .executes(context -> deliver(context.getSource(), HighlightActions.clearHeld())))
                .then(LiteralArgumentBuilder.<FabricClientCommandSource>literal(LITERAL_LIST)
                        .executes(context -> deliver(context.getSource(), HighlightActions.list())))
                .then(RequiredArgumentBuilder.<FabricClientCommandSource, String>argument(
                                ARGUMENT_COLOR, Arguments.greedyString())
                        .executes(context -> deliver(context.getSource(),
                                HighlightActions.dispatchColorArgument(
                                        StringArgumentType.getString(context, ARGUMENT_COLOR)))))
                .executes(context -> deliver(context.getSource(), HighlightActions.openMenu()));
    }

    private static int deliver(FabricClientCommandSource source, HighlightActions.Result result) {
        if (result.message() == null) {
            return result.code();
        }
        if (result.success()) {
            source.sendFeedback(result.message());
        } else {
            source.sendError(result.message());
        }
        return result.code();
    }
}
