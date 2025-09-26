package saltsheep.mobiuscore;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import saltsheep.mobiuscore.command.CommandRegistry;
import saltsheep.mobiuscore.area.AreaRenderer;
import saltsheep.mobiuscore.area.AreaHandler;

public class EventListener {

    public static EventListener instance = new EventListener();

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event)
    {
        AreaHandler.instance.onBreak(event);
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.RightClickBlock event) {
        AreaHandler.instance.onInteract(event);
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public void onRenderLevelStage(RenderLevelStageEvent event) {
        AreaRenderer.instance.onRenderLevelStage(event);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        CommandRegistry.instance.register(event);
    }

}
