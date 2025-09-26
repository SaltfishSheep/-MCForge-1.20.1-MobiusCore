package saltsheep.mobiuscore.area;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class AreaSelector {

    public static AreaSelector instance = new AreaSelector();

    public void selectFirst(Player player, ItemStack storedItem, int x, int y, int z) {
        setFirst(storedItem, x, y, z);
        player.sendSystemMessage(
                Component.translatable("message.mobiuscore.selector.first")
                        .append(Component.nullToEmpty("("+x+","+y+","+z+")")));
    }

    public void selectSecond(Player player, ItemStack storedItem, int x, int y, int z) {
        setSecond(storedItem, x, y, z);
        player.sendSystemMessage(
                Component.translatable("message.mobiuscore.selector.second")
                        .append(Component.nullToEmpty("("+x+","+y+","+z+")")));
    }

    @Nullable
    public int[] getFirst(ItemStack storedItem) {
        var dataContainer = storedItem.getTagElement("mobiuscore:selector");
        if (dataContainer != null) {
            var data = dataContainer.getIntArray("first");
            if (data.length == 3)
                return data;
        }
        return null;
    }

    public void setFirst(ItemStack storedItem, int x, int y, int z) {
        var dataContainer = storedItem.getOrCreateTagElement("mobiuscore:selector");
        dataContainer.putIntArray("first", new int[]{x, y, z});
    }

    @Nullable
    public int[] getSecond(ItemStack storedItem) {
        var dataContainer = storedItem.getTagElement("mobiuscore:selector");
        if (dataContainer != null) {
            var data = dataContainer.getIntArray("second");
            if (data.length == 3)
                return data;
        }
        return null;
    }

    public void setSecond(ItemStack storedItem, int x, int y, int z) {
        var dataContainer = storedItem.getOrCreateTagElement("mobiuscore:selector");
        dataContainer.putIntArray("second", new int[]{x, y, z});
    }

}
