package my.celium.org.itemhighlighter.forge;

import my.celium.org.command.Arguments;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Either;

import my.celium.org.itemhighlighter.HighlightStore;
import my.celium.org.itemhighlighter.ItemHighlighterMod;
import my.celium.org.itemhighlighter.client.HighlightActions;
import my.celium.org.itemhighlighter.client.HighlightClient;
import my.celium.org.itemhighlighter.client.TooltipLines;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.TickEvent;

public final class ClientItemHighlighter {
    private static final String COMMAND_ROOT = "hl";
    private static final String ARGUMENT_COLOR = "color";
    private static final String LITERAL_CLEAR = "clear";
    private static final String LITERAL_LIST = "list";

    private ClientItemHighlighter() {
    }

    public static void register() {
        HighlightStore.load();
        RegisterKeyMappingsEvent.BUS.addListener(event -> event.register(HighlightClient.OPEN_KEY));
        RenderTooltipEvent.GatherComponents.BUS.addListener(ClientItemHighlighter::onGatherTooltip);
        TickEvent.ClientTickEvent.Post.BUS.addListener(ClientItemHighlighter::onClientTick);
        RegisterClientCommandsEvent.BUS.addListener(ClientItemHighlighter::onRegisterCommands);
    }

    private static void onGatherTooltip(RenderTooltipEvent.GatherComponents event) {
        if (TooltipLines.applies(event.getItemStack())) {
            Component line = TooltipLines.lineFor(event.getItemStack());
            if (line != null) {
                event.getTooltipElements()
                        .add(Either.<FormattedText, TooltipComponent>left(line));
            }
        }
    }

    private static void onRegisterCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(buildCommand());
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        HighlightClient.tick(Minecraft.getInstance());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildCommand() {
        // Literals first: the color argument is a greedy string (so #, & and
        // § colors parse unquoted) and would otherwise also match these words.
        // dispatchColorArgument routes them as a safety net either way.
        return Commands.literal(COMMAND_ROOT)
                .then(Commands.literal(LITERAL_CLEAR)
                        .executes(context -> deliver(context.getSource(), HighlightActions.clearHeld())))
                .then(Commands.literal(LITERAL_LIST)
                        .executes(context -> deliver(context.getSource(), HighlightActions.list())))
                .then(Commands.argument(ARGUMENT_COLOR, Arguments.greedyString())
                        .executes(context -> deliver(context.getSource(),
                                HighlightActions.dispatchColorArgument(
                                        StringArgumentType.getString(context, ARGUMENT_COLOR)))))
                .executes(context -> deliver(context.getSource(), HighlightActions.openMenu()));
    }

    private static int deliver(CommandSourceStack source, HighlightActions.Result result) {
        if (result.message() == null) {
            return result.code();
        }
        if (result.success()) {
            source.sendSuccess(result::message, false);
        } else {
            source.sendFailure(result.message());
        }
        return result.code();
    }
}
