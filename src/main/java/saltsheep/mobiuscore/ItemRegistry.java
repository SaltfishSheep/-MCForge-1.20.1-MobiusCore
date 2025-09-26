package saltsheep.mobiuscore;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import saltsheep.mobiuscore.area.ItemSelector;

public class ItemRegistry {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MobiusCore.MODID);

    public static final RegistryObject<Item> SELECTOR =
            ITEMS.register("selector",
                    () -> new ItemSelector(new Item.Properties()
                            .stacksTo(1)
                            .durability(0)
                            .setNoRepair()));

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MobiusCore.MODID);
    public static final RegistryObject<CreativeModeTab> MOBIUS_TAB =
            CREATIVE_MODE_TABS.register("mobius_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("item_group."+MobiusCore.MODID))
                            .icon(() -> SELECTOR.get().getDefaultInstance())
                            .displayItems((parameters, output) -> {
                                output.accept(SELECTOR.get());
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        CREATIVE_MODE_TABS.register(eventBus);
    }

}
