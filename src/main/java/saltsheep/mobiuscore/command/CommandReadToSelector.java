package saltsheep.mobiuscore.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import saltsheep.mobiuscore.ItemRegistry;
import saltsheep.mobiuscore.MobiusCore;
import saltsheep.mobiuscore.area.AreaManager;

public class CommandReadToSelector {

    public static CommandReadToSelector instance = new CommandReadToSelector();

    public int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = (CommandSourceStack) context.getSource();
            if (!source.isPlayer()) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_player"));
                return 0;
            }
            var player = source.getPlayerOrException();
            if (!player.getMainHandItem().is(ItemRegistry.SELECTOR.get())) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_selector"));
                return 0;
            }
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            if (AreaManager.instance.getArea(dimension, areaName) == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            if (AreaManager.instance.readToSelector(player.getMainHandItem(), dimension, areaName))
                source.sendSuccess(() -> Component.translatable("command.mobiuscore.selector.read_to.success"), true);
            else {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.read_to.fail"));
                return 0;
            }
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

}
