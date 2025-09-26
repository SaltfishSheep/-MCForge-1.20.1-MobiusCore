package saltsheep.mobiuscore.area;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import saltsheep.mobiuscore.ItemRegistry;

public class AreaHandler {

    public static AreaHandler instance = new AreaHandler();

    public void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer().getServer() == null || event.getPlayer().level().isClientSide())
            return;
        var player = event.getPlayer();
        if (player.getMainHandItem().is(ItemRegistry.SELECTOR.get())) {
            AreaSelector.instance.selectFirst(player, player.getMainHandItem(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ());
            event.setCanceled(true);
        }
    }

    public void onInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().getServer() == null || event.getEntity().level().isClientSide())
            return;
        var player = event.getEntity();
        if (player.getMainHandItem().is(ItemRegistry.SELECTOR.get()))
            AreaSelector.instance.selectSecond(player, player.getMainHandItem(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ());
    }
}
