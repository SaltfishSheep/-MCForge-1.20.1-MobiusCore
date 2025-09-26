package saltsheep.mobiuscore.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import saltsheep.mobiuscore.MobiusCore;
import saltsheep.mobiuscore.area.AreaManager;

public class CommandAreaList {

    public static CommandAreaList instance = new CommandAreaList();

    public int execute_dimension(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areas = AreaManager.instance.listAreaNames(dimension);
            source.sendSystemMessage(Component.literal(String.join(",", areas)));
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

    public int execute_area(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var area = AreaManager.instance.getArea(dimension, areaName);
            if (area != null)
                source.sendSystemMessage(Component.literal(String.join(",", area.listStateNames())));
            else {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

}
