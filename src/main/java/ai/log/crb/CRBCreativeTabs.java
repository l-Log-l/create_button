package ai.log.crb;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CRBCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateRedButton.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            TABS.register("main", () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.create_red_button"))
                            .withTabsBefore(CreativeModeTabs.COMBAT)
                            .icon(() -> CRBItems.LINKED_RED_BUTTON.asStack())
                            .build());

    public static ResourceKey<CreativeModeTab> key() {
        return MAIN.getKey();
    }

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }

}