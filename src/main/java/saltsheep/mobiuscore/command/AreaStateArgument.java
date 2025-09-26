package saltsheep.mobiuscore.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import saltsheep.mobiuscore.area.AreaManager;
import saltsheep.mobiuscore.util.Todo;

import java.util.concurrent.CompletableFuture;

@Todo("TODO: suggest area states at client side.")
public class AreaStateArgument implements ArgumentType<String> {

    static {
        ArgumentTypeInfos.registerByClass(AreaStateArgument.class, SingletonArgumentInfo.contextFree(AreaStateArgument::areaState));
    }

    @Override
    public String parse(StringReader stringReader) throws CommandSyntaxException {
        return stringReader.readUnquotedString();
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> pContext, SuggestionsBuilder pBuilder) {
        try {
            if (!(pContext.getSource() instanceof CommandSourceStack))
                return Suggestions.empty();
            var dimension = DimensionArgument.getDimension((CommandContext<CommandSourceStack>) pContext, "dimension");
            var name = pContext.getArgument("name", String.class);
            return SharedSuggestionProvider.suggest(AreaManager.instance.getArea(dimension, name).listStateNames(), pBuilder);
        } catch (CommandSyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public static AreaStateArgument areaState() {
        return new AreaStateArgument();
    }

}
