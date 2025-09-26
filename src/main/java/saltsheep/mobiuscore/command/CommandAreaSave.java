package saltsheep.mobiuscore.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import saltsheep.mobiuscore.MobiusCore;
import saltsheep.mobiuscore.area.AreaManager;

public class CommandAreaSave {
    public static CommandAreaSave instance = new CommandAreaSave();
    public int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var areaState = context.getArgument("state", String.class);
            if (AreaManager.instance.saveAreaState(dimension, areaName, areaState))
                context.getSource().sendSuccess(() -> Component.translatable("command.mobiuscore.selector.area_save.success").append(areaState), true);
            else {
                context.getSource().sendFailure(Component.translatable("command.mobiuscore.selector.area_save.fail"));
                return 0;
            }
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }
}
