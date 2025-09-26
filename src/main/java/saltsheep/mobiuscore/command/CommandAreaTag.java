package saltsheep.mobiuscore.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import saltsheep.mobiuscore.MobiusCore;
import saltsheep.mobiuscore.area.AreaManager;

public class CommandAreaTag {

    public static CommandAreaTag instance = new CommandAreaTag();

    public int execute_append(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var area = AreaManager.instance.getArea(dimension, areaName);
            if (area == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            var tag = context.getArgument("tag", String.class);
            if (area.hasTag(tag))
                source.sendSuccess(()->Component.translatable("command.mobiuscore.selector.area_tag_exists"), false);
            else {
                if (area.appendTag(tag))
                    source.sendSuccess(()->Component.translatable("command.mobiuscore.selector.area_tag_added"), true);
                else {
                    source.sendFailure(Component.translatable("command.mobiuscore.selector.area_tag_add_failed"));
                    return 0;
                }
            }
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

    public int execute_remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var area = AreaManager.instance.getArea(dimension, areaName);
            if (area == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            var tag = context.getArgument("tag", String.class);
            if (!area.hasTag(tag))
                source.sendSuccess(() -> Component.translatable("command.mobiuscore.selector.area_tag_no_exists"), false);
            else {
                if (area.appendTag(tag))
                    source.sendSuccess(()->Component.translatable("command.mobiuscore.selector.area_tag_removed"), true);
                else {
                    source.sendFailure(Component.translatable("command.mobiuscore.selector.area_tag_remove_failed"));
                    return 0;
                }
            }
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

    public int execute_list(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            var dimension = DimensionArgument.getDimension(context, "dimension");
            var areaName = context.getArgument("name", String.class);
            var area = AreaManager.instance.getArea(dimension, areaName);
            if (area == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_area"));
                return 0;
            }
            source.sendSystemMessage(Component.literal(String.join(",", area.listTags())));
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

}
