package saltsheep.mobiuscore.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraftforge.event.RegisterCommandsEvent;

public class CommandRegistry {

    public static CommandRegistry instance = new CommandRegistry();

    public void register(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();

        dispatcher.register(
                Commands.literal("mobiuscore")
                        .then(Commands.literal("area")
                                .then(Commands.literal("create")
                                        .then(Commands.argument("name", StringArgumentType.word())
                                                .executes(CommandAreaCreate.instance::execute)
                                        )
                                )
                                .then(Commands.literal("save")
                                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                .then(Commands.argument("name", AreaNameArgument.areaName())
                                                        .then(Commands.argument("state", AreaStateArgument.areaState())
                                                                .executes(CommandAreaSave.instance::execute)
                                                        )
                                                )
                                        )
                                )
                                .then(Commands.literal("load")
                                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                .then(Commands.argument("name", AreaNameArgument.areaName())
                                                        .then(Commands.argument("state", AreaStateArgument.areaState())
                                                                .executes(CommandAreaLoad.instance::execute)
                                                        )
                                                )
                                        )
                                )
                                .then(Commands.literal("read_to_selector")
                                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                .then(Commands.argument("name", AreaNameArgument.areaName())
                                                        .executes(CommandReadToSelector.instance::execute)
                                                )
                                        )
                                )
                                .then(Commands.literal("list")
                                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                .executes(CommandAreaList.instance::execute_dimension)
                                                .then(Commands.argument("name", AreaNameArgument.areaName())
                                                        .executes(CommandAreaList.instance::execute_area)
                                                )
                                        )
                                )
                                .then(Commands.literal("delete")
                                        .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                .then(Commands.argument("name", AreaNameArgument.areaName())
                                                        .executes(CommandAreaDelete.instance::execute_area)
                                                        .then(Commands.argument("state", AreaStateArgument.areaState())
                                                                .executes(CommandAreaDelete.instance::execute_state)
                                                        )
                                                )
                                        )
                                )
                                .then(Commands.literal("tag")
                                        .then(Commands.literal("append")
                                                .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                        .then(Commands.argument("name", AreaNameArgument.areaName())
                                                                .then(Commands.argument("tag", AreaTagArgument.areaTag())
                                                                        .executes(CommandAreaTag.instance::execute_append)
                                                                )
                                                        )
                                                )
                                        )
                                        .then(Commands.literal("remove")
                                                .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                        .then(Commands.argument("name", AreaNameArgument.areaName())
                                                                .then(Commands.argument("tag", AreaTagArgument.areaTag())
                                                                        .executes(CommandAreaTag.instance::execute_remove)
                                                                )
                                                        )
                                                )
                                        )
                                        .then(Commands.literal("list")
                                                .then(Commands.argument("dimension", DimensionArgument.dimension())
                                                        .then(Commands.argument("name", AreaNameArgument.areaName())
                                                                .executes(CommandAreaTag.instance::execute_list)
                                                        )
                                                )
                                        )
                                )
                        )
        );

    }

}
