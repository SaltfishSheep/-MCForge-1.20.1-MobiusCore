package saltsheep.mobiuscore.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import saltsheep.mobiuscore.MobiusCore;
import saltsheep.mobiuscore.area.AreaManager;

public class CommandAreaDelete {

    public static CommandAreaDelete instance = new CommandAreaDelete();

    public int execute_area(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var area = AreaManager.instance.getArea(dimension, areaName);
            if (area == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            if (AreaManager.instance.deleteArea(dimension, areaName)) {
                source.sendSuccess(() -> Component.translatable("command.mobiuscore.selector.delete_area_success", areaName), true);
                return 1;
            } else {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.delete_area_fail", areaName));
                return 0;
            }
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

    public int execute_state(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var area = AreaManager.instance.getArea(dimension, areaName);
            if (area == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            var areaStateName = context.getArgument("state", String.class);
            var areaState = area.getState(areaStateName);
            if (areaState == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area_state"));
                return 0;
            }
            if (AreaManager.instance.deleteAreaState(dimension, areaName, areaStateName)) {
                source.sendSuccess(() -> Component.translatable("command.mobiuscore.selector.delete_area_state_success", areaName, areaStateName), true);
                return 1;
            } else {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.delete_area_state_fail", areaName, areaStateName));
                return 0;
            }
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

}
