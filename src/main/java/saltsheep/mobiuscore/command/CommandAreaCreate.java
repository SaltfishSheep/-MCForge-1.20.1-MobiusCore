package saltsheep.mobiuscore.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import saltsheep.mobiuscore.ItemRegistry;
import saltsheep.mobiuscore.MobiusCore;
import saltsheep.mobiuscore.area.AreaManager;
import saltsheep.mobiuscore.area.AreaSelector;

public class CommandAreaCreate {

    public static CommandAreaCreate instance = new CommandAreaCreate();

    public int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        try {
            CommandSourceStack source = context.getSource();
            if (!source.isPlayer()) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_player"));
                return 0;
            }
            Player player = source.getPlayerOrException();
            ItemStack storedItem = player.getMainHandItem();
            if (!storedItem.is(ItemRegistry.SELECTOR.get())) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_selector"));
                return 0;
            }
            int[] first = AreaSelector.instance.getFirst(storedItem);
            int[] second = AreaSelector.instance.getSecond(storedItem);
            if (first == null || second == null) {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.no_select"));
                return 0;
            }
            String areaName = context.getArgument("name", String.class);
            if (AreaManager.instance.createArea((ServerLevel) player.level(), areaName, first, second))
                source.sendSuccess(() -> Component.translatable("command.mobiuscore.selector.create_success", areaName).append(player.level().dimension().location().toString()), true);
            else {
                source.sendFailure(Component.translatable("command.mobiuscore.selector.create_fail", areaName));
                return 0;
            }
            return 1;
        } catch (Throwable e) {
            MobiusCore.LOGGER.error("Something happened in processing command",e);
            throw e;
        }
    }

}
