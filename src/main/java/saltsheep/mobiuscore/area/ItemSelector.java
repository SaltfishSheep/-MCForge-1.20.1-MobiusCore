package saltsheep.mobiuscore.area;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import saltsheep.mobiuscore.ItemRegistry;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSelector extends Item {

    public static ItemSelector instance() {
        return (ItemSelector) ItemRegistry.SELECTOR.get();
    }

    public ItemSelector(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooptip, TooltipFlag flag) {
        super.appendHoverText(stack,world,tooptip,flag);
        int[] first = AreaSelector.instance.getFirst(stack);
        int[] second = AreaSelector.instance.getSecond(stack);
        if (first != null)
            tooptip.add(Component.translatable("tooptip.mobiuscore.selector.0").withStyle(ChatFormatting.LIGHT_PURPLE).
                    append(Component.literal("("+first[0]+","+first[1]+","+first[2]+")").withStyle(ChatFormatting.LIGHT_PURPLE)));
        if (second != null)
            tooptip.add(Component.translatable("tooptip.mobiuscore.selector.1").withStyle(ChatFormatting.LIGHT_PURPLE).
                    append(Component.literal("("+second[0]+","+second[1]+","+second[2]+")").withStyle(ChatFormatting.LIGHT_PURPLE)));
    }

}
